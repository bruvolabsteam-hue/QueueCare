import React, { useEffect, useState } from 'react';
import { View, Text, TouchableOpacity, StyleSheet, ScrollView } from 'react-native';
import { supabase } from '../lib/supabase';

export default function PatientDashboardScreen({ navigation }: any) {
  const [token, setToken] = useState<any>(null);

  useEffect(() => {
    // Dummy fetch for current patient's token
    const fetchToken = async () => {
      const { data } = await supabase.from('queues').select('*').limit(1).single();
      if (data) setToken(data);
    };
    fetchToken();

    const sub = supabase
      .channel('queues_changes')
      .on('postgres_changes', { event: '*', schema: 'public', table: 'queues' }, payload => {
        if (token && (payload.new as any).id === token.id) setToken(payload.new);
      })
      .subscribe();

    return () => { supabase.removeChannel(sub); };
  }, [token?.id]);

  return (
    <ScrollView style={styles.container}>
      <Text style={styles.header}>BruvoFlow Patient Dashboard</Text>
      
      <View style={styles.card}>
        <Text style={styles.cardTitle}>Live OPD Token</Text>
        <Text style={styles.tokenNumber}>#{token?.token_number || '42'}</Text>
        <Text style={styles.status}>Status: <Text style={styles.activeStatus}>{token?.status || 'Waiting'}</Text></Text>
        <Text style={styles.estimate}>Estimated wait time: {token?.estimated_wait_minutes || 15} mins</Text>
      </View>

      <TouchableOpacity style={styles.actionBtn} onPress={() => navigation.navigate('ReportExplainer')}>
        <Text style={styles.actionBtnText}>View AI Lab Reports</Text>
      </TouchableOpacity>

      <TouchableOpacity style={styles.actionBtn} onPress={() => navigation.navigate('MedicineReminder')}>
        <Text style={styles.actionBtnText}>My Medicines & Reminders</Text>
      </TouchableOpacity>

      <TouchableOpacity style={[styles.actionBtn, styles.chatBtn]} onPress={() => navigation.navigate('ReceptionistChat')}>
        <Text style={styles.actionBtnText}>Chat with AI Receptionist</Text>
      </TouchableOpacity>
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#0b0f12', padding: 20 },
  header: { fontSize: 24, color: '#FFF', fontWeight: 'bold', marginBottom: 24, marginTop: 40 },
  card: { backgroundColor: '#151a21', padding: 24, borderRadius: 12, marginBottom: 20, alignItems: 'center' },
  cardTitle: { color: '#A0AAB2', fontSize: 14, marginBottom: 8 },
  tokenNumber: { color: '#00e5bc', fontSize: 48, fontWeight: 'bold', marginBottom: 8 },
  status: { color: '#FFF', fontSize: 16, marginBottom: 4 },
  activeStatus: { color: '#F5A623', fontWeight: '600' },
  estimate: { color: '#908FA0', fontSize: 12 },
  actionBtn: { backgroundColor: '#00e5bc', padding: 16, borderRadius: 8, alignItems: 'center', marginBottom: 12 },
  chatBtn: { backgroundColor: '#151a21', borderWidth: 1, borderColor: '#00e5bc' },
  actionBtnText: { color: '#0b0f12', fontSize: 16, fontWeight: 'bold' }
});
