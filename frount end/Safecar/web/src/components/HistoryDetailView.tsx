import { AlertTriangle, ArrowLeft, Printer, Share2 } from 'lucide-react';
import {
  EXTERIOR_TOTAL,
  INTERIOR_TOTAL,
  PAPERWORK_TOTAL,
} from '../data/checklists';
import type { InspectionHistory } from '../types';

export function HistoryDetailView({
  item,
  onBack,
}: {
  item: InspectionHistory;
  onBack: () => void;
}) {
  const handleShare = async () => {
    const text = `SafeCar History Report\nVehicle: ${item.carName}${item.carNumber ? ` (${item.carNumber})` : ''}\nDate: ${item.date}\nScore: ${item.overallScore}%\nInterior: ${item.interiorCount}/${INTERIOR_TOTAL}\nExterior: ${item.exteriorCount}/${EXTERIOR_TOTAL}\nPaperwork: ${item.paperworkCount}/${PAPERWORK_TOTAL}`;
    if (navigator.share) {
      try {
        await navigator.share({ title: `SafeCar - ${item.carName}`, text });
        return;
      } catch {
        // Fallback
      }
    }
    await navigator.clipboard.writeText(text).catch(() => {});
  };

  return (
    <div className="animate-fade-up space-y-6">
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
              {item.carName} {item.carNumber ? `• ${item.carNumber}` : ''}
            </p>
            <h1 className="text-2xl font-black">AI History Report</h1>
            <p className="text-xs text-slate-500">{item.date}</p>
          </div>
        </div>

        <div className="no-print flex gap-2">
          <button
            type="button"
            onClick={() => window.print()}
            className="inline-flex items-center gap-1.5 rounded-xl border border-red-200 bg-red-50 px-3.5 py-2 text-xs font-bold text-red-700 dark:border-red-900/50 dark:bg-red-950/40 dark:text-red-300"
          >
            <Printer className="h-4 w-4" />
            PDF / Print
          </button>
          <button
            type="button"
            onClick={handleShare}
            className="inline-flex items-center gap-1.5 rounded-xl border border-blue-200 bg-blue-50 px-3.5 py-2 text-xs font-bold text-blue-700 dark:border-blue-900/50 dark:bg-blue-950/40 dark:text-blue-300"
          >
            <Share2 className="h-4 w-4" />
            Share
          </button>
        </div>
      </div>

      <div className="flex flex-col items-center rounded-3xl bg-emerald-100 p-8 text-center text-emerald-900 dark:bg-emerald-950/50 dark:text-emerald-200">
        <p className="text-xs font-bold uppercase tracking-wider opacity-80">
          Overall Inspection Score
        </p>
        <p className="mt-2 text-5xl font-black">{item.overallScore}%</p>
        {item.status && <p className="mt-1 text-sm font-bold">{item.status}</p>}
      </div>

      {(item.aiDamagePercent > 0 || item.aiDamages.length > 0) && (
        <div className="rounded-3xl border border-slate-200/80 bg-white p-6 dark:border-slate-800 dark:bg-slate-900">
          <h2 className="font-bold text-blue-600 dark:text-blue-400">
            AI Damage Detection ({item.aiDamagePercent}%)
          </h2>
          <div className="mt-3 flex flex-wrap gap-2">
            {item.aiDamages.map((d, i) => (
              <span
                key={i}
                className="inline-flex items-center gap-1 rounded-xl bg-red-50 px-3 py-1 text-xs font-bold capitalize text-red-700 dark:bg-red-950/40 dark:text-red-300"
              >
                <AlertTriangle className="h-3.5 w-3.5" />
                {d.replace(/-/g, ' ')}
              </span>
            ))}
          </div>
        </div>
      )}

      {item.resultImageUrls.length > 0 && (
        <div className="grid grid-cols-1 gap-4 md:grid-cols-2">
          {item.resultImageUrls.map((resUrl, i) => (
            <div
              key={i}
              className="grid grid-cols-2 gap-2 rounded-2xl border border-slate-200 bg-white p-3 dark:border-slate-800 dark:bg-slate-900"
            >
              <img
                src={item.inputImageUrls[i] || resUrl}
                alt={`Original ${i + 1}`}
                className="h-40 w-full rounded-xl object-cover"
              />
              <img
                src={resUrl}
                alt={`AI Marked ${i + 1}`}
                className="h-40 w-full rounded-xl object-cover"
              />
            </div>
          ))}
        </div>
      )}

      <div className="grid grid-cols-1 gap-4 md:grid-cols-3">
        <div className="rounded-3xl border border-slate-200/80 bg-white p-5 dark:border-slate-800 dark:bg-slate-900">
          <p className="font-bold">Interior Analysis</p>
          <p className="mt-1 text-lg font-black text-blue-600">
            {item.interiorCount} / {INTERIOR_TOTAL}
          </p>
        </div>
        <div className="rounded-3xl border border-slate-200/80 bg-white p-5 dark:border-slate-800 dark:bg-slate-900">
          <p className="font-bold">Exterior Analysis</p>
          <p className="mt-1 text-lg font-black text-blue-600">
            {item.exteriorCount} / {EXTERIOR_TOTAL}
          </p>
        </div>
        <div className="rounded-3xl border border-slate-200/80 bg-white p-5 dark:border-slate-800 dark:bg-slate-900">
          <p className="font-bold">Paperwork Verification</p>
          <p className="mt-1 text-lg font-black text-blue-600">
            {item.paperworkCount} / {PAPERWORK_TOTAL}
          </p>
        </div>
      </div>

      {item.description && (
        <div className="rounded-2xl bg-slate-100 p-4 text-sm text-slate-600 dark:bg-slate-800 dark:text-slate-300">
          {item.description}
        </div>
      )}
    </div>
  );
}
