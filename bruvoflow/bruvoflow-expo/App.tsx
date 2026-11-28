import React, { useState } from 'react';
import {
  StyleSheet,
  Text,
  View,
  ScrollView,
  TouchableOpacity,
  SafeAreaView,
  StatusBar,
  TextInput,
  Modal,
  Dimensions,
} from 'react-native';
import {
  Bell,
  SkipForward,
  Clock,
  Pill,
  User,
  Shield,
  Activity,
  Heart,
  Calendar,
  AlertTriangle,
  CheckCircle,
  FileText,
  MessageSquare,
  Sparkles,
  Send,
  Plus,
  Stethoscope,
  ChevronRight,
  TrendingDown,
  X,
  Volume2,
} from 'lucide-react-native';
import { BruvoTheme } from './theme';
import { initialBruvoFlowState } from './repository';
import { BruvoFlowState, NotificationItem, QueuePatient, RoleMode } from './types';

export default function App() {
  const [state, setState] = useState<BruvoFlowState>(initialBruvoFlowState);
  const [currentTab, setCurrentTab] = useState<'QUEUE' | 'MEDICINES' | 'ASSISTANT' | 'TERMINAL'>('QUEUE');
  const [promptInput, setPromptInput] = useState('');
  const [isNotificationOpen, setIsNotificationOpen] = useState(false);
  const [selectedNotifFilter, setSelectedNotifFilter] = useState<string>('All');
  const [walkInModalOpen, setWalkInModalOpen] = useState(false);
  const [walkInName, setWalkInName] = useState('');
  const [walkInComplaint, setWalkInComplaint] = useState('');

  // 1. Role Toggle Handler
  const handleRoleToggle = (role: RoleMode) => {
    setState((prev) => ({
      ...prev,
      currentRole: role,
    }));
    if (role === 'CLINIC_TERMINAL') {
      setCurrentTab('TERMINAL');
    } else {
      setCurrentTab('QUEUE');
    }
  };

  // 2. Simulation Handlers
  const handleAdvanceToken = () => {
    setState((prev) => {
      if (prev.queueList.length === 0) return prev;
      const nextPatient = prev.queueList[0];
      const remainingQueue = prev.queueList.slice(1);
      const newServing = { ...nextPatient, status: 'IN_CONSULTATION' as const };
      const newWait = Math.max(0, (prev.userToken - newServing.tokenNumber) * 6);
      const turnAlert = prev.userToken - newServing.tokenNumber <= 2 && prev.userToken - newServing.tokenNumber > 0;

      const newNotif: NotificationItem = {
        id: `notif_${Date.now()}`,
        title: `Token #${newServing.tokenNumber} Called Into Cabin`,
        description: `Currently serving Token #${newServing.tokenNumber} (${newServing.name}). Your turn is in approx. ${newWait}m.`,
        timestamp: 'Just now',
        category: 'QUEUE',
        isRead: false,
      };

      return {
        ...prev,
        currentServingToken: newServing.tokenNumber,
        currentServingPatient: newServing,
        queueList: remainingQueue,
        completedPatients: prev.currentServingPatient ? [prev.currentServingPatient, ...prev.completedPatients] : prev.completedPatients,
        estimatedWaitMinutes: newWait,
        isTurnAlertActive: turnAlert,
        notifications: [newNotif, ...prev.notifications],
      };
    });
  };

  const handleBroadcastDelay = (minutes: number = 10) => {
    setState((prev) => {
      const newDelay = prev.doctorDelayMinutes + minutes;
      const notif: NotificationItem = {
        id: `delay_${Date.now()}`,
        title: `Doctor Delay Update (+${minutes}m)`,
        description: `${prev.doctorName} is running ${newDelay}m delayed due to emergency consultation.`,
        timestamp: 'Just now',
        category: 'DELAY',
        isRead: false,
      };
      return {
        ...prev,
        doctorDelayMinutes: newDelay,
        estimatedWaitMinutes: prev.estimatedWaitMinutes + minutes,
        notifications: [notif, ...prev.notifications],
      };
    });
  };

  const handleTriggerTurnAlert = () => {
    setState((prev) => {
      const notif: NotificationItem = {
        id: `turn_${Date.now()}`,
        title: "🚨 It's Your Turn Soon!",
        description: `It's your turn in 2 patients — please head to Consultation Room 2 (${prev.doctorName}).`,
        timestamp: 'Just now',
        category: 'QUEUE',
        isRead: false,
      };
      return {
        ...prev,
        isTurnAlertActive: true,
        currentServingToken: Math.max(1, prev.userToken - 2),
        estimatedWaitMinutes: 4,
        notifications: [notif, ...prev.notifications],
      };
    });
  };

  const handleTriggerRefillAlert = () => {
    setState((prev) => {
      const notif: NotificationItem = {
        id: `refill_${Date.now()}`,
        title: '💊 Low Stock Alert: Amoxicillin 500mg',
        description: 'Only 2 days (4 pills) remaining. Please book a follow-up token to renew prescription.',
        timestamp: 'Just now',
        category: 'MEDICINE',
        isRead: false,
      };
      return {
        ...prev,
        notifications: [notif, ...prev.notifications],
      };
    });
  };

  // 3. Medicine Handlers
  const handleToggleMedicineTaken = (id: string) => {
    setState((prev) => ({
      ...prev,
      medicines: prev.medicines.map((m) =>
        m.id === id ? { ...m, isTakenToday: !m.isTakenToday, pillsLeft: !m.isTakenToday ? Math.max(0, m.pillsLeft - 1) : m.pillsLeft } : m
      ),
    }));
  };

  const handleBookFollowUp = (medName: string) => {
    const notif: NotificationItem = {
      id: `followup_${Date.now()}`,
      title: 'Refill Appointment Token Booked',
      description: `Follow-up consultation for ${medName} prescription renewal has been auto-queued.`,
      timestamp: 'Just now',
      category: 'QUEUE',
      isRead: false,
    };
    setState((prev) => ({
      ...prev,
      notifications: [notif, ...prev.notifications],
    }));
  };

  // 4. AI Chat Handler
  const handleSendPrompt = (textToSend?: string) => {
    const query = textToSend || promptInput;
    if (!query.trim()) return;

    const userMsg = {
      id: `user_${Date.now()}`,
      sender: 'USER' as const,
      text: query,
      timestamp: 'Just now',
    };

    let reply = `Dr. Sharma's AI Assistant analysis for: "${query}"`;
    let points = [
      'Your vitals and medication adherence are currently in optimal control.',
      'Fasting blood sugar has decreased 20% over 3 months.',
      'All reports are synced with the OPD desk for your upcoming consultation.',
    ];

    if (query.toLowerCase().includes('food') || query.toLowerCase().includes('avoid')) {
      reply = 'Based on your glycemic trend (102 mg/dL), here is doctor-curated dietary guidance:';
      points = [
        'Limit refined carbohydrates (white bread, instant noodles, sodas).',
        'Incorporate soluble fiber: oats, chia seeds, and legumes to stabilize glucose spikes.',
        'Maintain adequate hydration with 2.5–3L water daily.',
      ];
    } else if (query.toLowerCase().includes('hba1c')) {
      reply = 'HbA1c measures average blood sugar over the past 2 to 3 months:';
      points = [
        'Normal Range: Below 5.7%',
        'Prediabetes: 5.7% to 6.4%',
        'Your Previous Level: 7.2% (Trending downwards in recent lab analyses).',
      ];
    }

    const aiMsg = {
      id: `ai_${Date.now()}`,
      sender: 'AI' as const,
      text: reply,
      timestamp: 'Just now',
      bulletPoints: points,
      disclaimer: 'Informational summary only. Consult Dr. Sharma for formal diagnosis or medication updates.',
    };

    setState((prev) => ({
      ...prev,
      chatMessages: [...prev.chatMessages, userMsg, aiMsg],
    }));
    setPromptInput('');
  };

  const unreadCount = state.notifications.filter((n) => !n.isRead).length;

  return (
    <SafeAreaView style={styles.safeArea}>
      <StatusBar barStyle="light-content" backgroundColor={BruvoTheme.colors.background} />

      {/* TOP APP BAR */}
      <View style={styles.topBar}>
        <View style={styles.topBarBrandRow}>
          <View style={styles.brandContainer}>
            <View style={styles.brandIconBox}>
              <Text style={styles.brandIconLetter}>B</Text>
            </View>
            <View style={{ marginLeft: 8 }}>
              <Text style={styles.brandTitle}>
                BRUVO<Text style={{ color: BruvoTheme.colors.primary }}>FLOW</Text>
              </Text>
              <Text style={styles.brandSubtitle}>
                {state.currentRole === 'PATIENT' ? 'Patient Health Desk' : 'Superadmin Terminal'}
              </Text>
            </View>
          </View>

          <View style={styles.topBarActions}>
            <TouchableOpacity
              style={styles.simToggleBtn}
              onPress={() => setState((p) => ({ ...p, isSimulationBarExpanded: !p.isSimulationBarExpanded }))}
            >
              <Activity size={14} color={BruvoTheme.colors.primary} />
              <Text style={styles.simToggleText}>Sim</Text>
            </TouchableOpacity>

            <TouchableOpacity style={styles.bellBtn} onPress={() => setIsNotificationOpen(true)}>
              <Bell size={18} color={BruvoTheme.colors.textWhite} />
              {unreadCount > 0 && (
                <View style={styles.bellBadge}>
                  <Text style={styles.bellBadgeText}>{unreadCount}</Text>
                </View>
              )}
            </TouchableOpacity>
          </View>
        </View>

        {/* DUAL ROLE SWITCH PILL */}
        <View style={styles.roleToggleBar}>
          <TouchableOpacity
            style={[styles.rolePill, state.currentRole === 'PATIENT' && styles.rolePillActive]}
            onPress={() => handleRoleToggle('PATIENT')}
          >
            <User size={14} color={state.currentRole === 'PATIENT' ? BruvoTheme.colors.onPrimary : BruvoTheme.colors.textMuted} />
            <Text style={[styles.rolePillText, state.currentRole === 'PATIENT' && styles.rolePillTextActive]}>Patient View</Text>
          </TouchableOpacity>

          <TouchableOpacity
            style={[styles.rolePill, state.currentRole === 'CLINIC_TERMINAL' && styles.rolePillActive]}
            onPress={() => handleRoleToggle('CLINIC_TERMINAL')}
          >
            <Shield size={14} color={state.currentRole === 'CLINIC_TERMINAL' ? BruvoTheme.colors.onPrimary : BruvoTheme.colors.textMuted} />
            <Text style={[styles.rolePillText, state.currentRole === 'CLINIC_TERMINAL' && styles.rolePillTextActive]}>Clinic Terminal</Text>
          </TouchableOpacity>
        </View>
      </View>

      {/* COLLAPSIBLE SIMULATION TOOLBAR */}
      {state.isSimulationBarExpanded && (
        <View style={styles.simToolbar}>
          <View style={styles.simToolbarHeader}>
            <View style={{ flexDirection: 'row', alignItems: 'center' }}>
              <View style={styles.simPulseDot} />
              <Text style={styles.simToolbarTitle}>LIVE QUEUE SIMULATOR</Text>
            </View>
            <Text style={styles.simToolbarSub}>Syncs with Notifications</Text>
          </View>
          <ScrollView horizontal showsHorizontalScrollIndicator={false} contentContainerStyle={styles.simChipRow}>
            <TouchableOpacity style={styles.simChip} onPress={handleAdvanceToken}>
              <SkipForward size={14} color={BruvoTheme.colors.primary} />
              <Text style={styles.simChipText}>+1 Advance Token</Text>
            </TouchableOpacity>

            <TouchableOpacity style={styles.simChip} onPress={() => handleBroadcastDelay(10)}>
              <Clock size={14} color={BruvoTheme.colors.amber} />
              <Text style={styles.simChipText}>Delay +10m</Text>
            </TouchableOpacity>

            <TouchableOpacity style={styles.simChip} onPress={handleTriggerTurnAlert}>
              <AlertTriangle size={14} color={BruvoTheme.colors.error} />
              <Text style={styles.simChipText}>Alert: You're Next</Text>
            </TouchableOpacity>

            <TouchableOpacity style={styles.simChip} onPress={handleTriggerRefillAlert}>
              <Pill size={14} color={BruvoTheme.colors.secondary} />
              <Text style={styles.simChipText}>Refill Alert</Text>
            </TouchableOpacity>
          </ScrollView>
        </View>
      )}

      {/* MAIN SCREEN CONTENT */}
      <ScrollView style={styles.mainContainer} contentContainerStyle={{ paddingBottom: 100 }}>
        {/* VIEW 1: PATIENT DASHBOARD */}
        {currentTab === 'QUEUE' && (
          <View>
            {/* Dynamic Turn Alert Banner */}
            {(state.isTurnAlertActive || state.userToken - state.currentServingToken <= 2) && (
              <View style={styles.turnAlertBanner}>
                <View style={styles.turnAlertIconCircle}>
                  <AlertTriangle size={18} color={BruvoTheme.colors.onPrimary} />
                </View>
                <View style={{ flex: 1, marginLeft: 10 }}>
                  <Text style={styles.turnAlertBadge}>CALL NEXT ALERT</Text>
                  <Text style={styles.turnAlertText}>
                    It's your turn in {Math.max(1, state.userToken - state.currentServingToken)} patient(s) — please head to Consultation Room 2
                  </Text>
                </View>
              </View>
            )}

            {/* Live OPD Queue Card */}
            <View style={styles.card}>
              <View style={styles.cardHeaderStrip}>
                <Text style={styles.cardHeaderStripText}>ACTIVE APPOINTMENT</Text>
                <View style={styles.liveBadge}>
                  <View style={styles.simPulseDot} />
                  <Text style={styles.liveBadgeText}>LIVE QUEUE</Text>
                </View>
              </View>

              <View style={styles.cardBody}>
                <View style={{ flexDirection: 'row', justifyContent: 'space-between', alignItems: 'flex-start' }}>
                  <View>
                    <Text style={styles.clinicTitle}>City Care Clinic</Text>
                    <Text style={styles.doctorSubtitle}>{state.doctorName} • General Physician</Text>
                  </View>
                  <View style={styles.cabinBadge}>
                    <Text style={styles.cabinBadgeText}>{state.cabinName}</Text>
                  </View>
                </View>

                {/* Token Comparison Box */}
                <View style={styles.tokenBox}>
                  <View>
                    <Text style={styles.tokenLabel}>YOUR TOKEN</Text>
                    <Text style={styles.userTokenText}>Token #{state.userToken}</Text>
                  </View>
                  <View style={styles.tokenDivider} />
                  <View style={{ alignItems: 'flex-end' }}>
                    <Text style={styles.tokenLabel}>CURRENTLY SERVING</Text>
                    <View style={styles.servingTokenPill}>
                      <Text style={styles.servingTokenText}>#{state.currentServingToken}</Text>
                    </View>
                  </View>
                </View>

                {/* Metrics Row */}
                <View style={styles.metricsRow}>
                  <View style={styles.metricPill}>
                    <Text style={styles.metricPillText}>{Math.max(0, state.userToken - state.currentServingToken)} tokens ahead</Text>
                  </View>
                  <View style={styles.metricPill}>
                    <Clock size={13} color={BruvoTheme.colors.amber} style={{ marginRight: 4 }} />
                    <Text style={styles.metricPillText}>Approx. {state.estimatedWaitMinutes} mins left</Text>
                  </View>
                </View>

                {/* Progress Bar */}
                <View style={styles.progressBarBg}>
                  <View style={[styles.progressBarFill, { width: state.currentServingToken >= state.userToken ? '100%' : '70%' }]} />
                </View>
                <View style={styles.progressLabels}>
                  <Text style={styles.progressStepActive}>Registration</Text>
                  <Text style={styles.progressStepActive}>Triage</Text>
                  <Text style={styles.progressStepActive}>Doctor Cabin</Text>
                  <Text style={styles.progressStep}>Pharmacy Rx</Text>
                </View>

                {/* Quick Action Buttons */}
                <View style={styles.cardActionRow}>
                  <TouchableOpacity style={styles.secondaryCardBtn}>
                    <Text style={styles.secondaryCardBtnText}>Directions</Text>
                  </TouchableOpacity>
                  <TouchableOpacity style={styles.primaryCardBtn} onPress={() => setCurrentTab('ASSISTANT')}>
                    <Sparkles size={16} color={BruvoTheme.colors.onPrimary} style={{ marginRight: 6 }} />
                    <Text style={styles.primaryCardBtnText}>Ask AI Desk</Text>
                  </TouchableOpacity>
                </View>
              </View>
            </View>

            {/* Registered Vitals Mini Strip */}
            <View style={styles.vitalsStrip}>
              <View style={{ flexDirection: 'row', alignItems: 'center' }}>
                <Heart size={18} color={BruvoTheme.colors.primary} />
                <View style={{ marginLeft: 10 }}>
                  <Text style={{ color: BruvoTheme.colors.textWhite, fontSize: 13, fontWeight: 'bold' }}>Registered Clinical Vitals</Text>
                  <Text style={{ color: BruvoTheme.colors.textMuted, fontSize: 11 }}>BP: 120/80 • SpO2: 98% • Optimal</Text>
                </View>
              </View>
              <View style={styles.optimalBadge}>
                <Text style={styles.optimalBadgeText}>Optimal</Text>
              </View>
            </View>
          </View>
        )}

        {/* VIEW 2: MEDICINE TRACKER */}
        {currentTab === 'MEDICINES' && (
          <View>
            {/* Low Stock Warning Banner */}
            {state.medicines.some((m) => m.isLowStock) && (
              <View style={styles.refillBanner}>
                <View style={{ flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' }}>
                  <Text style={styles.refillHeader}>PRESCRIPTION REFILL ALERT</Text>
                  <View style={styles.refillTag}>
                    <Text style={styles.refillTagText}>Ends in 2 days</Text>
                  </View>
                </View>
                <Text style={styles.refillDesc}>
                  Amoxicillin 500mg has only 4 pills remaining. Book a follow-up token to renew prescription.
                </Text>
                <TouchableOpacity style={styles.refillBtn} onPress={() => handleBookFollowUp('Amoxicillin 500mg')}>
                  <Text style={styles.refillBtnText}>Book Token for Follow-up</Text>
                </TouchableOpacity>
              </View>
            )}

            {/* Medicine Items List */}
            <Text style={styles.sectionHeader}>Daily Prescription Intake</Text>
            {state.medicines.map((med) => (
              <View key={med.id} style={styles.medicineCard}>
                <View style={{ flexDirection: 'row', alignItems: 'center', flex: 1 }}>
                  <View style={[styles.pillIconBox, med.isTakenToday && styles.pillIconBoxTaken]}>
                    <Pill size={18} color={med.isTakenToday ? BruvoTheme.colors.primary : BruvoTheme.colors.secondary} />
                  </View>
                  <View style={{ marginLeft: 12, flex: 1 }}>
                    <View style={{ flexDirection: 'row', justifyContent: 'space-between' }}>
                      <Text style={styles.medName}>{med.name}</Text>
                      <View style={[styles.medBadge, med.isLowStock && styles.medBadgeLow]}>
                        <Text style={[styles.medBadgeText, med.isLowStock && styles.medBadgeTextLow]}>
                          {med.isLowStock ? `Ends in ${med.daysRemaining}d` : `${med.pillsLeft} left`}
                        </Text>
                      </View>
                    </View>
                    <Text style={styles.medInstructions}>{med.timingLabel} • {med.instructions}</Text>
                  </View>
                </View>

                {/* Mark As Taken Toggle */}
                <TouchableOpacity
                  style={[styles.takenCheckbox, med.isTakenToday && styles.takenCheckboxChecked]}
                  onPress={() => handleToggleMedicineTaken(med.id)}
                >
                  {med.isTakenToday && <CheckCircle size={18} color={BruvoTheme.colors.onPrimary} />}
                </TouchableOpacity>
              </View>
            ))}
          </View>
        )}

        {/* VIEW 3: AI HEALTH ASSISTANT */}
        {currentTab === 'ASSISTANT' && (
          <View>
            {/* FBS Trend Card */}
            <View style={styles.card}>
              <View style={styles.cardBody}>
                <View style={{ flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' }}>
                  <View>
                    <Text style={styles.clinicTitle}>Fasting Blood Sugar (FBS)</Text>
                    <Text style={styles.doctorSubtitle}>Serum Glucose • Fasting 10 hrs</Text>
                  </View>
                  <View style={styles.improvingBadge}>
                    <TrendingDown size={14} color={BruvoTheme.colors.primary} />
                    <Text style={styles.improvingBadgeText}>Improving (-20%)</Text>
                  </View>
                </View>

                {/* 3-Month Trend Grid */}
                <View style={styles.trendGrid}>
                  <View style={styles.trendTile}>
                    <Text style={styles.trendMonth}>Jun 2026</Text>
                    <Text style={[styles.trendVal, { color: BruvoTheme.colors.error }]}>128</Text>
                    <Text style={[styles.trendStatus, { color: BruvoTheme.colors.error }]}>Elevated</Text>
                  </View>
                  <View style={styles.trendTile}>
                    <Text style={styles.trendMonth}>Jul 2026</Text>
                    <Text style={[styles.trendVal, { color: BruvoTheme.colors.amber }]}>118</Text>
                    <Text style={[styles.trendStatus, { color: BruvoTheme.colors.amber }]}>Borderline</Text>
                  </View>
                  <View style={[styles.trendTile, styles.trendTileActive]}>
                    <Text style={styles.trendMonth}>Aug 2026</Text>
                    <Text style={[styles.trendVal, { color: BruvoTheme.colors.primary }]}>102</Text>
                    <Text style={[styles.trendStatus, { color: BruvoTheme.colors.primary }]}>Near Optimal</Text>
                  </View>
                </View>
                <Text style={{ color: BruvoTheme.colors.textMuted, fontSize: 11, marginTop: 8 }}>
                  Normal reference: 70 - 99 mg/dL • Trending in safe direction
                </Text>
              </View>
            </View>

            {/* Conversation Stream */}
            <Text style={[styles.sectionHeader, { marginTop: 14 }]}>Doctor-Reviewed AI Explainer</Text>
            {state.chatMessages.map((msg) => (
              <View key={msg.id} style={msg.sender === 'USER' ? styles.userBubble : styles.aiBubble}>
                <Text style={styles.chatText}>{msg.text}</Text>
                {msg.bulletPoints && (
                  <View style={{ marginTop: 8 }}>
                    {msg.bulletPoints.map((pt, i) => (
                      <View key={i} style={styles.bulletRow}>
                        <CheckCircle size={14} color={BruvoTheme.colors.primary} style={{ marginTop: 2 }} />
                        <Text style={styles.bulletText}>{pt}</Text>
                      </View>
                    ))}
                  </View>
                )}
                {msg.disclaimer && <Text style={styles.disclaimerText}>{msg.disclaimer}</Text>}
              </View>
            ))}

            {/* Suggestion Chips */}
            <ScrollView horizontal showsHorizontalScrollIndicator={false} style={{ marginVertical: 10 }}>
              <TouchableOpacity style={styles.suggestChip} onPress={() => handleSendPrompt('What food should I avoid?')}>
                <Text style={styles.suggestChipText}>What food should I avoid?</Text>
              </TouchableOpacity>
              <TouchableOpacity style={styles.suggestChip} onPress={() => handleSendPrompt('Explain HbA1c')}>
                <Text style={styles.suggestChipText}>Explain HbA1c</Text>
              </TouchableOpacity>
              <TouchableOpacity style={styles.suggestChip} onPress={() => handleSendPrompt('Is Amoxicillin safe with Metformin?')}>
                <Text style={styles.suggestChipText}>Drug interaction</Text>
              </TouchableOpacity>
            </ScrollView>

            {/* Input Row */}
            <View style={styles.promptBar}>
              <TextInput
                style={styles.promptInput}
                placeholder="Ask anything about your reports..."
                placeholderTextColor={BruvoTheme.colors.textMuted}
                value={promptInput}
                onChangeText={setPromptInput}
              />
              <TouchableOpacity style={styles.sendBtn} onPress={() => handleSendPrompt()}>
                <Send size={16} color={BruvoTheme.colors.onPrimary} />
              </TouchableOpacity>
            </View>
          </View>
        )}

        {/* VIEW 4: CLINIC TERMINAL */}
        {currentTab === 'TERMINAL' && (
          <View>
            {/* Metrics */}
            <View style={styles.terminalMetrics}>
              <View style={styles.metricCard}>
                <Text style={styles.metricCardLabel}>Today's Appts</Text>
                <Text style={styles.metricCardVal}>42</Text>
                <Text style={styles.metricCardSub}>+6 walk-ins</Text>
              </View>
              <View style={styles.metricCard}>
                <Text style={styles.metricCardLabel}>In-Clinic</Text>
                <Text style={styles.metricCardVal}>{state.queueList.length + 1}</Text>
                <Text style={styles.metricCardSub}>3 in triage</Text>
              </View>
              <View style={styles.metricCard}>
                <Text style={styles.metricCardLabel}>Avg. Wait</Text>
                <Text style={styles.metricCardVal}>{state.estimatedWaitMinutes}m</Text>
                <Text style={styles.metricCardSub}>-3m vs yest</Text>
              </View>
            </View>

            {/* Now Serving Doctor Console */}
            <Text style={styles.sectionHeader}>NOW SERVING</Text>
            {state.currentServingPatient ? (
              <View style={styles.card}>
                <View style={styles.cardBody}>
                  <View style={{ flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' }}>
                    <View style={{ flexDirection: 'row', alignItems: 'center' }}>
                      <View style={styles.servingTokenSquare}>
                        <Text style={{ fontSize: 9, color: BruvoTheme.colors.onPrimary, fontWeight: 'bold' }}>TOKEN</Text>
                        <Text style={{ fontSize: 18, color: BruvoTheme.colors.onPrimary, fontWeight: 'bold' }}>
                          {state.currentServingPatient.tokenNumber}
                        </Text>
                      </View>
                      <View style={{ marginLeft: 10 }}>
                        <Text style={styles.clinicTitle}>{state.currentServingPatient.name}</Text>
                        <Text style={styles.doctorSubtitle}>{state.currentServingPatient.demographics} • {state.currentServingPatient.phone}</Text>
                      </View>
                    </View>
                    <View style={styles.cabinBadge}>
                      <Text style={styles.cabinBadgeText}>In Cabin</Text>
                    </View>
                  </View>

                  <View style={styles.complaintBox}>
                    <Text style={{ color: BruvoTheme.colors.textMuted, fontSize: 10, fontWeight: 'bold' }}>CHIEF COMPLAINT</Text>
                    <Text style={{ color: BruvoTheme.colors.textWhite, fontSize: 12 }}>{state.currentServingPatient.chiefComplaint}</Text>
                  </View>

                  <View style={{ flexDirection: 'row', gap: 8, marginTop: 12 }}>
                    <TouchableOpacity style={[styles.primaryCardBtn, { flex: 1.5 }]} onPress={handleAdvanceToken}>
                      <Text style={styles.primaryCardBtnText}>Complete Visit & Prescribe</Text>
                    </TouchableOpacity>
                    <TouchableOpacity style={[styles.secondaryCardBtn, { flex: 1 }]} onPress={handleAdvanceToken}>
                      <Text style={styles.secondaryCardBtnText}>Call Next</Text>
                    </TouchableOpacity>
                  </View>
                </View>
              </View>
            ) : (
              <Text style={{ color: BruvoTheme.colors.textMuted }}>No active consultation</Text>
            )}

            {/* Waiting Room Queue */}
            <Text style={[styles.sectionHeader, { marginTop: 16 }]}>Waiting Room ({state.queueList.length})</Text>
            {state.queueList.map((pt) => (
              <View key={pt.tokenNumber} style={styles.waitingCard}>
                <View style={{ flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' }}>
                  <View style={{ flexDirection: 'row', alignItems: 'center' }}>
                    <View style={styles.queueTokenBadge}>
                      <Text style={{ color: BruvoTheme.colors.primary, fontWeight: 'bold' }}>#{pt.tokenNumber}</Text>
                    </View>
                    <View style={{ marginLeft: 10 }}>
                      <Text style={styles.medName}>{pt.name} ({pt.demographics})</Text>
                      <Text style={styles.medInstructions}>{pt.chiefComplaint}</Text>
                    </View>
                  </View>
                  <TouchableOpacity style={styles.callCabinBtn} onPress={handleAdvanceToken}>
                    <Text style={styles.callCabinBtnText}>Call Cabin</Text>
                  </TouchableOpacity>
                </View>
              </View>
            ))}

            {/* AI Receptionist Live Voice Activity Stream */}
            <Text style={[styles.sectionHeader, { marginTop: 16 }]}>AI Receptionist Live Telemetry</Text>
            {state.callActivities.map((call) => (
              <View key={call.id} style={styles.callCard}>
                <View style={{ flexDirection: 'row', justifyContent: 'space-between' }}>
                  <Text style={styles.callBadge}>{call.status}</Text>
                  <Text style={{ color: BruvoTheme.colors.textMuted, fontSize: 11 }}>{call.timestamp}</Text>
                </View>
                <Text style={{ color: BruvoTheme.colors.textWhite, fontWeight: 'bold', marginTop: 4 }}>
                  {call.callerNumber} • {call.intent}
                </Text>
                <Text style={{ color: BruvoTheme.colors.textMuted, fontSize: 11, marginTop: 4 }}>{call.summary}</Text>
              </View>
            ))}

            {/* Manual Walk-In Token Trigger */}
            <TouchableOpacity style={styles.walkInBtn} onPress={() => setWalkInModalOpen(true)}>
              <Plus size={18} color={BruvoTheme.colors.onPrimary} style={{ marginRight: 6 }} />
              <Text style={styles.walkInBtnText}>Manual Walk-in Token</Text>
            </TouchableOpacity>
          </View>
        )}
      </ScrollView>

      {/* NOTIFICATION DRAWER MODAL */}
      <Modal visible={isNotificationOpen} transparent animationType="slide">
        <View style={styles.modalOverlay}>
          <View style={styles.modalContent}>
            <View style={styles.modalHeader}>
              <Text style={styles.modalTitle}>Notifications</Text>
              <TouchableOpacity onPress={() => setIsNotificationOpen(false)}>
                <X size={20} color={BruvoTheme.colors.textWhite} />
              </TouchableOpacity>
            </View>

            <ScrollView style={{ maxHeight: 400 }}>
              {state.notifications.map((n) => (
                <View key={n.id} style={styles.notifCard}>
                  <Text style={styles.notifCategory}>{n.category}</Text>
                  <Text style={styles.notifTitle}>{n.title}</Text>
                  <Text style={styles.notifDesc}>{n.description}</Text>
                  <Text style={styles.notifTime}>{n.timestamp}</Text>
                </View>
              ))}
            </ScrollView>
          </View>
        </View>
      </Modal>

      {/* WALK-IN TOKEN MODAL */}
      <Modal visible={walkInModalOpen} transparent animationType="fade">
        <View style={styles.modalOverlay}>
          <View style={styles.walkInModal}>
            <Text style={styles.modalTitle}>Assign Walk-in Token</Text>
            <TextInput
              style={styles.modalInput}
              placeholder="Patient Name"
              placeholderTextColor={BruvoTheme.colors.textMuted}
              value={walkInName}
              onChangeText={setWalkInName}
            />
            <TextInput
              style={styles.modalInput}
              placeholder="Chief Complaint / Symptom"
              placeholderTextColor={BruvoTheme.colors.textMuted}
              value={walkInComplaint}
              onChangeText={setWalkInComplaint}
            />
            <View style={{ flexDirection: 'row', justifyContent: 'flex-end', gap: 10, marginTop: 12 }}>
              <TouchableOpacity style={styles.secondaryCardBtn} onPress={() => setWalkInModalOpen(false)}>
                <Text style={styles.secondaryCardBtnText}>Cancel</Text>
              </TouchableOpacity>
              <TouchableOpacity
                style={styles.primaryCardBtn}
                onPress={() => {
                  if (walkInName) {
                    setState((p) => ({
                      ...p,
                      queueList: [
                        ...p.queueList,
                        {
                          tokenNumber: p.queueList.length + 16,
                          name: walkInName,
                          demographics: '30M',
                          phone: '+91 91••• ••000',
                          chiefComplaint: walkInComplaint || 'Walk-in consult',
                          doctor: p.doctorName,
                          cabin: p.cabinName,
                          scheduledTime: 'Walk-in',
                          status: 'IN_LOUNGE',
                          vitals: 'Checked-in',
                          waitTimeMinutes: 24,
                        },
                      ],
                    }));
                    setWalkInName('');
                    setWalkInComplaint('');
                    setWalkInModalOpen(false);
                  }
                }}
              >
                <Text style={styles.primaryCardBtnText}>Create Token</Text>
              </TouchableOpacity>
            </View>
          </View>
        </View>
      </Modal>

      {/* BOTTOM NAVIGATION BAR */}
      <View style={styles.bottomNav}>
        <TouchableOpacity
          style={[styles.navItem, currentTab === 'QUEUE' && styles.navItemActive]}
          onPress={() => setCurrentTab('QUEUE')}
        >
          <Clock size={20} color={currentTab === 'QUEUE' ? BruvoTheme.colors.primary : BruvoTheme.colors.textMuted} />
          <Text style={[styles.navLabel, currentTab === 'QUEUE' && styles.navLabelActive]}>Queue</Text>
        </TouchableOpacity>

        <TouchableOpacity
          style={[styles.navItem, currentTab === 'MEDICINES' && styles.navItemActive]}
          onPress={() => setCurrentTab('MEDICINES')}
        >
          <Pill size={20} color={currentTab === 'MEDICINES' ? BruvoTheme.colors.primary : BruvoTheme.colors.textMuted} />
          <Text style={[styles.navLabel, currentTab === 'MEDICINES' && styles.navLabelActive]}>Medicines</Text>
        </TouchableOpacity>

        <TouchableOpacity
          style={[styles.navItem, currentTab === 'ASSISTANT' && styles.navItemActive]}
          onPress={() => setCurrentTab('ASSISTANT')}
        >
          <Sparkles size={20} color={currentTab === 'ASSISTANT' ? BruvoTheme.colors.primary : BruvoTheme.colors.textMuted} />
          <Text style={[styles.navLabel, currentTab === 'ASSISTANT' && styles.navLabelActive]}>Assistant</Text>
        </TouchableOpacity>

        <TouchableOpacity
          style={[styles.navItem, currentTab === 'TERMINAL' && styles.navItemActive]}
          onPress={() => {
            setCurrentTab('TERMINAL');
            setState((p) => ({ ...p, currentRole: 'CLINIC_TERMINAL' }));
          }}
        >
          <Shield size={20} color={currentTab === 'TERMINAL' ? BruvoTheme.colors.primary : BruvoTheme.colors.textMuted} />
          <Text style={[styles.navLabel, currentTab === 'TERMINAL' && styles.navLabelActive]}>Desk</Text>
        </TouchableOpacity>
      </View>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  safeArea: {
    flex: 1,
    backgroundColor: BruvoTheme.colors.background,
  },
  topBar: {
    paddingHorizontal: 16,
    paddingTop: 8,
    paddingBottom: 6,
    backgroundColor: BruvoTheme.colors.background,
    borderBottomWidth: 1,
    borderBottomColor: BruvoTheme.colors.border,
  },
  topBarBrandRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
  },
  brandContainer: {
    flexDirection: 'row',
    alignItems: 'center',
  },
  brandIconBox: {
    width: 36,
    height: 36,
    borderRadius: 10,
    backgroundColor: BruvoTheme.colors.cardElevated,
    borderColor: BruvoTheme.colors.borderGlow,
    borderWidth: 1,
    justifyContent: 'center',
    alignItems: 'center',
  },
  brandIconLetter: {
    color: BruvoTheme.colors.primary,
    fontWeight: 'bold',
    fontSize: 18,
  },
  brandTitle: {
    color: BruvoTheme.colors.textWhite,
    fontSize: 15,
    fontWeight: 'bold',
    letterSpacing: 1,
  },
  brandSubtitle: {
    color: BruvoTheme.colors.textMuted,
    fontSize: 10,
  },
  topBarActions: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 8,
  },
  simToggleBtn: {
    flexDirection: 'row',
    alignItems: 'center',
    paddingHorizontal: 8,
    paddingVertical: 5,
    borderRadius: BruvoTheme.borderRadius.pill,
    backgroundColor: 'rgba(0, 229, 188, 0.15)',
    borderWidth: 1,
    borderColor: BruvoTheme.colors.primary,
  },
  simToggleText: {
    color: BruvoTheme.colors.primary,
    fontSize: 11,
    fontWeight: 'bold',
    marginLeft: 4,
  },
  bellBtn: {
    width: 36,
    height: 36,
    borderRadius: 18,
    backgroundColor: BruvoTheme.colors.cardElevated,
    justifyContent: 'center',
    alignItems: 'center',
    borderWidth: 1,
    borderColor: BruvoTheme.colors.border,
  },
  bellBadge: {
    position: 'absolute',
    top: -2,
    right: -2,
    backgroundColor: BruvoTheme.colors.primary,
    borderRadius: 8,
    width: 16,
    height: 16,
    justifyContent: 'center',
    alignItems: 'center',
  },
  bellBadgeText: {
    color: BruvoTheme.colors.onPrimary,
    fontSize: 9,
    fontWeight: 'bold',
  },
  roleToggleBar: {
    flexDirection: 'row',
    backgroundColor: BruvoTheme.colors.card,
    borderRadius: BruvoTheme.borderRadius.pill,
    padding: 3,
    marginTop: 10,
    borderWidth: 1,
    borderColor: BruvoTheme.colors.border,
  },
  rolePill: {
    flex: 1,
    flexDirection: 'row',
    justifyContent: 'center',
    alignItems: 'center',
    paddingVertical: 6,
    borderRadius: BruvoTheme.borderRadius.pill,
  },
  rolePillActive: {
    backgroundColor: BruvoTheme.colors.primary,
  },
  rolePillText: {
    color: BruvoTheme.colors.textMuted,
    fontSize: 11,
    fontWeight: '600',
    marginLeft: 6,
  },
  rolePillTextActive: {
    color: BruvoTheme.colors.onPrimary,
    fontWeight: 'bold',
  },
  simToolbar: {
    backgroundColor: BruvoTheme.colors.card,
    marginHorizontal: 16,
    marginTop: 6,
    padding: 10,
    borderRadius: 14,
    borderWidth: 1,
    borderColor: BruvoTheme.colors.border,
  },
  simToolbarHeader: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: 8,
  },
  simPulseDot: {
    width: 6,
    height: 6,
    borderRadius: 3,
    backgroundColor: BruvoTheme.colors.primary,
    marginRight: 6,
  },
  simToolbarTitle: {
    color: BruvoTheme.colors.primary,
    fontSize: 10,
    fontWeight: 'bold',
  },
  simToolbarSub: {
    color: BruvoTheme.colors.textMuted,
    fontSize: 9,
  },
  simChipRow: {
    flexDirection: 'row',
    gap: 8,
  },
  simChip: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: BruvoTheme.colors.cardElevated,
    paddingHorizontal: 10,
    paddingVertical: 5,
    borderRadius: BruvoTheme.borderRadius.pill,
    borderWidth: 1,
    borderColor: BruvoTheme.colors.border,
  },
  simChipText: {
    color: BruvoTheme.colors.textWhite,
    fontSize: 11,
    fontWeight: '600',
    marginLeft: 5,
  },
  mainContainer: {
    flex: 1,
    paddingHorizontal: 16,
    paddingTop: 10,
  },
  turnAlertBanner: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: '#00382b',
    borderWidth: 1.5,
    borderColor: BruvoTheme.colors.primary,
    borderRadius: 16,
    padding: 12,
    marginBottom: 12,
  },
  turnAlertIconCircle: {
    width: 32,
    height: 32,
    borderRadius: 16,
    backgroundColor: BruvoTheme.colors.primary,
    justifyContent: 'center',
    alignItems: 'center',
  },
  turnAlertBadge: {
    color: BruvoTheme.colors.primary,
    fontSize: 9,
    fontWeight: 'bold',
  },
  turnAlertText: {
    color: BruvoTheme.colors.textWhite,
    fontSize: 12,
    fontWeight: 'bold',
    marginTop: 2,
  },
  card: {
    backgroundColor: BruvoTheme.colors.card,
    borderRadius: BruvoTheme.borderRadius.card,
    borderWidth: 1,
    borderColor: BruvoTheme.colors.border,
    overflow: 'hidden',
    marginBottom: 14,
  },
  cardHeaderStrip: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    backgroundColor: BruvoTheme.colors.cardElevated,
    paddingHorizontal: 14,
    paddingVertical: 8,
  },
  cardHeaderStripText: {
    color: BruvoTheme.colors.primary,
    fontSize: 10,
    fontWeight: 'bold',
    letterSpacing: 0.5,
  },
  liveBadge: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: BruvoTheme.colors.background,
    paddingHorizontal: 6,
    paddingVertical: 2,
    borderRadius: 999,
  },
  liveBadgeText: {
    color: BruvoTheme.colors.textWhite,
    fontSize: 9,
    fontWeight: 'bold',
  },
  cardBody: {
    padding: 16,
  },
  clinicTitle: {
    color: BruvoTheme.colors.textWhite,
    fontSize: 16,
    fontWeight: 'bold',
  },
  doctorSubtitle: {
    color: BruvoTheme.colors.textMuted,
    fontSize: 12,
    marginTop: 2,
  },
  cabinBadge: {
    backgroundColor: 'rgba(0, 229, 188, 0.15)',
    paddingHorizontal: 8,
    paddingVertical: 4,
    borderRadius: 8,
    borderWidth: 1,
    borderColor: 'rgba(0, 229, 188, 0.3)',
  },
  cabinBadgeText: {
    color: BruvoTheme.colors.primary,
    fontSize: 11,
    fontWeight: 'bold',
  },
  tokenBox: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    backgroundColor: BruvoTheme.colors.cardElevated,
    borderRadius: 14,
    padding: 14,
    marginVertical: 12,
  },
  tokenLabel: {
    color: BruvoTheme.colors.textMuted,
    fontSize: 9,
    fontWeight: 'bold',
  },
  userTokenText: {
    color: BruvoTheme.colors.textWhite,
    fontSize: 22,
    fontWeight: 'bold',
    marginTop: 2,
  },
  tokenDivider: {
    width: 1,
    height: 36,
    backgroundColor: BruvoTheme.colors.border,
  },
  servingTokenPill: {
    backgroundColor: BruvoTheme.colors.primary,
    paddingHorizontal: 12,
    paddingVertical: 3,
    borderRadius: 999,
    marginTop: 3,
  },
  servingTokenText: {
    color: BruvoTheme.colors.onPrimary,
    fontSize: 16,
    fontWeight: 'bold',
  },
  metricsRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: 12,
  },
  metricPill: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: BruvoTheme.colors.cardElevated,
    paddingHorizontal: 10,
    paddingVertical: 4,
    borderRadius: 999,
  },
  metricPillText: {
    color: BruvoTheme.colors.textWhite,
    fontSize: 11,
    fontWeight: '600',
  },
  progressBarBg: {
    height: 5,
    backgroundColor: BruvoTheme.colors.border,
    borderRadius: 999,
    overflow: 'hidden',
  },
  progressBarFill: {
    height: '100%',
    backgroundColor: BruvoTheme.colors.primary,
    borderRadius: 999,
  },
  progressLabels: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    marginTop: 6,
  },
  progressStepActive: {
    color: BruvoTheme.colors.primary,
    fontSize: 9,
    fontWeight: 'bold',
  },
  progressStep: {
    color: BruvoTheme.colors.textMuted,
    fontSize: 9,
  },
  cardActionRow: {
    flexDirection: 'row',
    gap: 8,
    marginTop: 14,
  },
  primaryCardBtn: {
    flex: 1,
    flexDirection: 'row',
    justifyContent: 'center',
    alignItems: 'center',
    backgroundColor: BruvoTheme.colors.primary,
    paddingVertical: 10,
    borderRadius: BruvoTheme.borderRadius.pill,
  },
  primaryCardBtnText: {
    color: BruvoTheme.colors.onPrimary,
    fontSize: 12,
    fontWeight: 'bold',
  },
  secondaryCardBtn: {
    flex: 1,
    flexDirection: 'row',
    justifyContent: 'center',
    alignItems: 'center',
    backgroundColor: BruvoTheme.colors.cardElevated,
    paddingVertical: 10,
    borderRadius: BruvoTheme.borderRadius.pill,
    borderWidth: 1,
    borderColor: BruvoTheme.colors.border,
  },
  secondaryCardBtnText: {
    color: BruvoTheme.colors.textWhite,
    fontSize: 12,
    fontWeight: '600',
  },
  vitalsStrip: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    backgroundColor: BruvoTheme.colors.card,
    borderRadius: 14,
    borderWidth: 1,
    borderColor: BruvoTheme.colors.border,
    padding: 12,
    marginBottom: 14,
  },
  optimalBadge: {
    backgroundColor: 'rgba(0, 229, 188, 0.15)',
    paddingHorizontal: 8,
    paddingVertical: 3,
    borderRadius: 999,
  },
  optimalBadgeText: {
    color: BruvoTheme.colors.primary,
    fontSize: 10,
    fontWeight: 'bold',
  },
  sectionHeader: {
    color: BruvoTheme.colors.textWhite,
    fontSize: 14,
    fontWeight: 'bold',
    marginBottom: 8,
  },
  refillBanner: {
    backgroundColor: BruvoTheme.colors.card,
    borderRadius: 16,
    borderWidth: 1.5,
    borderColor: BruvoTheme.colors.amber,
    padding: 14,
    marginBottom: 12,
  },
  refillHeader: {
    color: BruvoTheme.colors.amber,
    fontSize: 11,
    fontWeight: 'bold',
  },
  refillTag: {
    backgroundColor: 'rgba(245, 158, 11, 0.2)',
    paddingHorizontal: 6,
    paddingVertical: 2,
    borderRadius: 999,
  },
  refillTagText: {
    color: BruvoTheme.colors.amber,
    fontSize: 9,
    fontWeight: 'bold',
  },
  refillDesc: {
    color: BruvoTheme.colors.textWhite,
    fontSize: 12,
    marginTop: 6,
    lineHeight: 16,
  },
  refillBtn: {
    backgroundColor: BruvoTheme.colors.amber,
    borderRadius: 999,
    paddingVertical: 8,
    alignItems: 'center',
    marginTop: 10,
  },
  refillBtnText: {
    color: '#000',
    fontWeight: 'bold',
    fontSize: 12,
  },
  medicineCard: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    backgroundColor: BruvoTheme.colors.card,
    borderRadius: 14,
    borderWidth: 1,
    borderColor: BruvoTheme.colors.border,
    padding: 12,
    marginBottom: 8,
  },
  pillIconBox: {
    width: 36,
    height: 36,
    borderRadius: 18,
    backgroundColor: BruvoTheme.colors.cardElevated,
    justifyContent: 'center',
    alignItems: 'center',
  },
  pillIconBoxTaken: {
    backgroundColor: 'rgba(0, 229, 188, 0.2)',
  },
  medName: {
    color: BruvoTheme.colors.textWhite,
    fontSize: 13,
    fontWeight: 'bold',
  },
  medInstructions: {
    color: BruvoTheme.colors.textMuted,
    fontSize: 11,
    marginTop: 2,
  },
  medBadge: {
    backgroundColor: BruvoTheme.colors.cardElevated,
    paddingHorizontal: 6,
    paddingVertical: 2,
    borderRadius: 999,
  },
  medBadgeLow: {
    backgroundColor: 'rgba(245, 158, 11, 0.2)',
  },
  medBadgeText: {
    color: BruvoTheme.colors.textMuted,
    fontSize: 9,
    fontWeight: 'bold',
  },
  medBadgeTextLow: {
    color: BruvoTheme.colors.amber,
  },
  takenCheckbox: {
    width: 26,
    height: 26,
    borderRadius: 13,
    borderWidth: 1.5,
    borderColor: BruvoTheme.colors.textMuted,
    justifyContent: 'center',
    alignItems: 'center',
  },
  takenCheckboxChecked: {
    backgroundColor: BruvoTheme.colors.primary,
    borderColor: BruvoTheme.colors.primary,
  },
  improvingBadge: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: 'rgba(0, 229, 188, 0.15)',
    paddingHorizontal: 8,
    paddingVertical: 4,
    borderRadius: 999,
  },
  improvingBadgeText: {
    color: BruvoTheme.colors.primary,
    fontSize: 11,
    fontWeight: 'bold',
    marginLeft: 4,
  },
  trendGrid: {
    flexDirection: 'row',
    gap: 8,
    marginTop: 12,
  },
  trendTile: {
    flex: 1,
    backgroundColor: BruvoTheme.colors.cardElevated,
    borderRadius: 12,
    padding: 8,
    alignItems: 'center',
    borderWidth: 1,
    borderColor: BruvoTheme.colors.border,
  },
  trendTileActive: {
    borderColor: BruvoTheme.colors.primary,
    backgroundColor: 'rgba(0, 229, 188, 0.08)',
  },
  trendMonth: {
    color: BruvoTheme.colors.textMuted,
    fontSize: 9,
  },
  trendVal: {
    fontSize: 18,
    fontWeight: 'bold',
    marginVertical: 2,
  },
  trendStatus: {
    fontSize: 9,
    fontWeight: 'bold',
  },
  userBubble: {
    alignSelf: 'flex-end',
    backgroundColor: BruvoTheme.colors.cardElevated,
    padding: 12,
    borderRadius: 16,
    maxWidth: '85%',
    marginBottom: 8,
  },
  aiBubble: {
    alignSelf: 'flex-start',
    backgroundColor: BruvoTheme.colors.card,
    borderWidth: 1,
    borderColor: BruvoTheme.colors.border,
    padding: 12,
    borderRadius: 16,
    maxWidth: '90%',
    marginBottom: 8,
  },
  chatText: {
    color: BruvoTheme.colors.textWhite,
    fontSize: 12,
    lineHeight: 17,
  },
  bulletRow: {
    flexDirection: 'row',
    alignItems: 'flex-start',
    marginTop: 4,
  },
  bulletText: {
    color: BruvoTheme.colors.textWhite,
    fontSize: 11,
    marginLeft: 6,
    flex: 1,
  },
  disclaimerText: {
    color: BruvoTheme.colors.amber,
    fontSize: 10,
    marginTop: 8,
    fontStyle: 'italic',
  },
  suggestChip: {
    backgroundColor: BruvoTheme.colors.cardElevated,
    paddingHorizontal: 12,
    paddingVertical: 6,
    borderRadius: 999,
    marginRight: 8,
    borderWidth: 1,
    borderColor: BruvoTheme.colors.border,
  },
  suggestChipText: {
    color: BruvoTheme.colors.secondary,
    fontSize: 11,
  },
  promptBar: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: BruvoTheme.colors.card,
    borderRadius: 999,
    borderWidth: 1,
    borderColor: BruvoTheme.colors.border,
    paddingHorizontal: 10,
    paddingVertical: 4,
    marginTop: 6,
  },
  promptInput: {
    flex: 1,
    color: BruvoTheme.colors.textWhite,
    fontSize: 12,
    paddingHorizontal: 8,
  },
  sendBtn: {
    width: 32,
    height: 32,
    borderRadius: 16,
    backgroundColor: BruvoTheme.colors.primary,
    justifyContent: 'center',
    alignItems: 'center',
  },
  terminalMetrics: {
    flexDirection: 'row',
    gap: 8,
    marginBottom: 12,
  },
  metricCard: {
    flex: 1,
    backgroundColor: BruvoTheme.colors.card,
    borderRadius: 12,
    borderWidth: 1,
    borderColor: BruvoTheme.colors.border,
    padding: 10,
  },
  metricCardLabel: {
    color: BruvoTheme.colors.textMuted,
    fontSize: 10,
  },
  metricCardVal: {
    color: BruvoTheme.colors.textWhite,
    fontSize: 18,
    fontWeight: 'bold',
    marginVertical: 2,
  },
  metricCardSub: {
    color: BruvoTheme.colors.primary,
    fontSize: 9,
    fontWeight: 'bold',
  },
  servingTokenSquare: {
    width: 40,
    height: 40,
    borderRadius: 8,
    backgroundColor: BruvoTheme.colors.primary,
    justifyContent: 'center',
    alignItems: 'center',
  },
  complaintBox: {
    backgroundColor: BruvoTheme.colors.background,
    borderRadius: 8,
    padding: 8,
    marginTop: 10,
  },
  waitingCard: {
    backgroundColor: BruvoTheme.colors.card,
    borderRadius: 14,
    borderWidth: 1,
    borderColor: BruvoTheme.colors.border,
    padding: 12,
    marginBottom: 8,
  },
  queueTokenBadge: {
    width: 32,
    height: 32,
    borderRadius: 8,
    backgroundColor: BruvoTheme.colors.cardElevated,
    justifyContent: 'center',
    alignItems: 'center',
  },
  callCabinBtn: {
    backgroundColor: 'rgba(0, 229, 188, 0.15)',
    paddingHorizontal: 10,
    paddingVertical: 5,
    borderRadius: 999,
    borderWidth: 1,
    borderColor: 'rgba(0, 229, 188, 0.4)',
  },
  callCabinBtnText: {
    color: BruvoTheme.colors.primary,
    fontSize: 10,
    fontWeight: 'bold',
  },
  callCard: {
    backgroundColor: BruvoTheme.colors.card,
    borderRadius: 12,
    borderWidth: 1,
    borderColor: BruvoTheme.colors.border,
    padding: 10,
    marginBottom: 8,
  },
  callBadge: {
    color: BruvoTheme.colors.primary,
    fontSize: 9,
    fontWeight: 'bold',
  },
  walkInBtn: {
    flexDirection: 'row',
    justifyContent: 'center',
    alignItems: 'center',
    backgroundColor: BruvoTheme.colors.primary,
    borderRadius: 999,
    paddingVertical: 12,
    marginTop: 12,
  },
  walkInBtnText: {
    color: BruvoTheme.colors.onPrimary,
    fontWeight: 'bold',
    fontSize: 13,
  },
  bottomNav: {
    flexDirection: 'row',
    backgroundColor: BruvoTheme.colors.background,
    borderTopWidth: 1,
    borderTopColor: BruvoTheme.colors.border,
    paddingVertical: 8,
    justifyContent: 'space-around',
    position: 'absolute',
    bottom: 0,
    left: 0,
    right: 0,
  },
  navItem: {
    alignItems: 'center',
    paddingHorizontal: 14,
    paddingVertical: 4,
    borderRadius: 999,
  },
  navItemActive: {
    backgroundColor: 'rgba(0, 229, 188, 0.1)',
  },
  navLabel: {
    color: BruvoTheme.colors.textMuted,
    fontSize: 10,
    marginTop: 2,
  },
  navLabelActive: {
    color: BruvoTheme.colors.primary,
    fontWeight: 'bold',
  },
  modalOverlay: {
    flex: 1,
    backgroundColor: 'rgba(0,0,0,0.7)',
    justifyContent: 'flex-end',
  },
  modalContent: {
    backgroundColor: BruvoTheme.colors.card,
    borderTopLeftRadius: 24,
    borderTopRightRadius: 24,
    padding: 16,
    maxHeight: '80%',
  },
  modalHeader: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: 12,
  },
  modalTitle: {
    color: BruvoTheme.colors.textWhite,
    fontSize: 16,
    fontWeight: 'bold',
  },
  notifCard: {
    backgroundColor: BruvoTheme.colors.cardElevated,
    borderRadius: 12,
    padding: 10,
    marginBottom: 8,
  },
  notifCategory: {
    color: BruvoTheme.colors.primary,
    fontSize: 9,
    fontWeight: 'bold',
  },
  notifTitle: {
    color: BruvoTheme.colors.textWhite,
    fontSize: 13,
    fontWeight: 'bold',
    marginTop: 2,
  },
  notifDesc: {
    color: BruvoTheme.colors.textMuted,
    fontSize: 11,
    marginTop: 2,
  },
  notifTime: {
    color: BruvoTheme.colors.textMuted,
    fontSize: 9,
    alignSelf: 'flex-end',
    marginTop: 4,
  },
  walkInModal: {
    backgroundColor: BruvoTheme.colors.card,
    margin: 20,
    borderRadius: 16,
    padding: 16,
    borderWidth: 1,
    borderColor: BruvoTheme.colors.border,
  },
  modalInput: {
    backgroundColor: BruvoTheme.colors.cardElevated,
    borderRadius: 8,
    color: BruvoTheme.colors.textWhite,
    paddingHorizontal: 12,
    paddingVertical: 8,
    marginTop: 10,
  },
});
