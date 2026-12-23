import React, { useEffect, useState } from 'react';
import { api } from '../api/apiClient';

/**
 * Interactive AML AI Chatbot Panel (FR-10).
 * Grounds explanations in live FINAUSENTRY database transactions and AML typologies.
 */
export default function AiAssistantPanel({ initialTxnRef, onClearInitialTxn }) {
  const [messages, setMessages] = useState([
    {
      role: 'ai',
      text: 'Hello! I am the FINAUSENTRY AML Assistant. Ask me to explain any transaction reference (e.g., "Explain TXN-20261105-0002"), summarize live monitoring activity, or explain AML concepts like structuring and SAR workflows.',
      indicators: []
    }
  ]);
  const [input, setInput] = useState('');
  const [loading, setLoading] = useState(false);

  const sendMessage = async (promptText) => {
    const text = (promptText ?? input).trim();
    if (!text) return;

    setMessages((prev) => [...prev, { role: 'user', text }]);
    if (!promptText) setInput('');
    setLoading(true);

    try {
      const res = await api.askAi(text);
      setMessages((prev) => [
        ...prev,
        {
          role: 'ai',
          text: res.reply,
          indicators: res.keyIndicators || [],
          disclaimer: res.disclaimer
        }
      ]);
    } catch (err) {
      setMessages((prev) => [
        ...prev,
        { role: 'ai', text: `Error: ${err.message}`, indicators: [] }
      ]);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (initialTxnRef) {
      sendMessage(`Explain ${initialTxnRef}`);
      if (onClearInitialTxn) onClearInitialTxn();
    }
  }, [initialTxnRef]);

  return (
    <div className="card">
      <h3 className="section-title" style={{ marginBottom: '0.85rem' }}>
        AI Financial Intelligence Assistant
      </h3>
      <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap', marginBottom: '0.8rem' }}>
        <button className="btn btn-secondary btn-sm" onClick={() => sendMessage('Give me a live summary')}>
          Live Risk Summary
        </button>
        <button className="btn btn-secondary btn-sm" onClick={() => sendMessage('Explain TXN-20261105-0002')}>
          Explain TXN-20261105-0002
        </button>
        <button className="btn btn-secondary btn-sm" onClick={() => sendMessage('What is structuring?')}>
          What is Structuring?
        </button>
        <button className="btn btn-secondary btn-sm" onClick={() => sendMessage('How does SAR filing work?')}>
          SAR Workflow
        </button>
      </div>

      <div className="chat-box">
        {messages.map((m, idx) => (
          <div key={idx} className={`chat-msg ${m.role}`}>
            <div>{m.text}</div>
            {m.indicators && m.indicators.length > 0 && (
              <ul style={{ marginTop: '0.45rem', paddingLeft: '1.2rem', color: 'var(--muted)', fontSize: '0.82rem' }}>
                {m.indicators.map((item, i) => (
                  <li key={i}>{item}</li>
                ))}
              </ul>
            )}
            {m.disclaimer && (
              <div style={{ marginTop: '0.45rem', fontSize: '0.75rem', color: 'var(--muted)', fontStyle: 'italic' }}>
                {m.disclaimer}
              </div>
            )}
          </div>
        ))}
        {loading && <div className="chat-msg ai">Analyzing AML records...</div>}
      </div>

      <form
        onSubmit={(e) => {
          e.preventDefault();
          sendMessage();
        }}
        style={{ display: 'flex', gap: '0.6rem' }}
      >
        <input
          placeholder="Ask about a transaction reference, structuring, layering, or live alerts..."
          value={input}
          onChange={(e) => setInput(e.target.value)}
        />
        <button className="btn" type="submit" disabled={loading}>
          Ask AI
        </button>
      </form>
    </div>
  );
}
