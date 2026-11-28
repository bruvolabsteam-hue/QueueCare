import React, { useState } from 'react';
import { View, Text, StyleSheet, ScrollView, TextInput, TouchableOpacity } from 'react-native';

export default function ReportExplainerScreen() {
  const [text, setText] = useState('');
  const [result, setResult] = useState<any>(null);

  const handleAnalyze = async () => {
    try {
      const res = await fetch('http://localhost:3000/api/reports/analyze', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ ocrText: text })
      });
      const data = await res.json();
      setResult(data.result);
    } catch (e) {
      console.error(e);
    }
  };

  return (
    <View style={styles.container}>
      <Text style={styles.header}>Report Explainer</Text>
      
      <ScrollView style={styles.chatContainer}>
        {!result ? (
          <>
            <TextInput 
              style={styles.input} 
              multiline 
              placeholder="Paste lab report text here..." 
              placeholderTextColor="#A0AAB2"
              value={text} 
              onChangeText={setText} 
            />
            <TouchableOpacity style={styles.btn} onPress={handleAnalyze}>
              <Text style={styles.btnText}>Analyze with AI</Text>
            </TouchableOpacity>
          </>
        ) : (
          <>
            <View style={styles.aiMessage}>
              <Text style={styles.messageText}>{result?.haikuSummary}</Text>
            </View>
            <View style={styles.metricsBox}>
              {result?.metrics?.map((m: any, i: number) => (
                <Text key={i} style={styles.metricText}>• {m.testName}: {m.value} {m.unit} ({m.status})</Text>
              ))}
            </View>
          </>
        )}
      </ScrollView>
    </View>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#0b0f12' },
  header: { fontSize: 20, color: '#FFF', fontWeight: 'bold', padding: 20, paddingTop: 60, backgroundColor: '#151a21' },
  chatContainer: { flex: 1, padding: 20 },
  input: { backgroundColor: '#151a21', color: '#FFF', padding: 16, borderRadius: 12, height: 120, textAlignVertical: 'top', marginBottom: 16 },
  btn: { backgroundColor: '#00e5bc', padding: 16, borderRadius: 8, alignItems: 'center' },
  btnText: { color: '#0b0f12', fontSize: 16, fontWeight: 'bold' },
  aiMessage: { backgroundColor: '#151a21', padding: 16, borderRadius: 12, borderTopLeftRadius: 4, marginBottom: 20, borderWidth: 1, borderColor: '#00e5bc' },
  messageText: { color: '#E4E1ED', fontSize: 15, lineHeight: 22 },
  metricsBox: { padding: 16, backgroundColor: '#11151a', borderRadius: 8 },
  metricText: { color: '#A0AAB2', fontSize: 14, marginBottom: 4 }
});
