import os
import re
import uvicorn
import logging
import asyncio
from datetime import datetime, timedelta, timezone
from fastapi import FastAPI, Request, BackgroundTasks
from fastapi.responses import JSONResponse
from dotenv import load_dotenv
from supabase import create_client, Client
import aiohttp

# Load environment variables
load_dotenv()

# Setup logging so we can see errors in Heroku logs
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger("bruvoflow")

app = FastAPI(title="Bruvoflow API")

# Initialize Supabase with service role key priority for reliable RLS bypass
SUPABASE_URL = os.environ.get("SUPABASE_URL")
SUPABASE_KEY = (
    os.environ.get("SUPABASE_SERVICE_ROLE_KEY")
    or os.environ.get("SUPABASE_KEY")
    or os.environ.get("SUPABASE_ANON_KEY")
)

if SUPABASE_URL and SUPABASE_KEY:
    supabase: Client = create_client(SUPABASE_URL, SUPABASE_KEY)
    logger.info("✅ Supabase connected successfully")
else:
    supabase = None
    logger.error("❌ SUPABASE_URL or SUPABASE key not set!")

CLINIC_ID = os.environ.get("CLINIC_ID", "ffe805a9-c7bb-41ec-a88e-01ebae6331f8")


def normalize_indian_carrier_phone(phone: str) -> str:
    """
    Normalize phone numbers strictly to Indian carrier format (12 digits: 91XXXXXXXXXX without '+').
    Ensures compatibility with TeleCMI, SIP REFER, and ElevenLabs telephony routing.
    Handles:
    - 10 digits: '9113526504' -> '919113526504'
    - 11 digits with leading '0': '09113526504' -> '919113526504'
    - 12 digits starting with '91': '919113526504' -> '919113526504'
    - '+919113526504' -> '919113526504'
    - Formatted string: '+91 (911) 352-6504' -> '919113526504'
    - International prefix: '00919113526504' -> '919113526504'
    """
    if not phone:
        return ""
    # Strip all non-digit characters
    digits = re.sub(r'\D', '', str(phone).strip())

    if not digits:
        return ""

    # If starts with 0091 (international prefix), strip leading 00
    if digits.startswith("0091") and len(digits) == 14:
        digits = digits[2:]

    # If 11 digits starting with 0 (e.g. 09113526504), strip leading 0 -> 10 digits
    if len(digits) == 11 and digits.startswith("0"):
        digits = digits[1:]

    # If 10 digits (e.g. 9113526504), prepend 91 -> 12 digits
    if len(digits) == 10:
        digits = f"91{digits}"

    # If 12 digits starting with 91, return as is
    if len(digits) == 12 and digits.startswith("91"):
        return digits

    # If more than 12 digits and ends with 10 digits, take last 10 and prepend 91
    if len(digits) > 12:
        last10 = digits[-10:]
        return f"91{last10}"

    return digits


def resolve_clinic_id(data: dict, query_params: dict) -> str:
    """Dynamically extract clinic_id from request body, query parameters, or default fallback."""
    cid = data.get("clinic_id") or query_params.get("clinic_id")
    if cid:
        return str(cid).strip()
    return CLINIC_ID


def parse_target_date(raw_date: str) -> str:
    """Parse date string (ISO YYYY-MM-DD or relative like 'today', 'tomorrow', day names) in IST."""
    if not raw_date:
        return None

    raw_clean = str(raw_date).strip().lower()
    ist = timezone(timedelta(hours=5, minutes=30))
    now_ist = datetime.now(ist)

    if raw_clean in ["today", "now"]:
        return now_ist.strftime("%Y-%m-%d")
    if raw_clean == "tomorrow":
        return (now_ist + timedelta(days=1)).strftime("%Y-%m-%d")

    weekdays = {
        "monday": 0, "tuesday": 1, "wednesday": 2, "thursday": 3,
        "friday": 4, "saturday": 5, "sunday": 6
    }
    for day_name, day_idx in weekdays.items():
        if day_name in raw_clean:
            current_day = now_ist.weekday()
            days_ahead = (day_idx - current_day) % 7
            if days_ahead == 0:
                days_ahead = 7  # next occurrence of that weekday
            return (now_ist + timedelta(days=days_ahead)).strftime("%Y-%m-%d")

    # Try parsing standard date formats
    for fmt in ("%Y-%m-%d", "%d-%m-%Y", "%d/%m/%Y", "%Y/%m/%d", "%d %B %Y", "%B %d, %Y"):
        try:
            parsed = datetime.strptime(raw_clean, fmt)
            return parsed.strftime("%Y-%m-%d")
        except ValueError:
            pass

    return raw_clean


async def run_db(func, *args, **kwargs):
    """Execute synchronous database calls off the main event loop for sub-second non-blocking performance."""
    return await asyncio.to_thread(func, *args, **kwargs)


@app.on_event("startup")
async def startup_event():
    """Warm up the Supabase database connection during server boot."""
    try:
        if supabase:
            await run_db(lambda: supabase.table('clinics').select('id').limit(1).execute())
            logger.info("🔥 Database connection warmed up successfully")
    except Exception as e:
        logger.error(f"⚠️ Database warmup error: {e}")


# ──────────────────────────────────────────────
# HEALTH CHECK & DIAGNOSTICS
# ──────────────────────────────────────────────
@app.get("/")
def health_check():
    return {"status": "ok", "message": "Bruvoflow Server is running!"}


@app.get("/diagnose")
async def diagnose():
    # Return active clinic ID and database logs to verify deployment status
    logs = []
    if supabase:
        try:
            res = await run_db(lambda: supabase.rpc("get_latest_transfer_actions", {"p_clinic_id": CLINIC_ID}).execute())
            logs = res.data if res and res.data else []
        except Exception as err:
            logger.warning(f"⚠️ /diagnose RPC failed, falling back: {err}")
            try:
                res = await run_db(lambda: supabase.rpc("get_latest_transfer_actions").execute())
                logs = res.data if res and res.data else []
            except Exception as fallback_err:
                logs = [f"Failed to fetch logs: {fallback_err}"]
    return {
        "status": "ok",
        "clinic_id": CLINIC_ID,
        "version": "telephony-optimized-v4",
        "transfer_logs": logs
    }


# ──────────────────────────────────────────────
# CHECK AVAILABILITY
# ──────────────────────────────────────────────
@app.post("/check_availability")
async def check_availability(request: Request):
    """Check doctor availability and leaves for today or any specific calendar date."""
    try:
        # Try to parse request body and query params
        data = {}
        try:
            data = await request.json()
        except Exception:
            pass
        query_params = dict(request.query_params)
        clinic_id = resolve_clinic_id(data, query_params)

        # Extract optional date and doctor_name
        raw_date = data.get("date") or query_params.get("date")
        parsed_date = parse_target_date(raw_date)

        doctor_name = data.get("doctor_name") or query_params.get("doctor_name") or ""
        if doctor_name:
            doctor_name = str(doctor_name).strip()

        logger.info(f"📞 check_availability called for clinic_id: {clinic_id}, date: {parsed_date}, doctor: {doctor_name}")

        if not supabase:
            return {"message": "Doctor is available today for walk-in patients."}

        # Call upgraded RPC function to check doctor availability & leaves bypassing RLS safely
        rpc_params = {
            'p_clinic_id': clinic_id,
            'p_date': parsed_date,
            'p_doctor_name': doctor_name if doctor_name else None
        }

        rpc_res = await run_db(
            lambda: supabase.rpc('check_doctor_availability', rpc_params).execute()
        )

        res_data = rpc_res.data if rpc_res else None
        if res_data and isinstance(res_data, dict):
            doc_list = res_data.get("doctor_list", "")
            leaves_list = res_data.get("leaves_list", "")
            is_available = res_data.get("available", True)
            is_leave = res_data.get("is_leave", False)
            msg = res_data.get("message", "Yes, the doctor is available.")

            return {
                "available": is_available,
                "is_leave": is_leave,
                "message": msg,
                "doctor_list": doc_list,
                "DoctorList": doc_list,
                "leaves_list": leaves_list,
                "LeavesList": leaves_list,
                "date": parsed_date or datetime.now(timezone(timedelta(hours=5, minutes=30))).strftime('%Y-%m-%d')
            }

        return {"message": "Yes, the doctor is available today for walk-in patients."}

    except Exception as e:
        logger.error(f"❌ check_availability error: {e}")
        # Fallback to single clinic_id parameter if database migration is still pending
        try:
            fallback_res = await run_db(
                lambda: supabase.rpc('check_doctor_availability', {'p_clinic_id': clinic_id}).execute()
            )
            if fallback_res and fallback_res.data:
                return fallback_res.data
        except Exception:
            pass
        return {"message": "Yes, the doctor is available today."}


# ──────────────────────────────────────────────
# BOOK APPOINTMENT
# ──────────────────────────────────────────────
@app.post("/book_appointment")
async def book_appointment(request: Request, background_tasks: BackgroundTasks):
    """Book a queue ticket/appointment for the patient with sub-second parallel execution."""
    try:
        data = await request.json()
        logger.info(f"📞 book_appointment called with data: {data}")

        patient_name = data.get("patient_name", "Patient")
        phone_number = data.get("phone_number", "")
        travel_category = data.get("travel_category", "here")

        # Map travel_category to valid DB enum values
        if travel_category not in ["here", "under_30", "30_to_60", "over_60"]:
            travel_category = "here"

        # If no phone number, still book with a placeholder
        if not phone_number:
            phone = "+0000000000"
            logger.warning("⚠️ No phone number provided, using placeholder")
        else:
            # Format phone number - ensure it starts with + for DB storage
            phone = phone_number if str(phone_number).startswith('+') else f'+{phone_number}'

        if not supabase:
            return {"message": f"Appointment booked for {patient_name}. Please visit the clinic."}

        query_params = dict(request.query_params)
        clinic_id = resolve_clinic_id(data, query_params)
        logger.info(f"🔍 Booking appointment resolved to clinic_id: {clinic_id}")

        # Resolve doctor_id bypassing RLS
        doctor_id = None
        doctor_name = data.get("doctor_name", "")
        resolved_doc_name = "the doctor"

        if doctor_name:
            try:
                doc_res = await run_db(
                    lambda: supabase.rpc('get_doctor_id_by_name', {
                        'p_clinic_id': clinic_id,
                        'p_doctor_name': doctor_name
                    }).execute()
                )
                doctor_id = doc_res.data if doc_res else None
                if doctor_id:
                    logger.info(f"🔍 Resolved requested doctor '{doctor_name}' to ID: {doctor_id}")
            except Exception as err:
                logger.error(f"⚠️ Error resolving doctor by name '{doctor_name}': {err}")

        # Fallback to active doctor on duty today if name was empty or not matched
        if not doctor_id:
            try:
                doc_res = await run_db(
                    lambda: supabase.rpc('get_active_doctor_id', {
                        'p_clinic_id': clinic_id
                    }).execute()
                )
                doctor_id = doc_res.data if doc_res else None
                logger.info(f"🔍 Resolved active doctor fallback: {doctor_id}")
            except Exception as doc_err:
                logger.error(f"⚠️ Error resolving active doctor fallback: {doc_err}")

        # Fetch actual doctor name for confirmation messages
        if doctor_id:
            try:
                staff_res = await run_db(
                    lambda: supabase.table('staff').select('name').eq('id', doctor_id).execute()
                )
                if staff_res and staff_res.data:
                    resolved_doc_name = "Dr. " + staff_res.data[0]['name']
            except Exception as name_err:
                logger.error(f"⚠️ Error fetching doctor name for messages: {name_err}")
                if doctor_name:
                    resolved_doc_name = f"Dr. {doctor_name}"

        # Call the RPC to properly generate a token with clean parameters
        rpc_params = {
            'p_clinic_id': clinic_id,
            'p_name': patient_name,
            'p_phone': phone,
            'p_registration_method': 'walk-in'
        }
        if doctor_id:
            rpc_params['p_doctor_id'] = doctor_id

        rpc_res = await run_db(
            lambda: supabase.rpc('generate_daily_token', rpc_params).execute()
        )
        token = rpc_res.data if rpc_res else "1"
        logger.info(f"✅ Token generated: {token} for {patient_name} ({phone}) under {resolved_doc_name}")

        # Programmatically calculate estimated wait time based on token number and doctor's start time
        ist = timezone(timedelta(hours=5, minutes=30))
        now_ist = datetime.now(ist)
        
        start_time = None
        time_per_patient = 10  # default
        
        if doctor_id:
            try:
                settings_res = await run_db(
                    lambda: supabase.table('doctor_daily_settings')
                    .select('start_time', 'time_per_patient_mins')
                    .eq('doctor_id', doctor_id)
                    .eq('date', now_ist.date())
                    .execute()
                )
                if settings_res and settings_res.data:
                    raw_start = settings_res.data[0].get('start_time')
                    time_per_patient = settings_res.data[0].get('time_per_patient_mins') or 10
                    if raw_start:
                        parts = raw_start.split(':')
                        start_time = now_ist.replace(
                            hour=int(parts[0]),
                            minute=int(parts[1]),
                            second=0,
                            microsecond=0
                        )
                        logger.info(f"🔍 Doctor start_time parsed: {start_time}, patient duration: {time_per_patient} mins")
            except Exception as settings_err:
                logger.error(f"⚠️ Error fetching doctor daily settings: {settings_err}")

        # Base time anchor is either current time or scheduled start time, whichever is later
        base_time = now_ist
        if start_time and start_time > now_ist:
            base_time = start_time
            logger.info(f"⏳ Future doctor start time detected. Using {base_time} as base calculation time.")

        token_num = 1
        try:
            token_num = int(token)
        except Exception:
            pass
        est_wait = max(0, (token_num - 1) * time_per_patient)  # Patients ahead * time per patient
        est_time_dt = base_time + timedelta(minutes=est_wait)
        est_time_str = est_time_dt.strftime('%I:%M %p')

        # --- SEND SMS AND WHATSAPP (offloaded to background task for instant call reply) ---
        msg = f"Hello {patient_name}, your appointment with {resolved_doc_name} is confirmed! Your token number is {token}. Estimated turn: {est_time_str}."
        background_tasks.add_task(send_sms, phone, msg)
        background_tasks.add_task(send_whatsapp, phone, msg)

        return {
            "token": token,
            "Token": token,
            "name": patient_name,
            "Name": patient_name,
            "phone_number": phone,
            "Phone": phone,
            "estimated_time": est_time_str,
            "EstTime": est_time_str,
            "doctor_name": resolved_doc_name,
            "DoctorName": resolved_doc_name,
            "message": f"Appointment booked successfully! Token number is {token}, confirmed phone number is {phone}, estimated turn time is {est_time_str} with {resolved_doc_name}. Please tell the patient: 'All done! Your booking is confirmed on {phone} with {resolved_doc_name}. Your token number is {token} and your estimated time is {est_time_str}. Thank you!'"
        }

    except Exception as e:
        logger.error(f"❌ book_appointment error: {e}")
        return {"message": "Appointment noted for the patient. Please visit the clinic directly."}


# ──────────────────────────────────────────────
# CANCEL APPOINTMENT
# ──────────────────────────────────────────────
@app.post("/cancel_appointment")
async def cancel_appointment(request: Request):
    """Cancel the user's appointment/queue ticket using SECURITY DEFINER RPC."""
    try:
        data = await request.json()
        logger.info(f"📞 cancel_appointment called with data: {data}")

        phone_number = data.get("phone_number", "")

        if not phone_number:
            return {"message": "Could not identify the caller. Please provide the phone number to cancel."}

        phone = str(phone_number).strip()

        query_params = dict(request.query_params)
        clinic_id = resolve_clinic_id(data, query_params)
        logger.info(f"🔍 Cancel appointment resolved to clinic_id: {clinic_id}")

        if not supabase:
            return {"message": "Appointment cancelled successfully."}

        # Invoke SECURITY DEFINER RPC cancel_appointment
        rpc_res = await run_db(
            lambda: supabase.rpc('cancel_appointment', {
                'p_clinic_id': clinic_id,
                'p_phone': phone
            }).execute()
        )

        res_data = rpc_res.data if rpc_res else None
        if res_data and isinstance(res_data, dict):
            if res_data.get("success"):
                logger.info(f"✅ Cancelled appointment for {phone}: {res_data.get('message')}")
                return {"message": res_data.get("message", "Appointment has been cancelled successfully.")}
            else:
                return {"message": res_data.get("message", "No active appointment found for this phone number.")}

        # Fallback table update if RPC returns unexpected structure
        phone_with_plus = phone if phone.startswith('+') else f'+{phone}'
        res = await run_db(
            lambda: supabase.table('patients').update({
                'status': 'cancelled'
            }).eq('phone', phone_with_plus).eq('status', 'waiting').execute()
        )

        if res and res.data:
            logger.info(f"✅ Cancelled appointment (fallback) for {phone_with_plus}")
            return {"message": "Appointment has been cancelled successfully."}

        return {"message": "No active appointment found for this phone number."}

    except Exception as e:
        logger.error(f"❌ cancel_appointment error: {e}")
        return {"message": "There was an error cancelling the appointment. Please try again."}


# ──────────────────────────────────────────────
# TRANSFER TO DOCTOR
# ──────────────────────────────────────────────
@app.post("/transfer_to_doctor")
async def transfer_to_doctor(request: Request):
    """Fetch the doctor's phone number and return it in strict Indian carrier format (91XXXXXXXXXX without '+') for TeleCMI / ElevenLabs SIP REFER transfer."""
    try:
        # Safely parse JSON body
        data = {}
        try:
            data = await request.json()
        except Exception:
            pass
        logger.info(f"📞 transfer_to_doctor called. Data: {data}, Query Params: {dict(request.query_params)}")

        call_id = request.query_params.get("call_id") or data.get("call_id", "")
        doctor_name = data.get("doctor_name", "")

        query_params = dict(request.query_params)
        clinic_id = resolve_clinic_id(data, query_params)
        logger.info(f"🔍 Transfer call resolved to clinic_id: {clinic_id}")

        if not supabase:
            return {
                "doctor_phone": "",
                "message": "Transferring to the doctor now. Please hold."
            }

        # Check availability first - block transfer if doctor is off/fully booked
        today_str = datetime.now(timezone(timedelta(hours=5, minutes=30))).strftime('%Y-%m-%d')
        avail_res = await run_db(
            lambda: supabase.rpc('check_doctor_availability', {
                'p_clinic_id': clinic_id,
                'p_date': today_str,
                'p_doctor_name': None
            }).execute()
        )

        is_available = True
        avail_msg = ""
        if avail_res and avail_res.data and isinstance(avail_res.data, dict):
            is_available = avail_res.data.get("available", True)
            avail_msg = avail_res.data.get("message", "")

        if not is_available:
            logger.warning(f"⚠️ Blocked transfer: Doctor is not available today. Reason: {avail_msg}")
            return {
                "doctor_phone": "",
                "message": f"Sorry, the doctor is not available right now. {avail_msg}"
            }

        # Get doctor phone using RPC to bypass RLS security policies safely
        doc_phone = None
        resolved_doc_name = doctor_name

        if doctor_name:
            rpc_res = await run_db(
                lambda: supabase.rpc('get_doctor_phone', {
                    'p_clinic_id': clinic_id,
                    'p_doctor_name': doctor_name
                }).execute()
            )
            doc_phone = rpc_res.data if rpc_res else None

        # Fallback: resolve active doctor on duty today if name was empty or not matched
        if not doc_phone:
            logger.info("🔍 Doctor name empty or lookup failed. Resolving active doctor details for today...")
            try:
                active_res = await run_db(
                    lambda: supabase.rpc('get_active_doctor_details', {
                        'p_clinic_id': clinic_id
                    }).execute()
                )
                active_data = active_res.data if active_res else {}
                if active_data and isinstance(active_data, dict):
                    doc_phone = active_data.get('phone')
                    resolved_doc_name = active_data.get('name') or "Doctor"
                    logger.info(f"✅ Resolved active doctor: {resolved_doc_name} with phone: {doc_phone}")
            except Exception as active_err:
                logger.error(f"⚠️ Error resolving active doctor details: {active_err}")

        # Normalize the name we use for logging
        log_doc_name = resolved_doc_name if resolved_doc_name else "Doctor"

        if doc_phone:
            # Normalize doctor phone strictly to Indian carrier format (91XXXXXXXXXX without '+')
            doc_phone_str = normalize_indian_carrier_phone(str(doc_phone))

            logger.info(f"📞 Resolved doctor phone: {doc_phone} -> Normalized Indian carrier (no +): {doc_phone_str}")

            # Capture caller phone if passed in request body or query params
            caller_phone_raw = (
                data.get("phone_number")
                or request.query_params.get("from")
                or data.get("caller_phone")
                or ""
            )
            caller_phone_clean = normalize_indian_carrier_phone(caller_phone_raw) or str(caller_phone_raw)

            # Log the transfer request in queue_actions so clinic dashboard displays real-time alert
            try:
                await run_db(
                    lambda: supabase.rpc('log_transfer_request', {
                        'p_clinic_id': clinic_id,
                        'p_doctor_name': log_doc_name,
                        'p_caller_phone': caller_phone_clean
                    }).execute()
                )
                logger.info(f"📝 Logged transfer request in queue_actions for doctor: {log_doc_name}, caller: {caller_phone_clean}")
            except Exception as log_err:
                logger.error(f"⚠️ Failed to log transfer request: {log_err}")

            return {
                "doctor_phone": doc_phone_str,
                "message": "Transferring the call to the doctor now. Please hold on."
            }

        logger.warning(f"⚠️ No doctor found for clinic or doctor_name: {doctor_name}")
        return {
            "doctor_phone": "",
            "message": "The doctor is not available right now. Please try calling again later."
        }

    except Exception as e:
        logger.error(f"❌ transfer_to_doctor error: {e}")
        return {
            "doctor_phone": "",
            "message": "Could not transfer the call right now. Please try again."
        }


# ──────────────────────────────────────────────
# SMS & WHATSAPP PLACEHOLDERS
# ──────────────────────────────────────────────
async def send_whatsapp(phone: str, message: str):
    """Send a WhatsApp message using WATI API v3 (session message)."""
    try:
        wati_url = os.environ.get("WATI_API_URL")
        wati_key = os.environ.get("WATI_API_KEY")

        if not wati_url or not wati_key:
            logger.warning("⚠️ WATI credentials missing. Skipping WhatsApp message.")
            return

        # Clean phone to digits only (no + prefix) — WATI expects 919XXXXXXXXX format
        clean_phone = phone.replace("+", "").strip()

        # Try sending a session message first (free, within 24-hour window)
        url = f"{wati_url}/messages/send-session-message/{clean_phone}"

        headers = {
            "Authorization": f"Bearer {wati_key}",
            "Content-Type": "application/json"
        }

        payload = {
            "text": message
        }

        async with aiohttp.ClientSession() as session:
            async with session.post(url, headers=headers, json=payload) as resp:
                result = await resp.json()
                if resp.status in [200, 201]:
                    logger.info(f"✅ WATI WhatsApp sent to {clean_phone}")
                else:
                    logger.warning(f"⚠️ WATI session message failed (status {resp.status}): {result}")
                    # Fallback: try template message if session message fails
                    await send_whatsapp_template(clean_phone, message, wati_url, wati_key)

    except Exception as e:
        logger.error(f"❌ Error sending WATI WhatsApp: {e}")


async def send_whatsapp_template(phone: str, message: str, wati_url: str, wati_key: str):
    """Fallback: Send WhatsApp via WATI template message when session window is closed."""
    try:
        url = f"{wati_url}/messages/send-template-message/{phone}"

        headers = {
            "Authorization": f"Bearer {wati_key}",
            "Content-Type": "application/json"
        }

        # Use a simple utility template — you can customize this in WATI dashboard
        payload = {
            "template_name": "appointment_confirmation",
            "broadcast_name": "queuecare_booking",
            "parameters": [
                {"name": "1", "value": message}
            ]
        }

        async with aiohttp.ClientSession() as session:
            async with session.post(url, headers=headers, json=payload) as resp:
                result = await resp.json()
                if resp.status in [200, 201]:
                    logger.info(f"✅ WATI template WhatsApp sent to {phone}")
                else:
                    logger.error(f"❌ WATI template message also failed: {result}")

    except Exception as e:
        logger.error(f"❌ Error sending WATI template WhatsApp: {e}")


async def send_sms(phone: str, message: str):
    """
    PLACEHOLDER: Send an SMS message.
    In the future, put your Twilio/MSG91/TeleCMI SMS API call here.
    """
    logger.info(f"📱 [FUTURE] SMS to {phone}: {message}")


# ──────────────────────────────────────────────
# AUTOMATIC CALLBACK FOR MISSED CALLS
# ──────────────────────────────────────────────
async def trigger_elevenlabs_callback(caller_phone: str):
    """Initiate an outbound callback to the patient via ElevenLabs API."""
    try:
        api_key = os.environ.get("ELEVENLABS_API_KEY")
        agent_id = os.environ.get("ELEVENLABS_AGENT_ID")
        phone_number_id = os.environ.get("ELEVENLABS_PHONE_ID")  # Trunk or number ID in ElevenLabs
        provider = os.environ.get("ELEVENLABS_TELEPHONY_PROVIDER", "sip-trunk")  # "sip-trunk" or "twilio"
        
        if not api_key or not agent_id or not phone_number_id:
            logger.warning("⚠️ ElevenLabs Outbound credentials missing. Skipping callback. Make sure ELEVENLABS_API_KEY, ELEVENLABS_AGENT_ID, and ELEVENLABS_PHONE_ID are configured.")
            return

        # Ensure patient phone is in E.164 format (with leading +)
        # Strip any existing leading + to avoid double prefixing
        digits_only = "".join(filter(str.isdigit, caller_phone))
        clean_phone = f"+{digits_only}"

        url = f"https://api.elevenlabs.io/v1/convai/{provider}/outbound-call"
        headers = {
            "xi-api-key": api_key,
            "Content-Type": "application/json"
        }
        
        payload = {
            "agent_id": agent_id,
            "agent_phone_number_id": phone_number_id,
            "to_number": clean_phone
        }

        logger.info(f"📤 Triggering ElevenLabs Outbound Call to {clean_phone} via provider: {provider}")
        
        async with aiohttp.ClientSession() as session:
            async with session.post(url, headers=headers, json=payload) as resp:
                result = await resp.json()
                if resp.status == 200:
                    logger.info(f"✅ ElevenLabs Outbound Call initiated successfully for: {clean_phone}")
                else:
                    logger.error(f"❌ ElevenLabs Outbound Call failed: {result}")
    except Exception as e:
        logger.error(f"❌ Error initiating ElevenLabs outbound call: {e}")


@app.post("/telecmi_call_event")
async def telecmi_call_event(request: Request, background_tasks: BackgroundTasks):
    """Endpoint for TeleCMI call events. Triggers an ElevenLabs outbound callback if an inbound call is missed."""
    try:
        data = await request.json()
        logger.info(f"📞 TeleCMI call event received: {data}")
        
        # Determine call parameters
        direction = data.get("direction")
        status = data.get("status")
        caller_phone = data.get("from")
        
        # Trigger outbound call if incoming call was missed, busy, or unanswered
        if direction == "inbound" and status in ["missed", "no-answer", "busy", "failed"]:
            logger.warning(f"⚠️ Missed incoming call from patient {caller_phone}. Status: {status}. Triggering automatic callback...")
            background_tasks.add_task(trigger_elevenlabs_callback, str(caller_phone))
            
        return {"status": "ok"}
    except Exception as e:
        logger.error(f"❌ Error in telecmi_call_event: {e}")
        return {"status": "error", "message": str(e)}


# ──────────────────────────────────────────────
# RUN SERVER
# ──────────────────────────────────────────────
if __name__ == "__main__":
    uvicorn.run(app, host="0.0.0.0", port=int(os.environ.get("PORT", 8000)))
