CREATE TABLE prescriptions (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  patient_id UUID REFERENCES patients(id) ON DELETE CASCADE,
  medicine_name TEXT NOT NULL,
  dosage TEXT NOT NULL,
  intake_times TEXT[] NOT NULL,
  start_date DATE NOT NULL DEFAULT CURRENT_DATE,
  duration_days INTEGER NOT NULL,
  end_date DATE GENERATED ALWAYS AS (start_date + duration_days) STORED,
  pills_left INTEGER,
  is_active BOOLEAN DEFAULT true,
  created_at TIMESTAMPTZ DEFAULT now()
);

ALTER TABLE prescriptions ENABLE ROW LEVEL SECURITY;
CREATE POLICY "Public read access to prescriptions" ON prescriptions FOR SELECT USING (true);
CREATE POLICY "Public insert access to prescriptions" ON prescriptions FOR INSERT WITH CHECK (true);
CREATE POLICY "Public update access to prescriptions" ON prescriptions FOR UPDATE USING (true);
