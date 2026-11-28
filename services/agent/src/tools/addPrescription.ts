import { supabase } from '../db';

export async function addPrescription(
  patientId: string,
  medicineName: string,
  dosage: string,
  intakeTimes: string[],
  durationDays: number
) {
  // Estimate pills left (intake times per day * days)
  const pillsLeft = intakeTimes.length * durationDays;

  const { data, error } = await supabase
    .from('prescriptions')
    .insert({
      patient_id: patientId,
      medicine_name: medicineName,
      dosage,
      intake_times: intakeTimes,
      duration_days: durationDays,
      pills_left: pillsLeft
    })
    .select()
    .single();

  if (error) throw new Error('Failed to add prescription: ' + error.message);
  return data;
}
