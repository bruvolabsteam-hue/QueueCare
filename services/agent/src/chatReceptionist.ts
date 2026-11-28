import { bookToken } from './tools/bookToken';
import { getQueueStatus } from './tools/getQueueStatus';
import { addPrescription } from './tools/addPrescription';
import { supabase } from './db';

interface ChatRequest {
  message: string;
  history: Array<{ role: string; content: string }>;
  clinicId: string;
  patientPhone?: string;
  patientName?: string;
}

export async function handleChatRequest(req: ChatRequest) {
  const msg = req.message.toLowerCase();
  
  // 1. Check Wait Time Intent
  if (msg.includes('wait') || msg.includes('status') || msg.includes('queue') || msg.includes('how long')) {
    const status = await getQueueStatus(req.clinicId);
    return {
      reply: `There are currently ${status.total_waiting} patients waiting in the queue. The estimated wait time is around ${status.estimated_wait_minutes} minutes. The doctor is currently consulting token #${status.current_consulting_token}.`
    };
  }

  // 2. Book Token Intent
  if (msg.includes('book') || msg.includes('appointment') || msg.includes('token') || msg.includes('opd')) {
    if (!req.patientName || !req.patientPhone) {
      return { 
        reply: "I would be happy to book an OPD token for you! Could you please provide your full name and phone number so I can register you?" 
      };
    }
    
    try {
      const queue = await bookToken(req.clinicId, req.patientPhone, req.patientName);
      return {
        reply: `You're all set, ${req.patientName}! Your token has been successfully generated.`,
        tokenBooked: {
          tokenNumber: queue.token_number,
          waitMinutes: queue.estimated_wait_minutes
        }
      };
    } catch (e: any) {
      return { reply: "I encountered an error while booking your token: " + e.message };
    }
  }

  // 3. Add Prescription Intent
  if (msg.includes('remind me to take') || msg.includes('medicine') || msg.includes('prescription')) {
    // For demo purposes, we will mock the parameter extraction 
    // In production, Claude would extract these parameters directly from user text
    try {
      // Mock patient lookup
      const { data: patient } = await supabase.from('patients').select('id').eq('phone', req.patientPhone || '').single();
      if (!patient) return { reply: "I need to register you first before I can save prescriptions." };

      await addPrescription(
        patient.id,
        "Amoxicillin", // Mocked extraction
        "500mg",
        ["Morning", "Night"],
        5
      );
      
      return {
        reply: "Got it! I've added a reminder for Amoxicillin 500mg twice a day for 5 days. You can view it in your Medicines tab."
      };
    } catch (e: any) {
      return { reply: "Error saving prescription: " + e.message };
    }
  }

  // 4. Fallback / Greeting
  return { 
    reply: "Hello! Welcome to the BruvoFlow Reception Desk. How can I assist you today? You can ask me to book an OPD token, check current clinic wait times, or set up a medicine reminder." 
  };
}
