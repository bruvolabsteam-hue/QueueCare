import { supabase } from '../db';

export async function getQueueStatus(clinicId: string) {
  const startOfDay = new Date(new Date().setHours(0,0,0,0)).toISOString();
  
  const { data: queues, error } = await supabase
    .from('queues')
    .select('*')
    .eq('clinic_id', clinicId)
    .gte('created_at', startOfDay)
    .order('token_number', { ascending: true });

  if (error) throw new Error('Error fetching queue: ' + error.message);

  const consulting = queues.find(q => q.status === 'consulting');
  const waiting = queues.filter(q => q.status === 'waiting');
  
  const currentToken = consulting ? consulting.token_number : (waiting.length > 0 ? waiting[0].token_number : 0);
  
  return {
    current_consulting_token: currentToken,
    total_waiting: waiting.length,
    estimated_wait_minutes: waiting.length * 15 // naive 15 min per patient
  };
}
