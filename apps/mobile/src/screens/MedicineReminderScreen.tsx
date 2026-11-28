import React, { useEffect, useState } from 'react';
import { View, Text, StyleSheet, ScrollView, TouchableOpacity } from 'react-native';
import { supabase } from '../lib/supabase';

interface Prescription {
  id: string;
  medicine_name: string;
  dosage: string;
  intake_times: string[];
  end_date: string;
  pills_left: number;
}

export default function MedicineReminderScreen() {
  const [prescriptions, setPrescriptions] = useState<Prescription[]>([]);

  useEffect(() => {
    fetchPrescriptions();
  }, []);

  const fetchPrescriptions = async () => {
    // For demo: load any active
    const { data } = await supabase.from('prescriptions').select('*').eq('is_active', true);
    if (data) setPrescriptions(data);
  };

  const handleMarkTaken = async (id: string, currentPills: number) => {
    if (currentPills > 0) {
      await supabase.from('prescriptions').update({ pills_left: currentPills - 1 }).eq('id', id);
      fetchPrescriptions();
    }
  };

  const getDaysLeft = (endDate: string) => {
    const end = new Date(endDate);
    const today = new Date();
    const diff = Math.ceil((end.getTime() - today.getTime()) / (1000 * 3600 * 24));
    return diff > 0 ? diff : 0;
  };

  return (
    <ScrollView style={styles.container}>
      <Text style={styles.header}>My Medicines</Text>

      {prescriptions.map((med) => {
        const daysLeft = getDaysLeft(med.end_date);
        return (
          <View key={med.id} style={styles.card}>
            <View style={styles.cardHeader}>
              <Text style={styles.medName}>{med.medicine_name}</Text>
              <Text style={styles.dosage}>{med.dosage}</Text>
            </View>

            <View style={styles.timesContainer}>
              {med.intake_times.map((time, idx) => (
                <View key={idx} style={styles.timeChip}>
                  <Text style={styles.timeText}>{time}</Text>
                </View>
              ))}
            </View>

            <View style={styles.footer}>
              <Text style={styles.endDate}>Ends on {med.end_date} • {daysLeft} days left</Text>
              <Text style={styles.pillsLeft}>{med.pills_left} pills remaining</Text>
            </View>

            {daysLeft <= 2 && (
              <View style={styles.alertBox}>
                <Text style={styles.alertText}>Refill needed soon!</Text>
                <TouchableOpacity style={styles.alertBtn}>
                  <Text style={styles.alertBtnText}>Book Follow-up Token</Text>
                </TouchableOpacity>
              </View>
            )}

            <TouchableOpacity style={styles.takeBtn} onPress={() => handleMarkTaken(med.id, med.pills_left)}>
              <Text style={styles.takeBtnText}>Mark Taken</Text>
            </TouchableOpacity>
          </View>
        );
      })}

      {prescriptions.length === 0 && (
        <Text style={styles.emptyText}>No active prescriptions. Add one via the AI Receptionist!</Text>
      )}
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#0b0f12', padding: 20 },
  header: { fontSize: 24, color: '#FFF', fontWeight: 'bold', marginBottom: 24, marginTop: 40 },
  card: { backgroundColor: '#151a21', padding: 20, borderRadius: 12, marginBottom: 16 },
  cardHeader: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center', marginBottom: 16 },
  medName: { color: '#FFF', fontSize: 20, fontWeight: 'bold' },
  dosage: { color: '#00e5bc', fontSize: 16, fontWeight: '600' },
  timesContainer: { flexDirection: 'row', gap: 8, marginBottom: 16 },
  timeChip: { backgroundColor: '#0b0f12', paddingVertical: 6, paddingHorizontal: 12, borderRadius: 16, borderWidth: 1, borderColor: '#30363d' },
  timeText: { color: '#A0AAB2', fontSize: 12 },
  footer: { marginBottom: 16 },
  endDate: { color: '#E4E1ED', fontSize: 14 },
  pillsLeft: { color: '#908FA0', fontSize: 12, marginTop: 4 },
  alertBox: { backgroundColor: 'rgba(245, 166, 35, 0.1)', padding: 12, borderRadius: 8, borderWidth: 1, borderColor: '#F5A623', marginBottom: 16, flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' },
  alertText: { color: '#F5A623', fontSize: 14, fontWeight: 'bold' },
  alertBtn: { backgroundColor: '#00e5bc', paddingVertical: 6, paddingHorizontal: 12, borderRadius: 6 },
  alertBtnText: { color: '#0b0f12', fontSize: 12, fontWeight: 'bold' },
  takeBtn: { backgroundColor: '#00e5bc', padding: 16, borderRadius: 8, alignItems: 'center' },
  takeBtnText: { color: '#0b0f12', fontSize: 16, fontWeight: 'bold' },
  emptyText: { color: '#908FA0', textAlign: 'center', marginTop: 40 }
});
