import React from 'react';
import { View, Text, TouchableOpacity, StyleSheet } from 'react-native';

export default function PatientDoneScreen({ navigation }: any) {
  return (
    <View style={styles.container}>
      <View style={styles.card}>
        <View style={styles.iconCircle}>
          <Text style={styles.icon}>✓</Text>
        </View>
        <Text style={styles.title}>Verification Successful</Text>
        <Text style={styles.subtitle}>Your health vault and live OPD queue access are ready.</Text>
        <TouchableOpacity style={styles.btn} onPress={() => navigation.navigate('BruvoMain', { initialRole: 'PATIENT' })}>
          <Text style={styles.btnText}>Go to Patient Dashboard →</Text>
        </TouchableOpacity>
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#F0F6FC', padding: 20, justifyContent: 'center', alignItems: 'center' },
  card: { 
    width: '100%',
    maxWidth: 420,
    backgroundColor: '#FFFFFF', 
    padding: 32, 
    borderRadius: 24, 
    alignItems: 'center', 
    borderWidth: 1,
    borderColor: '#D3E3F2',
    shadowColor: '#0284C7',
    shadowOpacity: 0.08,
    shadowRadius: 20,
    elevation: 4,
  },
  iconCircle: {
    width: 72,
    height: 72,
    borderRadius: 36,
    backgroundColor: '#E0F2FE',
    justifyContent: 'center',
    alignItems: 'center',
    marginBottom: 20,
    borderWidth: 2,
    borderColor: '#BAE6FD',
  },
  icon: { fontSize: 36, color: '#0284C7', fontWeight: '900' },
  title: { fontSize: 24, color: '#0F172A', fontWeight: '800', marginBottom: 8, textAlign: 'center' },
  subtitle: { color: '#64748B', fontSize: 14, textAlign: 'center', marginBottom: 28, lineHeight: 20 },
  btn: { 
    width: '100%',
    backgroundColor: '#0284C7', 
    paddingVertical: 14, 
    borderRadius: 12, 
    alignItems: 'center',
    shadowColor: '#0284C7',
    shadowOpacity: 0.25,
    shadowRadius: 10,
    elevation: 3,
  },
  btnText: { color: '#FFFFFF', fontSize: 15, fontWeight: 'bold' },
});
