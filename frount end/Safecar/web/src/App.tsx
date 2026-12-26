import { useEffect, useMemo, useState } from 'react';
import {
  FileText,
  Home,
  MessageCircle,
  User,
} from 'lucide-react';
import { api } from './api/client';
import { AppLogo } from './components/AppLogo';
import { AuthScreen } from './components/AuthScreens';
import { ChatbotModal } from './components/ChatbotModal';
import { ChecklistView } from './components/ChecklistView';
import { HistoryDetailView } from './components/HistoryDetailView';
import { HomeView } from './components/HomeView';
import { ProfileView } from './components/ProfileView';
import { ReportView } from './components/ReportView';
import { UploadView } from './components/UploadView';
import {
  EXTERIOR_CATEGORIES,
  EXTERIOR_TOTAL,
  INTERIOR_CATEGORIES,
  INTERIOR_TOTAL,
  PAPERWORK_CATEGORIES,
  PAPERWORK_TOTAL,
} from './data/checklists';
import { useT } from './i18n/translations';
import type {
  AppView,
  DamageResponse,
  ImageScanResult,
  InspectionHistory,
  LanguageCode,
} from './types';

const STORAGE_EMAIL_KEY = 'safecar_user_email';
const STORAGE_HISTORY_KEY = 'safecar_local_history';
const STORAGE_LANG_KEY = 'safecar_lang';
const STORAGE_DARK_KEY = 'safecar_dark';

export function App() {
  const [userEmail, setUserEmail] = useState<string | null>(() =>
    localStorage.getItem(STORAGE_EMAIL_KEY)
  );
  const [lang, setLang] = useState<LanguageCode>(
    () => (localStorage.getItem(STORAGE_LANG_KEY) as LanguageCode) || 'en'
  );
  const [darkMode, setDarkMode] = useState<boolean>(
    () => localStorage.getItem(STORAGE_DARK_KEY) === 'true'
  );

  const [view, setView] = useState<AppView>('home');
  const [selectedCar, setSelectedCar] = useState<string>('Toyota Glanza');
  const [carNumber, setCarNumber] = useState<string>('');

  // Persisted individual checklist item IDs (fixes double-counting bug)
  const [checkedIds, setCheckedIds] = useState<Set<string>>(() => new Set());

  // AI Scan results
  const [scanResults, setScanResults] = useState<ImageScanResult[]>([]);
  const [overallDamage, setOverallDamage] = useState<DamageResponse | null>(null);

  // History
  const [localHistory, setLocalHistory] = useState<InspectionHistory[]>(() => {
    try {
      const raw = localStorage.getItem(STORAGE_HISTORY_KEY);
      return raw ? (JSON.parse(raw) as InspectionHistory[]) : [];
    } catch {
      return [];
    }
  });
  const [backendHistory, setBackendHistory] = useState<InspectionHistory[]>([]);
  const [historyLoading, setHistoryLoading] = useState(false);
  const [activeHistoryItem, setActiveHistoryItem] =
    useState<InspectionHistory | null>(null);

  const [chatOpen, setChatOpen] = useState(false);

  const t = useT(lang);

  useEffect(() => {
    document.documentElement.classList.toggle('dark', darkMode);
    localStorage.setItem(STORAGE_DARK_KEY, String(darkMode));
  }, [darkMode]);

  useEffect(() => {
    localStorage.setItem(STORAGE_LANG_KEY, lang);
  }, [lang]);

  useEffect(() => {
    if (!userEmail) return;
    localStorage.setItem(STORAGE_EMAIL_KEY, userEmail);
    setHistoryLoading(true);
    api
      .getHistory(userEmail)
      .then((rows) => setBackendHistory(rows))
      .catch(() => {
        // Backend may be offline; local history still works
      })
      .finally(() => setHistoryLoading(false));
  }, [userEmail]);

  const intCount = useMemo(
    () =>
      INTERIOR_CATEGORIES.flatMap((c) => c.items).filter((i) =>
        checkedIds.has(i.id)
      ).length,
    [checkedIds]
  );
  const extCount = useMemo(
    () =>
      EXTERIOR_CATEGORIES.flatMap((c) => c.items).filter((i) =>
        checkedIds.has(i.id)
      ).length,
    [checkedIds]
  );
  const papCount = useMemo(
    () =>
      PAPERWORK_CATEGORIES.flatMap((c) => c.items).filter((i) =>
        checkedIds.has(i.id)
      ).length,
    [checkedIds]
  );

  const combinedHistory = useMemo(() => {
    return [...localHistory, ...backendHistory];
  }, [localHistory, backendHistory]);

  const toggleChecklistItem = (id: string) => {
    setCheckedIds((prev) => {
      const next = new Set(prev);
      if (next.has(id)) next.delete(id);
      else next.add(id);
      return next;
    });
  };

  const selectAllItems = (ids: string[]) => {
    setCheckedIds((prev) => {
      const next = new Set(prev);
      ids.forEach((id) => next.add(id));
      return next;
    });
  };

  const clearAllItems = (ids: string[]) => {
    setCheckedIds((prev) => {
      const next = new Set(prev);
      ids.forEach((id) => next.delete(id));
      return next;
    });
  };

  const handleSaveToHistory = async () => {
    if (!userEmail) return;
    const score = Math.min(
      100,
      Math.round(((intCount + extCount + papCount) * 100) / 110)
    );
    const statusText =
      score >= 70 ? 'Good' : score >= 40 ? 'Attention' : 'Critical';
    const description = overallDamage
      ? `AI Damage: ${overallDamage.damage_percent}%. Issues: ${
          overallDamage.damages.join(', ') || 'None'
        }`
      : 'Manual checklist inspection completed.';

    const date = new Date().toLocaleDateString('en-GB', {
      day: '2-digit',
      month: 'short',
      year: 'numeric',
    });

    const newItem: InspectionHistory = {
      id: `local-${Date.now()}`,
      carName: selectedCar,
      date,
      interiorCount: intCount,
      exteriorCount: extCount,
      paperworkCount: papCount,
      overallScore: score,
      aiDamagePercent: overallDamage?.damage_percent ?? 0,
      aiDamages: overallDamage?.damages ?? [],
      resultImageUrls: scanResults.map((r) => r.resultImageUrl),
      inputImageUrls: scanResults.map((r) => r.inputImageUrl),
      carNumber,
      status: statusText,
      description,
      source: 'local',
    };

    const updatedLocal = [newItem, ...localHistory];
    setLocalHistory(updatedLocal);
    localStorage.setItem(STORAGE_HISTORY_KEY, JSON.stringify(updatedLocal));

    // Also persist to PHP/MySQL backend (save_report.php)
    try {
      await api.saveReport({
        email: userEmail,
        carName: selectedCar,
        interior: intCount,
        exterior: extCount,
        paperwork: papCount,
        status: statusText,
        description,
      });
    } catch {
      // Saved locally even if backend is offline
    }

    // Reset current session progress
    setCheckedIds(new Set());
    setScanResults([]);
    setOverallDamage(null);
    setCarNumber('');
  };

  if (!userEmail) {
    return (
      <AuthScreen
        lang={lang}
        onLoginSuccess={(email) => {
          setUserEmail(email);
          setView('home');
        }}
      />
    );
  }

  return (
    <div className="min-h-screen bg-slate-50 pb-24 text-slate-900 dark:bg-slate-950 dark:text-slate-100 md:pb-10">
      {/* Top Navbar */}
      <header className="no-print sticky top-0 z-30 border-b border-slate-200/80 bg-white/85 backdrop-blur-md dark:border-slate-800 dark:bg-slate-900/85">
        <div className="mx-auto flex max-w-5xl items-center justify-between px-4 py-3 sm:px-6">
          <button
            type="button"
            onClick={() => setView('home')}
            className="flex items-center gap-3"
          >
            <AppLogo size="sm" />
            <div className="text-left">
              <span className="text-lg font-black tracking-tight text-blue-600 dark:text-blue-400">
                {t('app_name')}
              </span>
              <span className="hidden text-xs text-slate-500 dark:text-slate-400 sm:block">
                {t('ai_tagline')}
              </span>
            </div>
          </button>

          {/* Desktop Nav */}
          <nav className="hidden items-center gap-2 md:flex">
            {(
              [
                ['home', t('home'), Home],
                ['reports', t('reports'), FileText],
                ['profile', t('profile'), User],
              ] as const
            ).map(([key, label, Icon]) => {
              const active = view === key;
              return (
                <button
                  key={key}
                  type="button"
                  onClick={() => setView(key)}
                  className={`inline-flex items-center gap-2 rounded-xl px-4 py-2 text-sm font-bold transition ${
                    active
                      ? 'bg-blue-600/10 text-blue-600 dark:text-blue-400'
                      : 'text-slate-600 hover:bg-slate-100 dark:text-slate-300 dark:hover:bg-slate-800'
                  }`}
                >
                  <Icon className="h-4 w-4" />
                  {label}
                </button>
              );
            })}
          </nav>
        </div>
      </header>

      {/* Main Content */}
      <main className="mx-auto max-w-5xl px-4 py-6 sm:px-6 sm:py-8">
        {view === 'home' && (
          <HomeView
            lang={lang}
            userEmail={userEmail}
            selectedCar={selectedCar}
            onSelectCar={setSelectedCar}
            interiorCount={intCount}
            exteriorCount={extCount}
            paperworkCount={papCount}
            historyList={combinedHistory}
            historyLoading={historyLoading}
            onStartFullScan={() => setView('upload')}
            onOpenInterior={() => setView('interior')}
            onOpenExterior={() => setView('exterior')}
            onOpenPaperwork={() => setView('paperwork')}
            onOpenHistoryItem={(item) => {
              setActiveHistoryItem(item);
              setView('history-detail');
            }}
          />
        )}

        {view === 'upload' && (
          <UploadView
            lang={lang}
            carName={selectedCar}
            carNumber={carNumber}
            onCarNumberChange={setCarNumber}
            scanResults={scanResults}
            overallDamage={overallDamage}
            onScanComplete={(combined, results, num) => {
              setOverallDamage(combined);
              setScanResults(results);
              setCarNumber(num);
            }}
            onResetScan={() => {
              setOverallDamage(null);
              setScanResults([]);
            }}
            onViewReport={() => setView('reports')}
            onBack={() => setView('home')}
          />
        )}

        {view === 'interior' && (
          <ChecklistView
            lang={lang}
            title={t('interior')}
            carName={selectedCar}
            categories={INTERIOR_CATEGORIES}
            totalCount={INTERIOR_TOTAL}
            checkedIds={checkedIds}
            onToggleItem={toggleChecklistItem}
            onSelectAll={selectAllItems}
            onClearAll={clearAllItems}
            onSaveProgress={() => setView('home')}
            onBack={() => setView('home')}
          />
        )}

        {view === 'exterior' && (
          <ChecklistView
            lang={lang}
            title={t('exterior')}
            carName={selectedCar}
            categories={EXTERIOR_CATEGORIES}
            totalCount={EXTERIOR_TOTAL}
            checkedIds={checkedIds}
            onToggleItem={toggleChecklistItem}
            onSelectAll={selectAllItems}
            onClearAll={clearAllItems}
            onSaveProgress={() => setView('home')}
            onBack={() => setView('home')}
          />
        )}

        {view === 'paperwork' && (
          <ChecklistView
            lang={lang}
            title={t('paperwork')}
            carName={selectedCar}
            categories={PAPERWORK_CATEGORIES}
            totalCount={PAPERWORK_TOTAL}
            checkedIds={checkedIds}
            onToggleItem={toggleChecklistItem}
            onSelectAll={selectAllItems}
            onClearAll={clearAllItems}
            onSaveProgress={() => setView('home')}
            onBack={() => setView('home')}
          />
        )}

        {view === 'reports' && (
          <ReportView
            lang={lang}
            carName={selectedCar}
            carNumber={carNumber}
            intCount={intCount}
            extCount={extCount}
            papCount={papCount}
            scanResults={scanResults}
            overallDamage={overallDamage}
            historyList={combinedHistory}
            onSaveToHistory={handleSaveToHistory}
            onOpenHistoryItem={(item) => {
              setActiveHistoryItem(item);
              setView('history-detail');
            }}
            onBack={() => setView('home')}
          />
        )}

        {view === 'history-detail' && activeHistoryItem && (
          <HistoryDetailView
            item={activeHistoryItem}
            onBack={() => setView('home')}
          />
        )}

        {view === 'profile' && (
          <ProfileView
            lang={lang}
            onChangeLang={setLang}
            darkMode={darkMode}
            onToggleDarkMode={() => setDarkMode((d) => !d)}
            userEmail={userEmail}
            onLogout={() => {
              localStorage.removeItem(STORAGE_EMAIL_KEY);
              setUserEmail(null);
            }}
            onDeleteAccount={() => {
              localStorage.removeItem(STORAGE_EMAIL_KEY);
              localStorage.removeItem(STORAGE_HISTORY_KEY);
              setLocalHistory([]);
              setUserEmail(null);
            }}
          />
        )}
      </main>

      {/* Mobile Bottom Navigation */}
      <nav className="no-print fixed bottom-3 left-4 right-4 z-30 flex items-center justify-around rounded-2xl border border-slate-200/80 bg-white/95 p-2 shadow-xl backdrop-blur-md dark:border-slate-800 dark:bg-slate-900/95 md:hidden">
        {(
          [
            ['home', t('home'), Home],
            ['reports', t('reports'), FileText],
            ['profile', t('profile'), User],
          ] as const
        ).map(([key, label, Icon]) => {
          const active = view === key;
          return (
            <button
              key={key}
              type="button"
              onClick={() => setView(key)}
              className={`flex items-center gap-1.5 rounded-xl px-4 py-2 text-xs font-bold transition ${
                active
                  ? 'bg-blue-600/15 text-blue-600 dark:text-blue-400'
                  : 'text-slate-500 dark:text-slate-400'
              }`}
            >
              <Icon className="h-4 w-4" />
              {active && <span>{label}</span>}
            </button>
          );
        })}
      </nav>

      {/* Chatbot FAB */}
      {!chatOpen && (
        <button
          type="button"
          onClick={() => setChatOpen(true)}
          className="no-print fixed bottom-20 right-4 z-40 flex h-14 w-14 items-center justify-center rounded-2xl bg-blue-600 text-white shadow-xl shadow-blue-600/30 transition hover:bg-blue-700 md:bottom-6 md:right-6"
          aria-label="Open AI Assistant"
        >
          <MessageCircle className="h-6 w-6" />
        </button>
      )}
      {chatOpen && <ChatbotModal onClose={() => setChatOpen(false)} />}
    </div>
  );
}
export default App;
