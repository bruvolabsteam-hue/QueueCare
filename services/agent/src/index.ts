import express from 'express';
import cors from 'cors';
import { bookToken } from './tools/bookToken';
import { getQueueStatus } from './tools/getQueueStatus';
import { handleCallCompleted } from './tools/handleCallCompleted';
import { parseLabReport } from './reportParser';
import { handleChatRequest } from './chatReceptionist';

const app = express();
app.use(cors());
app.use(express.json());

app.post('/api/agent/chat', async (req, res) => {
  try {
    const result = await handleChatRequest(req.body);
    res.json(result);
  } catch (err: any) {
    res.status(500).json({ error: err.message });
  }
});

app.get('/health', (req, res) => {
  res.json({ status: 'ok', service: 'bruvoflow-agent' });
});

// Tools endpoints for ElevenLabs webhooks
app.post('/api/agent/book', async (req, res) => {
  try {
    const { clinicId, phone, name } = req.body;
    const result = await bookToken(clinicId, phone, name);
    res.json({ success: true, result });
  } catch (err: any) {
    res.status(500).json({ error: err.message });
  }
});

app.post('/api/agent/queue-status', async (req, res) => {
  try {
    const { clinicId } = req.body;
    const result = await getQueueStatus(clinicId);
    res.json({ success: true, result });
  } catch (err: any) {
    res.status(500).json({ error: err.message });
  }
});

app.post('/api/agent/call-completed', async (req, res) => {
  try {
    const { clinicId, callerPhone, durationSeconds, summary, transcript, audioUrl, actionTaken } = req.body;
    const result = await handleCallCompleted(clinicId, callerPhone, durationSeconds, summary, transcript, audioUrl, actionTaken);
    res.json({ success: true, result });
  } catch (err: any) {
    res.status(500).json({ error: err.message });
  }
});

// Claude Lab Report endpoint
app.post('/api/reports/analyze', async (req, res) => {
  try {
    const { ocrText } = req.body;
    if (!ocrText) return res.status(400).json({ error: 'ocrText is required' });
    const result = await parseLabReport(ocrText);
    res.json({ success: true, result });
  } catch (err: any) {
    res.status(500).json({ error: err.message });
  }
});

const PORT = process.env.PORT || 3000;
app.listen(PORT, () => {
  console.log(`BruvoFlow Agent service listening on port ${PORT}`);
});
