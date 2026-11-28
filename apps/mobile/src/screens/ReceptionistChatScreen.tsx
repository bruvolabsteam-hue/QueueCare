import React, { useState, useRef } from 'react';
import { View, Text, StyleSheet, TextInput, TouchableOpacity, ScrollView, KeyboardAvoidingView, Platform } from 'react-native';

interface Message {
  id: string;
  role: 'user' | 'assistant';
  content: string;
  tokenBooked?: { tokenNumber: number; waitMinutes: number };
}

export default function ReceptionistChatScreen({ navigation }: any) {
  const [messages, setMessages] = useState<Message[]>([
    { id: '1', role: 'assistant', content: 'Hello! Welcome to BruvoFlow Reception Desk. How can I help you today?' }
  ]);
  const [input, setInput] = useState('');
  const [patientName, setPatientName] = useState('');
  const [patientPhone, setPatientPhone] = useState('');
  const scrollViewRef = useRef<ScrollView>(null);

  // Mock clinic ID for demo purposes
  const CLINIC_ID = '9063e8b8-de73-44ce-9a51-5d7311c32281';

  const sendMessage = async (text: string) => {
    if (!text.trim()) return;
    
    // Rudimentary extraction for demo (if user types "My name is X and phone is Y")
    let currentName = patientName;
    let currentPhone = patientPhone;
    if (text.toLowerCase().includes('name is ')) {
      currentName = text.split('name is ')[1].split(' ')[0];
      setPatientName(currentName);
    }
    if (text.match(/\d{10}/)) {
      currentPhone = text.match(/\d{10}/)?.[0] || '';
      setPatientPhone(currentPhone);
    }

    const newMessages = [...messages, { id: Date.now().toString(), role: 'user' as const, content: text }];
    setMessages(newMessages);
    setInput('');

    try {
      const res = await fetch('http://localhost:3000/api/agent/chat', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          message: text,
          history: newMessages,
          clinicId: CLINIC_ID,
          patientName: currentName || 'John Doe', // Fallback for easier testing
          patientPhone: currentPhone || '9876543210' 
        })
      });
      const data = await res.json();
      
      setMessages(prev => [...prev, {
        id: (Date.now() + 1).toString(),
        role: 'assistant',
        content: data.reply,
        tokenBooked: data.tokenBooked
      }]);
    } catch (e) {
      setMessages(prev => [...prev, { id: Date.now().toString(), role: 'assistant', content: 'Network Error.' }]);
    }
  };

  return (
    <KeyboardAvoidingView style={styles.container} behavior={Platform.OS === 'ios' ? 'padding' : undefined}>
      <View style={styles.header}>
        <Text style={styles.headerTitle}>BruvoFlow Reception Desk • Online</Text>
      </View>

      <ScrollView 
        ref={scrollViewRef}
        style={styles.chatArea}
        onContentSizeChange={() => scrollViewRef.current?.scrollToEnd({ animated: true })}
      >
        {messages.map(msg => (
          <View key={msg.id} style={[styles.bubble, msg.role === 'user' ? styles.userBubble : styles.assistantBubble]}>
            <Text style={styles.bubbleText}>{msg.content}</Text>
            
            {msg.tokenBooked && (
              <View style={styles.tokenCard}>
                <Text style={styles.tokenTitle}>Token #{msg.tokenBooked.tokenNumber} Assigned</Text>
                <Text style={styles.tokenSubtitle}>Wait time: {msg.tokenBooked.waitMinutes} mins</Text>
                <TouchableOpacity style={styles.tokenBtn} onPress={() => navigation.navigate('PatientDashboard')}>
                  <Text style={styles.tokenBtnText}>View Live Queue</Text>
                </TouchableOpacity>
              </View>
            )}
          </View>
        ))}
        
        {/* Quick Replies */}
        {messages.length < 3 && (
          <View style={styles.quickReplies}>
            <TouchableOpacity style={styles.chip} onPress={() => sendMessage('Book OPD Token')}>
              <Text style={styles.chipText}>Book OPD Token</Text>
            </TouchableOpacity>
            <TouchableOpacity style={styles.chip} onPress={() => sendMessage('Check Wait Time')}>
              <Text style={styles.chipText}>Check Wait Time</Text>
            </TouchableOpacity>
          </View>
        )}
      </ScrollView>

      <View style={styles.inputArea}>
        <TextInput 
          style={styles.input} 
          value={input} 
          onChangeText={setInput} 
          placeholder="Type your message..."
          placeholderTextColor="#A0AAB2"
          onSubmitEditing={() => sendMessage(input)}
        />
        <TouchableOpacity style={styles.sendBtn} onPress={() => sendMessage(input)}>
          <Text style={styles.sendBtnText}>Send</Text>
        </TouchableOpacity>
      </View>
    </KeyboardAvoidingView>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#0b0f12' },
  header: { padding: 20, paddingTop: 60, backgroundColor: '#151a21', borderBottomWidth: 1, borderBottomColor: '#30363d' },
  headerTitle: { color: '#00e5bc', fontSize: 18, fontWeight: 'bold' },
  chatArea: { flex: 1, padding: 16 },
  bubble: { maxWidth: '85%', padding: 16, borderRadius: 12, marginBottom: 16 },
  userBubble: { alignSelf: 'flex-end', backgroundColor: '#30363d', borderBottomRightRadius: 4 },
  assistantBubble: { alignSelf: 'flex-start', backgroundColor: '#151a21', borderTopLeftRadius: 4, borderWidth: 1, borderColor: '#00e5bc' },
  bubbleText: { color: '#FFF', fontSize: 15, lineHeight: 22 },
  tokenCard: { marginTop: 12, padding: 16, backgroundColor: '#0b0f12', borderRadius: 8, borderWidth: 1, borderColor: '#30363d' },
  tokenTitle: { color: '#00e5bc', fontSize: 16, fontWeight: 'bold', marginBottom: 4 },
  tokenSubtitle: { color: '#A0AAB2', fontSize: 14, marginBottom: 12 },
  tokenBtn: { backgroundColor: '#00e5bc', padding: 12, borderRadius: 6, alignItems: 'center' },
  tokenBtnText: { color: '#0b0f12', fontWeight: 'bold' },
  quickReplies: { flexDirection: 'row', gap: 8, marginTop: 8, marginBottom: 20 },
  chip: { backgroundColor: '#151a21', paddingVertical: 10, paddingHorizontal: 16, borderRadius: 20, borderWidth: 1, borderColor: '#30363d' },
  chipText: { color: '#00e5bc', fontSize: 14 },
  inputArea: { flexDirection: 'row', padding: 16, backgroundColor: '#151a21', borderTopWidth: 1, borderTopColor: '#30363d' },
  input: { flex: 1, backgroundColor: '#0b0f12', color: '#FFF', borderRadius: 24, paddingHorizontal: 20, paddingVertical: 12, marginRight: 12 },
  sendBtn: { backgroundColor: '#00e5bc', borderRadius: 24, paddingHorizontal: 20, justifyContent: 'center' },
  sendBtnText: { color: '#0b0f12', fontWeight: 'bold' }
});
