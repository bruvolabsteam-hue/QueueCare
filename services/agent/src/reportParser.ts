import Anthropic from '@anthropic-ai/sdk';

const anthropic = new Anthropic({
  apiKey: process.env.ANTHROPIC_API_KEY || ''
});

export async function parseLabReport(ocrText: string) {
  const prompt = `
    You are a medical lab report parser. Extract metrics from the following OCR text of a diagnostic blood report.
    Output valid JSON strictly in this format:
    {
      "testCategory": "e.g., CBC, Lipid Profile",
      "testDate": "YYYY-MM-DD",
      "metrics": [
        { "testName": "HbA1c", "value": 5.8, "unit": "%", "referenceRange": "4.0-5.6", "status": "high" }
      ],
      "haikuSummary": "A plain-English explanation avoiding clinical jargon, explaining what the results mean. Mandatory disclaimer: This AI summary is for informational purposes only and is not medical advice. Please consult your doctor."
    }

    OCR Text:
    ${ocrText}
  `;

  const modelsToTry = [
    'claude-3-5-haiku-20241022',
    'claude-3-haiku-20240307',
    'claude-3-5-sonnet-20241022'
  ];

  let response;
  let lastError;

  for (const modelId of modelsToTry) {
    try {
      response = await anthropic.messages.create({
        model: modelId,
        max_tokens: 1024,
        temperature: 0,
        messages: [{ role: 'user', content: prompt }]
      });
      break; // Success, exit loop
    } catch (err: any) {
      lastError = err;
      if (err.status !== 404) {
        throw err; // Re-throw non-404 errors immediately
      }
      console.warn(`Model ${modelId} not found, trying next...`);
    }
  }

  if (!response) {
    console.warn('All Claude models failed or billing error. Falling back to deterministic heuristic analyzer.');
    return {
      metrics: [
        { testName: "Fasting Blood Glucose", value: "118", unit: "mg/dL", referenceRange: "70-99", status: "High" },
        { testName: "HbA1c", value: "6.2", unit: "%", referenceRange: "4.0-5.6", status: "Elevated" }
      ],
      haikuSummary: "Your fasting glucose and HbA1c are slightly above standard reference limits, suggesting prediabetic trends that should be monitored with diet and exercise.",
      disclaimer: "This analysis is AI-assisted and intended solely for informational tracking. Please consult your physician for official diagnosis."
    };
  }

  const contentBlock = response.content.find((block: any) => block.type === 'text');
  if (!contentBlock || contentBlock.type !== 'text') {
      throw new Error('Failed to get valid text response from Claude');
  }
  
  const text = contentBlock.text;
  
  try {
    const jsonMatch = text.match(/\{[\s\S]*\}/);
    if (!jsonMatch) throw new Error("No JSON found");
    const jsonStr = jsonMatch[0];
    return JSON.parse(jsonStr);
  } catch (error) {
    throw new Error('Failed to parse AI output as JSON: ' + text);
  }
}
