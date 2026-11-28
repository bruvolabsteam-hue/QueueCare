import React, { useState, useEffect } from 'react';
import { View, Text, StyleSheet, ScrollView, TouchableOpacity } from 'react-native';
import { supabase } from '../lib/supabase';

export default function ClinicQueueDashboardScreen() {
  const [activeToken, setActiveToken] = useState<any>(null);
  const [queue, setQueue] = useState<any[]>([]);

  useEffect(() => {
    // Fetch queue dummy logic
    supabase.from('queues').select('*').order('token_number', { ascending: true })
      .then(({ data }) => {
        if (data) {
          setActiveToken(data.find(q => q.status === 'consulting') || null);
          setQueue(data.filter(q => q.status === 'waiting'));
        }
      });
  }, []);

  const handleCallNext = async () => {
    if (activeToken) {
      await supabase.from('queues').update({ status: 'completed' }).eq('id', activeToken.id);
    }
    if (queue.length > 0) {
      const next = queue[0];
      await supabase.from('queues').update({ status: 'consulting' }).eq('id', next.id);
      setActiveToken(next);
      setQueue(queue.slice(1));
    }
  };

  return (
    <ScrollView style={styles.container}>
      <Text style={styles.header}>BruvoFlow Clinic Dashboard</Text>

      <View style={styles.card}>
        <Text style={styles.cardTitle}>Active Consult</Text>
        <Text style={styles.patientName}>{activeToken ? `Patient ${activeToken.patient_id.substring(0,4)}` : 'None'}</Text>
        <Text style={styles.tokenNumber}>Token #{activeToken?.token_number || '--'}</Text>
      </View>

      <TouchableOpacity style={styles.callBtn} onPress={handleCallNext}>
        <Text style={styles.callBtnText}>Call Next Patient</Text>
      </TouchableOpacity>

      <Text style={styles.sectionTitle}>Queue Feed</Text>
      {queue.map((item) => (
        <View key={item.id} style={styles.queueItem}>
          <Text style={styles.queueToken}>#{item.token_number}</Text>
          <Text style={styles.queueStatus}>{item.status}</Text>
        </View>
      ))}
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#0b0f12', padding: 20 },
  header: { fontSize: 24, color: '#FFF', fontWeight: 'bold', marginBottom: 24, marginTop: 40 },
  card: { backgroundColor: '#151a21', padding: 20, borderRadius: 12, marginBottom: 32, borderLeftWidth: 4, borderLeftColor: '#00e5bc' },
  cardTitle: { color: '#A0AAB2', fontSize: 14, marginBottom: 8 },
  patientName: { color: '#FFF', fontSize: 24, fontWeight: 'bold', marginBottom: 4 },
  tokenNumber: { color: '#00e5bc', fontSize: 16 },
  callBtn: { backgroundColor: '#00e5bc', padding: 16, borderRadius: 8, alignItems: 'center', marginBottom: 32 },
  callBtnText: { color: '#0b0f12', fontSize: 16, fontWeight: 'bold' },
  sectionTitle: { color: '#FFF', fontSize: 18, fontWeight: '600', marginBottom: 16 },
  queueItem: { backgroundColor: '#151a21', padding: 16, borderRadius: 8, flexDirection: 'row', justifyContent: 'space-between', marginBottom: 8 },
  queueToken: { color: '#FFF', fontSize: 16, fontWeight: 'bold' },
  queueStatus: { color: '#F5A623', fontSize: 14 },
});
