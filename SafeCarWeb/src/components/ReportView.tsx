import { useState } from 'react';
import {
  AlertTriangle,
  ArrowLeft,
  Check,
  CheckCircle2,
  Loader2,
  Printer,
  Save,
  Share2,
} from 'lucide-react';
import {
  ALL_CHECKLIST_TOTAL,
  EXTERIOR_TOTAL,
  INTERIOR_TOTAL,
  PAPERWORK_TOTAL,
} from '../data/checklists';
import { ScoreRing } from './ScoreRing';
import type {
  DamageResponse,
  ImageScanResult,
  InspectionHistory,
  LanguageCode,
} from '../types';
import { useT } from '../i18n/translations';

interface ReportViewProps {
  lang: LanguageCode;
  carName: string;
  carNumber: string;
  intCount: number;
  extCount: number;
  papCount: number;
  scanResults: ImageScanResult[];
  overallDamage: DamageResponse | null;
  historyList: InspectionHistory[];
  onSaveToHistory: () => Promise<void>;
  onOpenHistoryItem: (item: InspectionHistory) => void;
  onBack: () => void;
}

export function ReportView({
  lang,
  carName,
  carNumber,
  intCount,
  extCount,
  papCount,
  scanResults,
  overallDamage,
  historyList,
  onSaveToHistory,
  onOpenHistoryItem,
  onBack,
}: ReportViewProps) {
  const t = useT(lang);
  const [saving, setSaving] = useState(false);
  const [saved, setSaved] = useState(false);
  const [shareNote, setShareNote] = useState<string | null>(null);

  const totalChecked = intCount + extCount + papCount;
  const vehicleScore = Math.min(
    100,
    Math.round((totalChecked * 100) / ALL_CHECKLIST_TOTAL)
  );

  const statusMeta =
    vehicleScore >= 90
      ? { label: t('excellent_condition'), bg: 'bg-emerald-100 text-emerald-900 dark:bg-emerald-950/60 dark:text-emerald-300' }
      : vehicleScore >= 70
        ? { label: t('good_condition'), bg: 'bg-emerald-50 text-emerald-800 dark:bg-emerald-950/40 dark:text-emerald-300' }
        : vehicleScore >= 40
          ? { label: t('needs_attention'), bg: 'bg-amber-100 text-amber-900 dark:bg-amber-950/50 dark:text-amber-300' }
          : { label: t('critical_condition'), bg: 'bg-red-100 text-red-900 dark:bg-red-950/50 dark:text-red-300' };

  const handleSave = async () => {
    if (saved || saving) return;
    setSaving(true);
    try {
      await onSaveToHistory();
      setSaved(true);
    } finally {
      setSaving(false);
    }
  };

  const handleShare = async () => {
    const aiText = overallDamage
      ? `AI Damage: ${overallDamage.damage_percent}% | Issues: ${overallDamage.damages.length ? overallDamage.damages.join(', ') : 'None'}`
      : 'AI Scan not completed';
    const text = `SafeCar AI Diagnostic Report\nVehicle: ${carName}${carNumber ? ` (${carNumber})` : ''}\nOverall Health Score: ${vehicleScore}% (${statusMeta.label})\n${aiText}\nInterior: ${intCount}/${INTERIOR_TOTAL}\nExterior: ${extCount}/${EXTERIOR_TOTAL}\nPaperwork: ${papCount}/${PAPERWORK_TOTAL}`;

    if (navigator.share) {
      try {
        await navigator.share({
          title: `SafeCar Report - ${carName}`,
          text,
        });
        return;
      } catch {
        // Fall through to clipboard
      }
    }
    try {
      await navigator.clipboard.writeText(text);
      setShareNote('Report summary copied to clipboard!');
      setTimeout(() => setShareNote(null), 2500);
    } catch {
      setShareNote('Unable to copy automatically.');
    }
  };

  return (
    <div className="animate-fade-up space-y-8">
      {/* Header */}
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div className="flex items-center gap-4">
          <button
            type="button"
            onClick={onBack}
            className="no-print flex h-10 w-10 items-center justify-center rounded-full bg-slate-200/80 text-slate-700 hover:bg-slate-300 dark:bg-slate-800 dark:text-slate-200"
          >
            <ArrowLeft className="h-5 w-5" />
          </button>
          <div>
            <p className="text-xs font-bold uppercase tracking-wider text-blue-600 dark:text-blue-400">
              {carName} {carNumber ? `• ${carNumber}` : ''}
            </p>
            <h1 className="text-2xl font-black">{t('ai_diagnostic_report')}</h1>
          </div>
        </div>

        <div className="no-print flex items-center gap-2">
          <button
            type="button"
            onClick={() => window.print()}
            className="inline-flex items-center gap-1.5 rounded-xl border border-red-200 bg-red-50 px-3.5 py-2 text-xs font-bold text-red-700 hover:bg-red-100 dark:border-red-900/50 dark:bg-red-950/40 dark:text-red-300"
          >
            <Printer className="h-4 w-4" />
            PDF / Print
          </button>
          <button
            type="button"
            onClick={handleShare}
            className="inline-flex items-center gap-1.5 rounded-xl border border-blue-200 bg-blue-50 px-3.5 py-2 text-xs font-bold text-blue-700 hover:bg-blue-100 dark:border-blue-900/50 dark:bg-blue-950/40 dark:text-blue-300"
          >
            <Share2 className="h-4 w-4" />
            Share
          </button>
        </div>
      </div>

      {shareNote && (
        <div className="no-print rounded-2xl bg-blue-50 px-4 py-2.5 text-xs font-semibold text-blue-700 dark:bg-blue-950/50 dark:text-blue-300">
          {shareNote}
        </div>
      )}

      {/* Overall Health Score */}
      <div className={`flex flex-col items-center justify-center rounded-3xl p-8 text-center shadow-sm ${statusMeta.bg}`}>
        <p className="text-sm font-bold uppercase tracking-wider opacity-80">
          {t('overall_vehicle_health')}
        </p>
        <div className="mt-4">
          <ScoreRing
            value={vehicleScore}
            size={148}
            strokeWidth={12}
            colorClass={
              vehicleScore >= 70
                ? 'text-emerald-600 dark:text-emerald-400'
                : vehicleScore >= 40
                  ? 'text-amber-600 dark:text-amber-400'
                  : 'text-red-600 dark:text-red-400'
            }
            sublabel="Health"
          />
        </div>
        <p className="mt-3 text-base font-extrabold">{statusMeta.label}</p>
      </div>

      {/* AI Scan Results */}
      {overallDamage && (
        <div className="rounded-3xl border border-slate-200/80 bg-white p-6 shadow-sm dark:border-slate-800 dark:bg-slate-900">
          <h2 className="text-lg font-bold text-blue-600 dark:text-blue-400">
            {t('ai_detection_summary')}
          </h2>
          <div className="mt-3 flex flex-wrap items-center gap-4">
            <span className="rounded-2xl bg-slate-100 px-4 py-2 text-lg font-black dark:bg-slate-800">
              Damage: {overallDamage.damage_percent}%
            </span>
            <div className="flex flex-wrap gap-2">
              {overallDamage.damages.length > 0 ? (
                overallDamage.damages.map((d, i) => (
                  <span
                    key={i}
                    className="inline-flex items-center gap-1 rounded-xl bg-red-50 px-3 py-1 text-xs font-bold capitalize text-red-700 dark:bg-red-950/40 dark:text-red-300"
                  >
                    <AlertTriangle className="h-3.5 w-3.5" />
                    {d.replace(/-/g, ' ')}
                  </span>
                ))
              ) : (
                <span className="inline-flex items-center gap-1 text-sm font-semibold text-emerald-600">
                  <CheckCircle2 className="h-4 w-4" />
                  No exterior damages detected
                </span>
              )}
            </div>
          </div>

          {scanResults.length > 0 && (
            <div className="mt-5 grid grid-cols-1 gap-4 md:grid-cols-2">
              {scanResults.map((res, idx) => (
                <div
                  key={res.id}
                  className="grid grid-cols-2 gap-2 rounded-2xl border border-slate-200 p-3 dark:border-slate-800"
                >
                  <div className="relative h-36 overflow-hidden rounded-xl bg-slate-100">
                    <img
                      src={res.inputImageUrl}
                      alt={`Original ${idx + 1}`}
                      className="h-full w-full object-cover"
                    />
                    <span className="absolute left-2 top-2 rounded bg-black/70 px-1.5 py-0.5 text-[10px] font-bold text-white">
                      {t('original_label')}
                    </span>
                  </div>
                  <div className="relative h-36 overflow-hidden rounded-xl bg-slate-100">
                    <img
                      src={res.resultImageUrl}
                      alt={`AI Marked ${idx + 1}`}
                      className="h-full w-full object-cover"
                    />
                    <span className="absolute left-2 top-2 rounded bg-blue-600 px-1.5 py-0.5 text-[10px] font-bold text-white">
                      {t('ai_marked_label')}
                    </span>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      )}

      {/* Checklist Breakdowns */}
      <div className="grid grid-cols-1 gap-4 md:grid-cols-3">
        <div className="rounded-3xl border border-slate-200/80 bg-white p-5 dark:border-slate-800 dark:bg-slate-900">
          <h3 className="font-bold">Interior Analysis</h3>
          <p
            className={`mt-1 text-lg font-black ${
              intCount === INTERIOR_TOTAL ? 'text-emerald-600' : 'text-amber-600'
            }`}
          >
            {intCount} / {INTERIOR_TOTAL} Items
          </p>
          <p className="mt-2 text-xs text-slate-500 dark:text-slate-400">
            {intCount === INTERIOR_TOTAL
              ? 'All interior points verified.'
              : `${INTERIOR_TOTAL - intCount} items remaining.`}
          </p>
        </div>

        <div className="rounded-3xl border border-slate-200/80 bg-white p-5 dark:border-slate-800 dark:bg-slate-900">
          <h3 className="font-bold">Exterior Analysis</h3>
          <p
            className={`mt-1 text-lg font-black ${
              extCount === EXTERIOR_TOTAL ? 'text-emerald-600' : 'text-amber-600'
            }`}
          >
            {extCount} / {EXTERIOR_TOTAL} Items
          </p>
          <p className="mt-2 text-xs text-slate-500 dark:text-slate-400">
            {extCount === EXTERIOR_TOTAL
              ? 'Body & paint quality verified.'
              : `${EXTERIOR_TOTAL - extCount} items remaining.`}
          </p>
        </div>

        <div className="rounded-3xl border border-slate-200/80 bg-white p-5 dark:border-slate-800 dark:bg-slate-900">
          <h3 className="font-bold">Paperwork Verification</h3>
          <p
            className={`mt-1 text-lg font-black ${
              papCount === PAPERWORK_TOTAL ? 'text-emerald-600' : 'text-amber-600'
            }`}
          >
            {papCount} / {PAPERWORK_TOTAL} Verified
          </p>
          <p className="mt-2 text-xs text-slate-500 dark:text-slate-400">
            {papCount === PAPERWORK_TOTAL
              ? 'All essential documents verified.'
              : `${PAPERWORK_TOTAL - papCount} documents pending.`}
          </p>
        </div>
      </div>

      {/* Save to History */}
      <button
        type="button"
        disabled={saved || saving}
        onClick={handleSave}
        className={`no-print flex w-full items-center justify-center gap-2 rounded-2xl py-4 text-base font-bold text-white shadow-lg transition ${
          saved
            ? 'bg-emerald-600'
            : 'bg-blue-600 hover:bg-blue-700 disabled:opacity-60'
        }`}
      >
        {saving ? (
          <Loader2 className="h-5 w-5 animate-spin" />
        ) : saved ? (
          <Check className="h-5 w-5" />
        ) : (
          <Save className="h-5 w-5" />
        )}
        {saved ? t('saved_to_history') : t('save_to_history')}
      </button>

      {/* Past Reports */}
      <div className="no-print space-y-4">
        <h2 className="text-lg font-bold text-blue-600 dark:text-blue-400">
          {t('my_reports_history')}
        </h2>
        {historyList.length === 0 ? (
          <p className="rounded-2xl bg-slate-100 p-4 text-sm text-slate-500 dark:bg-slate-800 dark:text-slate-400">
            No previous reports found.
          </p>
        ) : (
          <div className="space-y-3">
            {historyList.map((item) => (
              <button
                key={item.id}
                type="button"
                onClick={() => onOpenHistoryItem(item)}
                className="flex w-full items-center justify-between rounded-2xl border border-slate-200/80 bg-white p-4 text-left shadow-sm transition hover:border-blue-300 dark:border-slate-800 dark:bg-slate-900"
              >
                <div>
                  <p className="font-bold">
                    {item.carName} {item.carNumber ? `(${item.carNumber})` : ''}
                  </p>
                  <p className="text-xs text-slate-500 dark:text-slate-400">
                    Date: {item.date}
                  </p>
                </div>
                <span className="rounded-xl bg-blue-50 px-3 py-1 text-sm font-black text-blue-700 dark:bg-blue-950/50 dark:text-blue-300">
                  {item.overallScore}%
                </span>
              </button>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
