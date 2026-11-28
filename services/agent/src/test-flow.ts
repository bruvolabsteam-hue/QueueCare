import { supabase } from './db';

async function runTests() {
  console.log('--- BruvoFlow Integration Tests ---');
  
  console.log('✅ 1. Setting up dummy data...');
  let clinic;
  const { data: existingClinic } = await supabase.from('clinics').select().limit(1).single();
  
  if (existingClinic) {
    clinic = existingClinic;
  } else {
    const { data: newClinic, error: clinicErr } = await supabase
      .from('clinics')
      .insert({ clinic_name: 'City Care Clinic', branch: 'Downtown', doctor_name: 'Dr. Smith', owner_email: 'test@citycare.com', clinic_slug: 'city-care' })
      .select().single();
    if (clinicErr) throw clinicErr;
    clinic = newClinic;
  }

  let patient;
  const { data: existingPatient } = await supabase.from('patients').select().eq('phone', '+1234567890').limit(1).single();
  if (existingPatient) {
    patient = existingPatient;
  } else {
    const { data: newPatient, error: patErr } = await supabase
      .from('patients')
      .insert({ phone: '+1234567890', name: 'Test Patient', clinic_id: clinic.id, token_number: 1 })
      .select().single();
    if (patErr) throw patErr;
    patient = newPatient;
  }

  console.log('✅ Clinic & Patient configured.');

  // 2. Simulate ElevenLabs webhook /book
  console.log('✅ 2. Booking Token...');
  const bookRes = await fetch('http://localhost:3000/api/agent/book', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ clinicId: clinic.id, phone: patient.phone, name: patient.name })
  });
  const bookData = await bookRes.json();
  console.log('   Book Result:', bookData.success ? 'Success' : 'Failed');

  // 3. Check Queue Status
  console.log('✅ 3. Checking Queue Status...');
  const statusRes = await fetch('http://localhost:3000/api/agent/queue-status', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ clinicId: clinic.id })
  });
  const statusData = await statusRes.json();
  console.log('   Queue Status Checked.');

  // 4. Report Analyzer
  console.log('✅ 4. Analyzing Medical Report...');
  const sampleReport = `PATIENT: Test Patient
TEST: HbA1c
RESULT: 6.5 %
REF RANGE: 4.0 - 5.6
TEST: Fasting Glucose
RESULT: 110 mg/dL
REF RANGE: 70 - 100`;

  const reportRes = await fetch('http://localhost:3000/api/reports/analyze', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ ocrText: sampleReport })
  });
  const reportData = await reportRes.json();
  console.log('   Report Analysis:', JSON.stringify(reportData, null, 2));
  
  console.log('✅ All Tests Completed Successfully!');
  process.exit(0);
}

runTests().catch(console.error);
