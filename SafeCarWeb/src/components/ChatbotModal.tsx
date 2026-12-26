import { useState } from 'react';
import { Bot, Send, X } from 'lucide-react';

interface Message {
  id: string;
  sender: 'bot' | 'user';
  text: string;
}

const QUICK_PROMPTS = [
  'How does AI damage detection work?',
  'What documents are needed for paperwork?',
  'How is the health score calculated?',
];

function getBotReply(input: string): string {
  const q = input.toLowerCase();
  if (q.includes('ai') || q.includes('damage') || q.includes('scan') || q.includes('photo')) {
    return 'Go to "Start Full Scan", upload or capture car exterior photos, enter the license plate number, and click Scan. Our YOLO deep-learning backend (detect.php) marks dents, scratches, and damages with bounding boxes and computes a damage percentage.';
  }
  if (q.includes('paper') || q.includes('doc') || q.includes('rc') || q.includes('insurance')) {
    return 'The Paperwork Verification module covers 42 checks across RC, Insurance Policy, PUC, Service History, Road Tax, Loan/Hypothecation (HP/NOC/Form 35), Ownership Transfer (Form 29/30), Accident History, Legal/VAHAN clearance, and Keys/Manuals.';
  }
  if (q.includes('score') || q.includes('health') || q.includes('report')) {
    return 'The Overall Vehicle Health Score combines your 43 Interior checks, 25 Exterior checks, and 42 Paperwork checks (110 points total), alongside the AI damage severity analysis. You can save reports to MySQL history and export them as PDF.';
  }
  if (q.includes('interior')) {
    return 'The Interior checklist inspects 43 points across Seats & Upholstery, Dashboard, AC, Electronics, Instrument Cluster, Doors & Locks, Cleanliness/Water Damage, Storage, Safety/Airbags, and Accessories.';
  }
  return 'I am the SafeCar Inspection Assistant! Ask me about AI Damage Detection, Interior (43 pts), Exterior (25 pts), Paperwork (42 pts), or PDF Report generation.';
}

export function ChatbotModal({ onClose }: { onClose: () => void }) {
  const [messages, setMessages] = useState<Message[]>([
    {
      id: 'welcome',
      sender: 'bot',
      text: 'Hi! I am your SafeCar AI Assistant. How can I help with your vehicle inspection today?',
    },
  ]);
  const [input, setInput] = useState('');

  const sendMessage = (text: string) => {
    const trimmed = text.trim();
    if (!trimmed) return;
    const userMsg: Message = { id: `u-${Date.now()}`, sender: 'user', text: trimmed };
    const botMsg: Message = {
      id: `b-${Date.now() + 1}`,
      sender: 'bot',
      text: getBotReply(trimmed),
    };
    setMessages((prev) => [...prev, userMsg, botMsg]);
    setInput('');
  };

  return (
    <div className="animate-scale-in fixed bottom-20 right-4 z-50 flex h-[460px] w-[350px] max-w-[calc(100vw-2rem)] flex-col overflow-hidden rounded-3xl border border-slate-200 bg-white shadow-2xl dark:border-slate-800 dark:bg-slate-900 sm:bottom-6 sm:right-6">
      <div className="flex items-center justify-between bg-blue-600 px-4 py-3 text-white">
        <div className="flex items-center gap-2">
          <Bot className="h-5 w-5" />
          <div>
            <p className="text-sm font-bold">SafeCar AI Assistant</p>
            <p className="text-[11px] text-blue-100">Inspection Guide</p>
          </div>
        </div>
        <button
          type="button"
          onClick={onClose}
          className="rounded-full p-1 hover:bg-white/20"
        >
          <X className="h-4 w-4" />
        </button>
      </div>

      <div className="flex-1 space-y-3 overflow-y-auto p-4">
        {messages.map((m) => (
          <div
            key={m.id}
            className={`flex ${m.sender === 'user' ? 'justify-end' : 'justify-start'}`}
          >
            <div
              className={`max-w-[85%] rounded-2xl px-3.5 py-2.5 text-xs leading-relaxed ${
                m.sender === 'user'
                  ? 'bg-blue-600 text-white'
                  : 'bg-slate-100 text-slate-800 dark:bg-slate-800 dark:text-slate-200'
              }`}
            >
              {m.text}
            </div>
          </div>
        ))}
        <div className="flex flex-wrap gap-1.5 pt-1">
          {QUICK_PROMPTS.map((p) => (
            <button
              key={p}
              type="button"
              onClick={() => sendMessage(p)}
              className="rounded-full border border-blue-200 bg-blue-50 px-2.5 py-1 text-[11px] font-medium text-blue-700 hover:bg-blue-100 dark:border-blue-900 dark:bg-blue-950/40 dark:text-blue-300"
            >
              {p}
            </button>
          ))}
        </div>
      </div>

      <form
        onSubmit={(e) => {
          e.preventDefault();
          sendMessage(input);
        }}
        className="flex items-center gap-2 border-t border-slate-200 p-3 dark:border-slate-800"
      >
        <input
          type="text"
          value={input}
          onChange={(e) => setInput(e.target.value)}
          placeholder="Ask about inspection..."
          className="flex-1 rounded-xl bg-slate-100 px-3 py-2 text-xs outline-none focus:ring-2 focus:ring-blue-500 dark:bg-slate-800"
        />
        <button
          type="submit"
          className="rounded-xl bg-blue-600 p-2 text-white hover:bg-blue-700"
        >
          <Send className="h-4 w-4" />
        </button>
      </form>
    </div>
  );
}
