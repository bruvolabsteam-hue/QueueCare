import React, { useState } from 'react';
import { View, Text, TextInput, TouchableOpacity, StyleSheet, KeyboardAvoidingView, Platform } from 'react-native';
import { BruvoTheme } from '../theme';

export default function LoginScreen({ navigation }: any) {
  const [role, setRole] = useState<'patient' | 'clinic'>('patient');
  const [phone, setPhone] = useState('+91 98765 43210');
  const [clinicId, setClinicId] = useState('DOC-4921');
  const [pin, setPin] = useState('123456');

  const handleLogin = () => {
    navigation.navigate('OTPVerify', { 
      role, 
      phone: role === 'patient' ? phone : clinicId 
    });
  };

  return (
    <KeyboardAvoidingView style={styles.container} behavior={Platform.OS === 'ios' ? 'padding' : 'height'}>
      <View style={styles.contentCard}>
        <View style={styles.portalBadge}>
          <View style={styles.portalDot} />
          <Text style={styles.topBadge}>BruvoFlow Unified Portal</Text>
        </View>

        <Text style={styles.title}>Welcome Back</Text>
        <Text style={styles.subtitle}>Smart queues, instant reports, zero wait time.</Text>

        <View style={styles.tabs}>
          <TouchableOpacity 
            style={[styles.tab, role === 'patient' && styles.activeTab]} 
            onPress={() => setRole('patient')}
          >
            <Text style={[styles.tabText, role === 'patient' && styles.activeTabText]}>👤 Patient Access</Text>
          </TouchableOpacity>
          <TouchableOpacity 
            style={[styles.tab, role === 'clinic' && styles.activeTab]} 
            onPress={() => setRole('clinic')}
          >
            <Text style={[styles.tabText, role === 'clinic' && styles.activeTabText]}>🏥 Clinic / Doctor</Text>
          </TouchableOpacity>
        </View>

        {role === 'patient' ? (
          <View style={styles.form}>
            <Text style={styles.label}>Enter Mobile Number</Text>
            <TextInput 
              style={styles.inputField}
              value={phone}
              onChangeText={setPhone}
              keyboardType="phone-pad"
              placeholderTextColor={BruvoTheme.colors.textMuted}
            />
            <TouchableOpacity style={styles.btnBlue} onPress={handleLogin}>
              <Text style={styles.btnBlueText}>Send OTP via SMS →</Text>
            </TouchableOpacity>
            <TouchableOpacity style={styles.btnOutline}>
              <Text style={styles.btnOutlineText}>Continue with ABHA ID</Text>
            </TouchableOpacity>
          </View>
        ) : (
          <View style={styles.form}>
            <Text style={styles.label}>Clinic ID / Registered Mobile</Text>
            <TextInput 
              style={styles.inputField}
              value={clinicId}
              onChangeText={setClinicId}
              placeholder="DOC-4921"
              placeholderTextColor={BruvoTheme.colors.textMuted}
            />
            <Text style={[styles.label, { marginTop: 12 }]}>Staff Security PIN</Text>
            <TextInput 
              style={styles.inputField}
              value={pin}
              onChangeText={setPin}
              placeholder="••••••"
              secureTextEntry
              placeholderTextColor={BruvoTheme.colors.textMuted}
            />
            <TouchableOpacity style={styles.btnBlue} onPress={handleLogin}>
              <Text style={styles.btnBlueText}>Access Cabin Terminal →</Text>
            </TouchableOpacity>
          </View>
        )}

        <View style={{ marginTop: 16 }}>
          <TouchableOpacity style={styles.btnSoft} onPress={() => navigation.navigate('ReceptionistChat')}>
            <Text style={styles.btnSoftText}>💬 Chat with AI Receptionist</Text>
          </TouchableOpacity>
        </View>

        <View style={{ marginTop: 14, flexDirection: 'row', justifyContent: 'center' }}>
          <TouchableOpacity 
            onPress={() => navigation.navigate('BruvoMain', { initialRole: role === 'patient' ? 'PATIENT' : 'CLINIC_TERMINAL' })}
            style={{ paddingVertical: 6, paddingHorizontal: 12, borderRadius: 8, backgroundColor: '#E0F2FE' }}
          >
            <Text style={{ fontSize: 11, color: '#0284C7', fontWeight: '700' }}>
              ⚡ Direct {role === 'patient' ? 'Patient' : 'Clinic'} Dashboard Access →
            </Text>
          </TouchableOpacity>
        </View>
      </View>
    </KeyboardAvoidingView>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#F0F6FC', // Calming soft light blue
    paddingHorizontal: 20,
    justifyContent: 'center',
    alignItems: 'center',
  },
  contentCard: {
    width: '100%',
    maxWidth: 420,
    backgroundColor: '#FFFFFF', // Pure white elevated card
    borderRadius: 24,
    padding: 26,
    borderWidth: 1,
    borderColor: '#D3E3F2',
    shadowColor: '#0284C7',
    shadowOffset: { width: 0, height: 6 },
    shadowOpacity: 0.08,
    shadowRadius: 20,
    elevation: 4,
  },
  portalBadge: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: '#E0F2FE',
    alignSelf: 'flex-start',
    paddingHorizontal: 10,
    paddingVertical: 4,
    borderRadius: 999,
    marginBottom: 12,
  },
  portalDot: {
    width: 6,
    height: 6,
    borderRadius: 3,
    backgroundColor: '#0284C7',
    marginRight: 6,
  },
  topBadge: {
    fontSize: 11,
    color: '#0284C7',
    fontWeight: '700',
  },
  title: {
    fontSize: 26,
    fontWeight: '800',
    color: '#0F172A',
    marginBottom: 4,
  },
  subtitle: {
    fontSize: 13,
    color: '#64748B',
    marginBottom: 20,
    lineHeight: 18,
  },
  tabs: {
    flexDirection: 'row',
    backgroundColor: '#F1F5F9',
    borderRadius: 12,
    padding: 4,
    marginBottom: 22,
    borderWidth: 1,
    borderColor: '#E2E8F0',
  },
  tab: {
    flex: 1,
    paddingVertical: 10,
    alignItems: 'center',
    borderRadius: 9,
  },
  activeTab: {
    backgroundColor: '#FFFFFF',
    shadowColor: '#0F172A',
    shadowOpacity: 0.06,
    shadowRadius: 6,
    elevation: 2,
  },
  tabText: {
    fontSize: 13,
    fontWeight: '600',
    color: '#64748B',
  },
  activeTabText: {
    color: '#0284C7',
    fontWeight: '700',
  },
  form: {
    width: '100%',
  },
  label: {
    fontSize: 12,
    color: '#334155',
    fontWeight: '600',
    marginBottom: 6,
  },
  inputField: {
    width: '100%',
    backgroundColor: '#F8FAFC',
    borderWidth: 1.5,
    borderColor: '#CBD5E1',
    borderRadius: 12,
    paddingHorizontal: 14,
    paddingVertical: 12,
    color: '#0F172A',
    fontSize: 15,
    marginBottom: 16,
  },
  btnBlue: {
    backgroundColor: '#0284C7',
    paddingVertical: 14,
    borderRadius: 12,
    alignItems: 'center',
    marginBottom: 10,
    shadowColor: '#0284C7',
    shadowOpacity: 0.25,
    shadowRadius: 10,
    elevation: 3,
  },
  btnBlueText: {
    color: '#FFFFFF',
    fontWeight: '700',
    fontSize: 15,
  },
  btnOutline: {
    backgroundColor: 'transparent',
    borderWidth: 1.5,
    borderColor: '#BAE6FD',
    paddingVertical: 12,
    borderRadius: 12,
    alignItems: 'center',
  },
  btnOutlineText: {
    color: '#0284C7',
    fontSize: 14,
    fontWeight: '600',
  },
  btnSoft: {
    backgroundColor: '#F0F9FF',
    borderWidth: 1,
    borderColor: '#BAE6FD',
    paddingVertical: 12,
    borderRadius: 12,
    alignItems: 'center',
  },
  btnSoftText: {
    color: '#0369A1',
    fontSize: 13,
    fontWeight: '600',
  },
});
