import { supabase } from '../db';

export async function handleCallCompleted(
  clinicId: string, 
  callerPhone: string, 
  durationSeconds: number,
  summary: string,
  transcript: string,
  audioUrl: string | null,
  actionTaken: string
) {
  const { data, error } = await supabase
    .from('call_logs')
    .insert({
      clinic_id: clinicId,
      caller_phone: callerPhone,
      duration_seconds: durationSeconds,
      summary,
      transcript,
      audio_url: audioUrl,
      action_taken: actionTaken
    })
    .select()
    .single();

  if (error) throw new Error('Error logging call: ' + error.message);
  return data;
}
