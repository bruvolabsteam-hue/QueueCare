export type RoleMode = 'PATIENT' | 'CLINIC_TERMINAL';

export type QueueStatus = 'WAITING' | 'ARRIVING' | 'IN_LOUNGE' | 'IN_CONSULTATION' | 'COMPLETED';

export interface QueuePatient {
  tokenNumber: number;
  name: string;
  demographics: string;
  phone: string;
  chiefComplaint: string;
  doctor: string;
  cabin: string;
  scheduledTime: string;
  status: QueueStatus;
  vitals: string;
  waitTimeMinutes: number;
  aiNote?: string;
  isCurrentUser?: boolean;
}

export type TimingPhase = 'MORNING' | 'AFTERNOON' | 'NIGHT';

export interface MedicineItem {
  id: string;
  name: string;
  dosage: string;
  timing: TimingPhase;
  timingLabel: string;
  instructions: string;
  daysRemaining: number;
  pillsLeft: number;
  isTakenToday: boolean;
  isLowStock: boolean;
}

export type NotificationCategory = 'QUEUE' | 'MEDICINE' | 'DELAY' | 'AI_SYSTEM';

export interface NotificationItem {
  id: string;
  title: string;
  description: string;
  timestamp: string;
  category: NotificationCategory;
  isRead: boolean;
}

export interface AiCallActivity {
  id: string;
  callerNumber: string;
  intent: string;
  summary: string;
  timestamp: string;
  duration: string;
  status: 'CONFIRMED' | 'FULFILLED' | 'ESCALATED';
  assignedToken?: number;
  priority?: string;
}

export interface ChatMessage {
  id: string;
  sender: 'USER' | 'AI';
  text: string;
  timestamp: string;
  bulletPoints?: string[];
  disclaimer?: string;
}

export interface BruvoFlowState {
  currentRole: RoleMode;
  userToken: number;
  currentServingToken: number;
  currentServingPatient: QueuePatient | null;
  queueList: QueuePatient[];
  completedPatients: QueuePatient[];
  doctorName: string;
  cabinName: string;
  estimatedWaitMinutes: number;
  doctorDelayMinutes: number;
  isTurnAlertActive: boolean;
  medicines: MedicineItem[];
  notifications: NotificationItem[];
  callActivities: AiCallActivity[];
  chatMessages: ChatMessage[];
  isNotificationDrawerOpen: boolean;
  isSimulationBarExpanded: boolean;
}
