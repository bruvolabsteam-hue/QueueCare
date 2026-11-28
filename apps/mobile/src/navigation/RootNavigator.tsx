import React from 'react';
import { createNativeStackNavigator } from '@react-navigation/native-stack';
import SplashScreen from '../screens/SplashScreen';
import LoginScreen from '../screens/LoginScreen';
import OTPVerifyScreen from '../screens/OTPVerifyScreen';
import PatientDoneScreen from '../screens/PatientDoneScreen';
import ClinicDoneScreen from '../screens/ClinicDoneScreen';
import PatientDashboardScreen from '../screens/PatientDashboardScreen';
import ClinicQueueDashboardScreen from '../screens/ClinicQueueDashboardScreen';
import ReportExplainerScreen from '../screens/ReportExplainerScreen';
import ReceptionistChatScreen from '../screens/ReceptionistChatScreen';
import MedicineReminderScreen from '../screens/MedicineReminderScreen';
import BruvoMainAppScreen from '../screens/BruvoMainAppScreen';

export type RootStackParamList = {
  Splash: undefined;
  Login: undefined;
  OTPVerify: { role: 'patient' | 'clinic'; phone: string };
  PatientDone: undefined;
  ClinicDone: undefined;
  PatientDashboard: undefined;
  ClinicQueueDashboard: undefined;
  ReportExplainer: undefined;
  ReceptionistChat: undefined;
  MedicineReminder: undefined;
  BruvoMain: { initialRole?: 'PATIENT' | 'CLINIC_TERMINAL' };
};

const Stack = createNativeStackNavigator<RootStackParamList>();

export default function RootNavigator() {
  return (
    <Stack.Navigator 
      initialRouteName="Splash"
      screenOptions={{
        headerStyle: { backgroundColor: '#FFFFFF' },
        headerTintColor: '#0284C7',
        headerTitleStyle: { fontWeight: 'bold' },
      }}
    >
      <Stack.Screen name="Splash" component={SplashScreen} options={{ headerShown: false }} />
      <Stack.Screen name="Login" component={LoginScreen} options={{ title: 'BruvoFlow - Login', headerShown: false }} />
      <Stack.Screen name="OTPVerify" component={OTPVerifyScreen} options={{ title: 'BruvoFlow - Verify' }} />
      <Stack.Screen name="PatientDone" component={PatientDoneScreen} options={{ headerShown: false }} />
      <Stack.Screen name="ClinicDone" component={ClinicDoneScreen} options={{ headerShown: false }} />
      <Stack.Screen name="PatientDashboard" component={PatientDashboardScreen} options={{ title: 'BruvoFlow - Patient', headerShown: false }} />
      <Stack.Screen name="ClinicQueueDashboard" component={ClinicQueueDashboardScreen} options={{ title: 'BruvoFlow - Clinic', headerShown: false }} />
      <Stack.Screen name="ReportExplainer" component={ReportExplainerScreen} options={{ title: 'BruvoFlow - AI Report' }} />
      <Stack.Screen name="ReceptionistChat" component={ReceptionistChatScreen} options={{ headerShown: false }} />
      <Stack.Screen name="MedicineReminder" component={MedicineReminderScreen} options={{ title: 'BruvoFlow - Medicines' }} />
      <Stack.Screen name="BruvoMain" component={BruvoMainAppScreen} options={{ headerShown: false }} />
    </Stack.Navigator>
  );
}
