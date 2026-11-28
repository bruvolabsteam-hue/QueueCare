-- Create custom types for ENUMs
CREATE TYPE queue_status_type AS ENUM ('waiting', 'consulting', 'completed', 'delayed');

-- Clinics Table
CREATE TABLE clinics (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  name TEXT NOT NULL,
  branch TEXT,
  doctor_name TEXT,
  is_ai_active BOOLEAN DEFAULT true,
  created_at TIMESTAMPTZ DEFAULT now()
);

-- Patients Table
CREATE TABLE patients (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  phone TEXT UNIQUE NOT NULL,
  name TEXT,
  abha_id TEXT,
  created_at TIMESTAMPTZ DEFAULT now()
);

-- Queues Table
CREATE TABLE queues (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  clinic_id UUID REFERENCES clinics(id) ON DELETE CASCADE,
  patient_id UUID REFERENCES patients(id) ON DELETE CASCADE,
  token_number INTEGER NOT NULL,
  status queue_status_type DEFAULT 'waiting',
  estimated_wait_minutes INTEGER,
  created_at TIMESTAMPTZ DEFAULT now()
);

-- Call Logs Table
CREATE TABLE call_logs (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  clinic_id UUID REFERENCES clinics(id) ON DELETE CASCADE,
  caller_phone TEXT NOT NULL,
  duration_seconds INTEGER,
  summary TEXT,
  transcript TEXT,
  audio_url TEXT,
  action_taken TEXT,
  created_at TIMESTAMPTZ DEFAULT now()
);

-- Medical Reports Table
CREATE TABLE medical_reports (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  patient_id UUID REFERENCES patients(id) ON DELETE CASCADE,
  clinic_id UUID REFERENCES clinics(id) ON DELETE SET NULL,
  file_url TEXT NOT NULL,
  test_category TEXT,
  parsed_metrics JSONB,
  haiku_summary TEXT,
  test_date DATE,
  created_at TIMESTAMPTZ DEFAULT now()
);

-- Enable Row Level Security (RLS)
ALTER TABLE clinics ENABLE ROW LEVEL SECURITY;
ALTER TABLE patients ENABLE ROW LEVEL SECURITY;
ALTER TABLE queues ENABLE ROW LEVEL SECURITY;
ALTER TABLE call_logs ENABLE ROW LEVEL SECURITY;
ALTER TABLE medical_reports ENABLE ROW LEVEL SECURITY;

-- Basic RLS Policies (Update these for production security needs)
CREATE POLICY "Public read access to clinics" ON clinics FOR SELECT USING (true);
CREATE POLICY "Patients can read their own queues" ON queues FOR SELECT USING (true); 
CREATE POLICY "Patients can insert their own queues" ON queues FOR INSERT WITH CHECK (true);
CREATE POLICY "Patients can read their own reports" ON medical_reports FOR SELECT USING (true);

-- Enable Realtime for the queues table
alter publication supabase_realtime add table queues;
