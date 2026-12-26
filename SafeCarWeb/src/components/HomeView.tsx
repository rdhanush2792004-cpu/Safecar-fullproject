import { useMemo, useState } from 'react';
import {
  Bell,
  Car,
  CheckCircle2,
  ClipboardCheck,
  FileText,
  Search,
  Sparkles,
  Star,
  Wrench,
  X,
} from 'lucide-react';
import { CAR_LIST } from '../data/checklists';
import type { InspectionHistory, LanguageCode } from '../types';
import { useT } from '../i18n/translations';

interface HomeViewProps {
  lang: LanguageCode;
  userEmail: string;
  selectedCar: string;
  onSelectCar: (car: string) => void;
  interiorCount: number;
  exteriorCount: number;
  paperworkCount: number;
  historyList: InspectionHistory[];
  historyLoading: boolean;
  onStartFullScan: () => void;
  onOpenInterior: () => void;
  onOpenExterior: () => void;
  onOpenPaperwork: () => void;
  onOpenHistoryItem: (item: InspectionHistory) => void;
}

export function HomeView({
  lang,
  userEmail,
  selectedCar,
  onSelectCar,
  interiorCount,
  exteriorCount,
  paperworkCount,
  historyList,
  historyLoading,
  onStartFullScan,
  onOpenInterior,
  onOpenExterior,
  onOpenPaperwork,
  onOpenHistoryItem,
}: HomeViewProps) {
  const t = useT(lang);
  const [showCarModal, setShowCarModal] = useState(false);
  const [searchQuery, setSearchQuery] = useState('');
  const [showAllHistory, setShowAllHistory] = useState(false);
  const [showNotifications, setShowNotifications] = useState(false);

  const greeting = useMemo(() => {
    const h = new Date().getHours();
    if (h < 12) return 'Good Morning';
    if (h < 17) return 'Good Afternoon';
    return 'Good Evening';
  }, []);

  const displayName = userEmail.split('@')[0] || 'User';
  const capitalizedName = displayName.charAt(0).toUpperCase() + displayName.slice(1);

  const filteredCars = useMemo(
    () => CAR_LIST.filter((c) => c.toLowerCase().includes(searchQuery.toLowerCase())),
    [searchQuery]
  );

  const displayedHistory = showAllHistory ? historyList : historyList.slice(0, 6);

  return (
    <div className="animate-fade-up space-y-8">
      {/* Top Header */}
      <div className="flex items-center justify-between">
        <div>
          <p className="text-sm font-medium text-slate-500 dark:text-slate-400">
            {greeting},
          </p>
          <h1 className="text-2xl font-black tracking-tight text-slate-900 dark:text-white sm:text-3xl">
            {capitalizedName}
          </h1>
        </div>
        <div className="relative">
          <button
            type="button"
            onClick={() => setShowNotifications((v) => !v)}
            className="flex h-11 w-11 items-center justify-center rounded-full bg-slate-200/70 text-blue-600 transition hover:bg-slate-300/70 dark:bg-slate-800 dark:text-blue-400"
            aria-label="Notifications"
          >
            <Bell className="h-5 w-5" />
          </button>
          {showNotifications && (
            <div className="absolute right-0 z-30 mt-2 w-72 rounded-2xl border border-slate-200 bg-white p-4 shadow-xl dark:border-slate-800 dark:bg-slate-900">
              <p className="text-xs font-bold uppercase tracking-wider text-slate-400">
                Notifications
              </p>
              <div className="mt-2 space-y-2 text-xs text-slate-600 dark:text-slate-300">
                <p className="rounded-xl bg-blue-50 p-2.5 dark:bg-blue-950/40">
                  AI Damage Detection engine is ready for vehicle exterior analysis.
                </p>
                <p className="rounded-xl bg-slate-50 p-2.5 dark:bg-slate-800">
                  Complete all 110 inspection points for an accurate health score.
                </p>
              </div>
            </div>
          )}
        </div>
      </div>

      {/* Vehicle Picker Card */}
      <button
        type="button"
        onClick={() => setShowCarModal(true)}
        className="shimmer-hover relative flex w-full items-center gap-4 overflow-hidden rounded-3xl bg-gradient-to-r from-blue-600 via-blue-600 to-indigo-600 p-5 text-left text-white shadow-lg shadow-blue-600/25 transition duration-300 hover:-translate-y-0.5 hover:shadow-xl hover:shadow-blue-600/30"
      >
        <div className="flex h-14 w-14 shrink-0 items-center justify-center rounded-2xl bg-white/15 backdrop-blur-sm">
          <Car className="h-7 w-7" />
        </div>
        <div className="min-w-0 flex-1">
          <div className="flex items-center gap-2">
            <span className="inline-flex h-2 w-2 rounded-full bg-emerald-400">
              <span className="h-2 w-2 animate-ping rounded-full bg-emerald-400" />
            </span>
            <span className="text-[11px] font-bold uppercase tracking-wider text-blue-100">
              Active Vehicle
            </span>
          </div>
          <p className="mt-0.5 truncate text-lg font-bold">
            {selectedCar || t('select_vehicle')}
          </p>
          <p className="text-xs text-blue-100/90">
            AI-Driven Inspection Ready • Click to switch vehicle
          </p>
        </div>
        <Search className="h-5 w-5 shrink-0 text-white/80" />
      </button>

      {/* Live Inspection Readiness Strip */}
      <div className="grid grid-cols-3 gap-3 rounded-3xl border border-slate-200/80 bg-white p-4 shadow-sm dark:border-slate-800 dark:bg-slate-900">
        {[
          { label: t('interior'), count: interiorCount, total: 43, bar: 'bg-emerald-500' },
          { label: t('exterior'), count: exteriorCount, total: 25, bar: 'bg-amber-500' },
          { label: t('paperwork'), count: paperworkCount, total: 42, bar: 'bg-indigo-500' },
        ].map((stat) => {
          const pct = Math.round((stat.count * 100) / stat.total);
          return (
            <div key={stat.label} className="space-y-1.5">
              <div className="flex items-center justify-between text-xs">
                <span className="font-bold text-slate-700 dark:text-slate-200">
                  {stat.label}
                </span>
                <span className="font-semibold text-slate-500 dark:text-slate-400">
                  {pct}%
                </span>
              </div>
              <div className="h-2 w-full overflow-hidden rounded-full bg-slate-100 dark:bg-slate-800">
                <div
                  className={`h-full rounded-full transition-all duration-500 ${stat.bar}`}
                  style={{ width: `${pct}%` }}
                />
              </div>
            </div>
          );
        })}
      </div>

      {/* Premium Diagnostics */}
      <div>
        <h2 className="mb-4 text-sm font-bold uppercase tracking-wider text-blue-600 dark:text-blue-400">
          Premium Diagnostics
        </h2>

        {/* Start Full Scan Hero */}
        <button
          type="button"
          onClick={onStartFullScan}
          className="shimmer-hover group relative flex h-48 w-full flex-col items-center justify-center overflow-hidden rounded-3xl bg-gradient-to-br from-slate-900 via-slate-900 to-blue-950 p-6 text-center text-white shadow-xl transition duration-300 hover:-translate-y-0.5 hover:shadow-2xl"
        >
          <div className="pointer-events-none absolute inset-0 bg-[radial-gradient(circle_at_top_right,rgba(34,211,238,0.16),transparent_55%)]" />
          <div className="animate-float-slow flex h-14 w-14 items-center justify-center rounded-2xl bg-white/10 ring-1 ring-white/15 transition group-hover:scale-110">
            <Sparkles className="h-7 w-7 text-cyan-400" />
          </div>
          <h3 className="mt-3 text-2xl font-extrabold tracking-tight">{t('full_scan')}</h3>
          <p className="mt-1 text-xs font-bold tracking-widest text-cyan-400">
            {t('ai_comprehensive')}
          </p>
        </button>

        {/* Interior, Exterior, Paperwork */}
        <div className="mt-4 grid grid-cols-1 gap-4 sm:grid-cols-3">
          <button
            type="button"
            onClick={onOpenInterior}
            className="group flex flex-col items-start justify-between rounded-3xl border border-emerald-200/60 bg-emerald-50/80 p-5 text-left transition duration-200 hover:-translate-y-0.5 hover:bg-emerald-100/80 hover:shadow-md dark:border-emerald-900/40 dark:bg-emerald-950/40 dark:hover:bg-emerald-950/60"
          >
            <div className="flex h-11 w-11 items-center justify-center rounded-2xl bg-emerald-600 text-white shadow-sm transition group-hover:scale-105">
              <ClipboardCheck className="h-5 w-5" />
            </div>
            <div className="mt-4">
              <p className="text-lg font-bold text-slate-900 dark:text-white">
                {t('interior')}
              </p>
              <p className="text-xs text-slate-500 dark:text-slate-400">
                AI Cabin Scan • {interiorCount}/43 pts
              </p>
            </div>
          </button>

          <button
            type="button"
            onClick={onOpenExterior}
            className="group flex flex-col items-start justify-between rounded-3xl border border-amber-200/60 bg-amber-50/80 p-5 text-left transition duration-200 hover:-translate-y-0.5 hover:bg-amber-100/80 hover:shadow-md dark:border-amber-900/40 dark:bg-amber-950/40 dark:hover:bg-amber-950/60"
          >
            <div className="flex h-11 w-11 items-center justify-center rounded-2xl bg-amber-500 text-white shadow-sm transition group-hover:scale-105">
              <Wrench className="h-5 w-5" />
            </div>
            <div className="mt-4">
              <p className="text-lg font-bold text-slate-900 dark:text-white">
                {t('exterior')}
              </p>
              <p className="text-xs text-slate-500 dark:text-slate-400">
                360° Vision • {exteriorCount}/25 pts
              </p>
            </div>
          </button>

          <button
            type="button"
            onClick={onOpenPaperwork}
            className="group flex flex-col items-start justify-between rounded-3xl border border-indigo-200/60 bg-indigo-50/80 p-5 text-left transition duration-200 hover:-translate-y-0.5 hover:bg-indigo-100/80 hover:shadow-md dark:border-indigo-900/40 dark:bg-indigo-950/40 dark:hover:bg-indigo-950/60"
          >
            <div className="flex h-11 w-11 items-center justify-center rounded-2xl bg-indigo-600 text-white shadow-sm transition group-hover:scale-105">
              <FileText className="h-5 w-5" />
            </div>
            <div className="mt-4">
              <p className="text-lg font-bold text-slate-900 dark:text-white">
                {t('paperwork')}
              </p>
              <p className="text-xs text-slate-500 dark:text-slate-400">
                Doc Verification • {paperworkCount}/42 pts
              </p>
            </div>
          </button>
        </div>
      </div>

      {/* Inspection History */}
      <div>
        <div className="mb-4 flex items-center justify-between">
          <h2 className="text-lg font-bold text-slate-900 dark:text-white">
            {t('inspection_history')}
          </h2>
          {historyList.length > 6 && (
            <button
              type="button"
              onClick={() => setShowAllHistory((v) => !v)}
              className="text-xs font-bold text-blue-600 hover:underline dark:text-blue-400"
            >
              {showAllHistory ? 'Show Less' : `View All (${historyList.length})`}
            </button>
          )}
        </div>

        {historyLoading ? (
          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3">
            {[1, 2, 3].map((n) => (
              <div
                key={n}
                className="h-28 animate-pulse rounded-3xl bg-slate-200 dark:bg-slate-800"
              />
            ))}
          </div>
        ) : historyList.length === 0 ? (
          <div className="flex flex-col items-center justify-center rounded-3xl border border-dashed border-slate-300 bg-white/60 p-10 text-center dark:border-slate-700 dark:bg-slate-900/50">
            <Search className="h-10 w-10 text-slate-300 dark:text-slate-600" />
            <p className="mt-3 font-bold text-slate-700 dark:text-slate-300">
              {t('no_inspections')}
            </p>
            <p className="mt-1 text-xs text-slate-500 dark:text-slate-400">
              {t('start_first_scan')}
            </p>
          </div>
        ) : (
          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3">
            {displayedHistory.map((item) => (
              <button
                key={item.id}
                type="button"
                onClick={() => onOpenHistoryItem(item)}
                className="flex flex-col justify-between rounded-3xl border border-slate-200/80 bg-white p-5 text-left shadow-sm transition hover:border-blue-300 hover:shadow-md dark:border-slate-800 dark:bg-slate-900 dark:hover:border-blue-700"
              >
                <div className="flex w-full items-center justify-between">
                  <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-blue-50 text-blue-600 dark:bg-blue-950/60 dark:text-blue-400">
                    {item.overallScore >= 80 ? (
                      <CheckCircle2 className="h-5 w-5 text-emerald-500" />
                    ) : (
                      <Star className="h-5 w-5" />
                    )}
                  </div>
                  <span
                    className={`text-sm font-black ${
                      item.overallScore >= 70
                        ? 'text-emerald-600 dark:text-emerald-400'
                        : item.overallScore >= 40
                          ? 'text-amber-600 dark:text-amber-400'
                          : 'text-red-600 dark:text-red-400'
                    }`}
                  >
                    {item.overallScore}%
                  </span>
                </div>
                <div className="mt-4">
                  <p className="truncate font-bold text-slate-900 dark:text-white">
                    {item.carName}
                    {item.carNumber ? ` • ${item.carNumber}` : ''}
                  </p>
                  <p className="mt-0.5 text-xs text-slate-500 dark:text-slate-400">
                    {item.date}
                    {item.source === 'backend' ? ' • Cloud' : ''}
                  </p>
                </div>
              </button>
            ))}
          </div>
        )}
      </div>

      {/* Vehicle Picker Modal */}
      {showCarModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 p-4 backdrop-blur-sm">
          <div className="animate-scale-in flex max-h-[80vh] w-full max-w-md flex-col rounded-3xl bg-white p-6 shadow-2xl dark:bg-slate-900">
            <div className="flex items-center justify-between">
              <h3 className="text-xl font-black">Vehicle Fleet</h3>
              <button
                type="button"
                onClick={() => setShowCarModal(false)}
                className="rounded-full p-1.5 hover:bg-slate-100 dark:hover:bg-slate-800"
              >
                <X className="h-5 w-5" />
              </button>
            </div>
            <div className="relative mt-4">
              <Search className="absolute left-3.5 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" />
              <input
                type="text"
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                placeholder="Search brand or model (or type custom)..."
                className="w-full rounded-2xl border border-slate-200 bg-slate-50 py-2.5 pl-10 pr-4 text-sm outline-none focus:border-blue-500 dark:border-slate-700 dark:bg-slate-800"
              />
            </div>
            <div className="mt-4 flex-1 divide-y divide-slate-100 overflow-y-auto dark:divide-slate-800">
              {filteredCars.map((car) => (
                <button
                  key={car}
                  type="button"
                  onClick={() => {
                    onSelectCar(car);
                    setShowCarModal(false);
                    setSearchQuery('');
                  }}
                  className={`flex w-full items-center justify-between px-3 py-3.5 text-left text-sm font-medium transition hover:bg-blue-50 dark:hover:bg-slate-800 ${
                    selectedCar === car ? 'font-bold text-blue-600 dark:text-blue-400' : ''
                  }`}
                >
                  <span>{car}</span>
                  {selectedCar === car && <CheckCircle2 className="h-4 w-4" />}
                </button>
              ))}
              {searchQuery.trim() &&
                !filteredCars.some(
                  (c) => c.toLowerCase() === searchQuery.trim().toLowerCase()
                ) && (
                  <button
                    type="button"
                    onClick={() => {
                      onSelectCar(searchQuery.trim());
                      setShowCarModal(false);
                      setSearchQuery('');
                    }}
                    className="w-full px-3 py-3.5 text-left text-sm font-bold text-blue-600 hover:bg-blue-50 dark:text-blue-400 dark:hover:bg-slate-800"
                  >
                    Use custom vehicle: "{searchQuery.trim()}"
                  </button>
                )}
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
