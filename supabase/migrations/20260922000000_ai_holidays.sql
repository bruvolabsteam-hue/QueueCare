CREATE OR REPLACE FUNCTION public.check_doctor_availability(
  p_clinic_id UUID,
  p_date DATE DEFAULT NULL,
  p_doctor_name TEXT DEFAULT NULL
)
RETURNS JSONB
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public, pg_temp
AS $$
DECLARE
  v_target_date DATE := COALESCE(p_date, (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Kolkata')::date);
  v_target_doc_id UUID := NULL;
  v_doc_name TEXT := NULL;
  v_doctors_list TEXT;
  v_leaves_list TEXT;
  v_doc_setting RECORD;
  v_next_available RECORD;
  v_date_str TEXT := to_char(v_target_date, 'FMMonth FMDD, YYYY');
  v_holiday_name TEXT := NULL;
BEGIN
  -- 1. Check if the requested date is a Clinic Holiday
  SELECT holiday_name INTO v_holiday_name
  FROM public.clinic_holidays
  WHERE clinic_id = p_clinic_id AND holiday_date = v_target_date
  LIMIT 1;

  IF FOUND AND v_holiday_name IS NOT NULL THEN
    RETURN jsonb_build_object(
      'available', false,
      'is_leave', true,
      'is_holiday', true,
      'date', v_target_date,
      'message', 'The clinic is closed on ' || v_date_str || ' for ' || v_holiday_name || '.'
    );
  END IF;

  -- 2. If doctor name was passed, resolve doctor fuzzily
  IF p_doctor_name IS NOT NULL AND trim(p_doctor_name) != '' THEN
    SELECT s.id, s.name INTO v_target_doc_id, v_doc_name
    FROM public.staff s
    WHERE s.clinic_id = p_clinic_id
      AND s.is_active = true
      AND (
        lower(trim(s.name)) = lower(regexp_replace(trim(p_doctor_name), '^dr\.?\s*', '', 'i'))
        OR lower(s.name) LIKE '%' || lower(regexp_replace(trim(p_doctor_name), '^dr\.?\s*', '', 'i')) || '%'
        OR lower(regexp_replace(trim(p_doctor_name), '^dr\.?\s*', '', 'i')) LIKE '%' || lower(s.name) || '%'
      )
    ORDER BY (lower(trim(s.name)) = lower(regexp_replace(trim(p_doctor_name), '^dr\.?\s*', '', 'i'))) DESC
    LIMIT 1;

    -- If specific doctor was requested
    IF v_target_doc_id IS NOT NULL THEN
      -- Fetch settings for target date
      SELECT * INTO v_doc_setting
      FROM public.doctor_daily_settings
      WHERE clinic_id = p_clinic_id
        AND doctor_id = v_target_doc_id
        AND date = v_target_date;

      -- If doctor has an entry and is on leave / not active
      IF FOUND AND (v_doc_setting.is_leave = true OR v_doc_setting.is_active = false) THEN
        -- Find their next active date
        SELECT date, start_time INTO v_next_available
        FROM public.doctor_daily_settings
        WHERE clinic_id = p_clinic_id
          AND doctor_id = v_target_doc_id
          AND date > v_target_date
          AND is_active = true
          AND (is_leave IS NULL OR is_leave = false)
        ORDER BY date ASC
        LIMIT 1;

        IF FOUND THEN
          RETURN jsonb_build_object(
            'available', false,
            'is_leave', true,
            'doctor_name', 'Dr. ' || v_doc_name,
            'date', v_target_date,
            'next_available_date', v_next_available.date,
            'next_start_time', to_char(v_next_available.start_time, 'HH12:MI AM'),
            'message', 'Dr. ' || v_doc_name || ' is ' || COALESCE(v_doc_setting.leave_reason, 'not available') || ' on ' || v_date_str || '. Next available date is ' || to_char(v_next_available.date, 'FMMonth FMDD') || ' starting at ' || COALESCE(to_char(v_next_available.start_time, 'HH12:MI AM'), 'scheduled shift') || '.'
          );
        ELSE
          RETURN jsonb_build_object(
            'available', false,
            'is_leave', true,
            'doctor_name', 'Dr. ' || v_doc_name,
            'date', v_target_date,
            'message', 'Dr. ' || v_doc_name || ' is ' || COALESCE(v_doc_setting.leave_reason, 'not available') || ' on ' || v_date_str || '.'
          );
        END IF;

      END IF; -- (On leave block ends)

      -- Otherwise, they are available (or assumed available if no row exists)
      RETURN jsonb_build_object(
        'available', true,
        'doctor_name', 'Dr. ' || v_doc_name,
        'date', v_target_date,
        'message', 'Yes, Dr. ' || v_doc_name || ' is available on ' || v_date_str || '.'
      );
    ELSE
      -- Doctor requested but NOT found
      RETURN jsonb_build_object(
        'available', false,
        'message', 'I could not find a doctor named ' || p_doctor_name || ' at this clinic.'
      );
    END IF;

  END IF;

  -- 3. General availability logic (no specific doctor requested)
  -- Gather list of all working doctors
  SELECT string_agg('Dr. ' || s.name || COALESCE(' (' || to_char(dds.start_time, 'HH12:MI AM') || ' - ' || to_char(dds.end_time, 'HH12:MI AM') || ')', ''), ', ')
  INTO v_doctors_list
  FROM public.doctor_daily_settings dds
  JOIN public.staff s ON s.id = dds.doctor_id
  WHERE dds.clinic_id = p_clinic_id
    AND dds.date = v_target_date
    AND dds.is_active = true
    AND (dds.is_leave IS NULL OR dds.is_leave = false);

  -- Gather list of leaves
  SELECT string_agg('Dr. ' || s.name || COALESCE(' (' || dds.leave_reason || ')', ''), ', ')
  INTO v_leaves_list
  FROM public.doctor_daily_settings dds
  JOIN public.staff s ON s.id = dds.doctor_id
  WHERE dds.clinic_id = p_clinic_id
    AND dds.date = v_target_date
    AND (dds.is_active = false OR dds.is_leave = true);

  -- Return comprehensive JSON for the agent prompt
  IF v_doctors_list IS NOT NULL THEN
    RETURN jsonb_build_object(
      'available', true,
      'date', v_target_date,
      'doctor_list', v_doctors_list,
      'leaves_list', COALESCE(v_leaves_list, 'None'),
      'message', 'The following doctors are available on ' || v_date_str || ': ' || v_doctors_list || '.'
    );
  ELSE
    RETURN jsonb_build_object(
      'available', false,
      'date', v_target_date,
      'doctor_list', 'None',
      'leaves_list', COALESCE(v_leaves_list, 'None'),
      'message', 'There are no doctors scheduled to work on ' || v_date_str || '.'
    );
  END IF;
END;
$$;
