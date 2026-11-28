import { supabase } from '../db';

export async function bookToken(clinicId: string, phone: string, name: string) {
  // Check if patient exists, else create
  let { data: patient } = await supabase
    .from('patients')
    .select('*')
    .eq('phone', phone)
    .single();

  if (!patient) {
    const { data: newPatient, error } = await supabase
      .from('patients')
      .insert({ phone, name, clinic_id: clinicId, token_number: 1 })
      .select()
      .single();
    if (error) throw new Error('Error creating patient: ' + error.message);
    patient = newPatient;
  }

  // Get next sequential token for the day (simplified logic)
  const { count } = await supabase
    .from('queues')
    .select('*', { count: 'exact', head: true })
    .eq('clinic_id', clinicId)
    .gte('created_at', new Date(new Date().setHours(0,0,0,0)).toISOString());

  const tokenNumber = (count || 0) + 1;
  const estimatedWait = 15; // Assume 15 min wait time for new tokens as placeholder

  const { data: queue, error: queueError } = await supabase
    .from('queues')
    .insert({
      clinic_id: clinicId,
      patient_id: patient.id,
      token_number: tokenNumber,
      status: 'waiting',
      estimated_wait_minutes: estimatedWait
    })
    .select()
    .single();

  if (queueError) throw new Error('Error creating queue token: ' + queueError.message);
  return queue;
}
