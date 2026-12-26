import { useState } from 'react';
import { ArrowLeft, Check, CheckCircle2, Save, Sparkles } from 'lucide-react';
import type { ChecklistCategory } from '../data/checklists';
import type { LanguageCode } from '../types';
import { useT } from '../i18n/translations';

interface ChecklistViewProps {
  lang: LanguageCode;
  title: string;
  carName: string;
  categories: ChecklistCategory[];
  totalCount: number;
  checkedIds: Set<string>;
  onToggleItem: (id: string) => void;
  onSelectAll: (ids: string[]) => void;
  onClearAll: (ids: string[]) => void;
  onSaveProgress: () => void;
  onBack: () => void;
}

export function ChecklistView({
  lang,
  title,
  carName,
  categories,
  totalCount,
  checkedIds,
  onToggleItem,
  onSelectAll,
  onClearAll,
  onSaveProgress,
  onBack,
}: ChecklistViewProps) {
  const t = useT(lang);
  const [saved, setSaved] = useState(false);

  const allIds = categories.flatMap((c) => c.items.map((i) => i.id));
  const checkedCount = allIds.filter((id) => checkedIds.has(id)).length;
  const pct = totalCount > 0 ? Math.round((checkedCount * 100) / totalCount) : 0;
  const isFinished = checkedCount === totalCount;

  return (
    <div className="animate-fade-up space-y-6">
      {/* Header */}
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div className="flex items-center gap-4">
          <button
            type="button"
            onClick={onBack}
            className="flex h-10 w-10 items-center justify-center rounded-full bg-slate-200/80 text-slate-700 hover:bg-slate-300 dark:bg-slate-800 dark:text-slate-200"
          >
            <ArrowLeft className="h-5 w-5" />
          </button>
          <div>
            <p className="text-xs font-bold uppercase tracking-wider text-blue-600 dark:text-blue-400">
              {carName}
            </p>
            <h1 className="text-2xl font-black">{title}</h1>
          </div>
        </div>

        <div className="flex gap-2">
          <button
            type="button"
            onClick={() => {
              setSaved(false);
              onSelectAll(allIds);
            }}
            className="rounded-xl border border-slate-200 bg-white px-3 py-1.5 text-xs font-semibold text-slate-700 hover:bg-slate-100 dark:border-slate-700 dark:bg-slate-800 dark:text-slate-200"
          >
            Check All
          </button>
          <button
            type="button"
            onClick={() => {
              setSaved(false);
              onClearAll(allIds);
            }}
            className="rounded-xl border border-slate-200 bg-white px-3 py-1.5 text-xs font-semibold text-slate-700 hover:bg-slate-100 dark:border-slate-700 dark:bg-slate-800 dark:text-slate-200"
          >
            Clear
          </button>
        </div>
      </div>

      {/* Progress Card */}
      <div className="rounded-3xl border border-slate-200/80 bg-white p-5 shadow-sm dark:border-slate-800 dark:bg-slate-900">
        <div className="flex items-center justify-between">
          <span className="text-sm font-bold">Inspection Progress</span>
          {isFinished && (
            <span className="inline-flex items-center gap-1 rounded-full bg-emerald-500/15 px-3 py-0.5 text-xs font-bold text-emerald-600 dark:text-emerald-400">
              <Sparkles className="h-3.5 w-3.5" />
              100% Complete!
            </span>
          )}
        </div>
        <div className="mt-3 h-3 w-full overflow-hidden rounded-full bg-slate-200 dark:bg-slate-800">
          <div
            className={`h-full rounded-full transition-all duration-300 ${
              isFinished ? 'bg-emerald-500' : 'bg-blue-600'
            }`}
            style={{ width: `${pct}%` }}
          />
        </div>
        <p className="mt-2 text-xs font-semibold text-slate-500 dark:text-slate-400">
          {pct}% Completed ({checkedCount} / {totalCount})
        </p>
      </div>

      {/* Categories */}
      <div className="grid grid-cols-1 gap-4 md:grid-cols-2">
        {categories.map((cat) => (
          <div
            key={cat.id}
            className="rounded-3xl border border-slate-200/80 bg-white p-5 shadow-sm dark:border-slate-800 dark:bg-slate-900"
          >
            <h2 className="text-base font-bold text-blue-600 dark:text-blue-400">
              {cat.defaultTitle}
            </h2>
            <div className="mt-3 space-y-2">
              {cat.items.map((item) => {
                const checked = checkedIds.has(item.id);
                return (
                  <label
                    key={item.id}
                    className="flex cursor-pointer items-center gap-3 rounded-xl px-2 py-1.5 transition hover:bg-slate-50 dark:hover:bg-slate-800/60"
                  >
                    <input
                      type="checkbox"
                      checked={checked}
                      onChange={() => {
                        setSaved(false);
                        onToggleItem(item.id);
                      }}
                      className="h-4 w-4 rounded border-slate-300 text-blue-600 focus:ring-blue-500"
                    />
                    <span
                      className={`text-sm ${
                        checked
                          ? 'font-semibold text-slate-900 dark:text-white'
                          : 'text-slate-600 dark:text-slate-300'
                      }`}
                    >
                      {item.label}
                    </span>
                  </label>
                );
              })}
            </div>
          </div>
        ))}
      </div>

      {/* Save Progress Button */}
      <button
        type="button"
        onClick={() => {
          setSaved(true);
          onSaveProgress();
        }}
        className={`flex w-full items-center justify-center gap-2 rounded-2xl py-4 text-base font-bold text-white shadow-lg transition ${
          saved
            ? 'bg-emerald-600 hover:bg-emerald-700'
            : 'bg-blue-600 hover:bg-blue-700'
        }`}
      >
        {saved ? (
          <>
            <Check className="h-5 w-5" />
            {t('saved_label')}
          </>
        ) : isFinished ? (
          <>
            <CheckCircle2 className="h-5 w-5" />
            {t('save_progress')}
          </>
        ) : (
          <>
            <Save className="h-5 w-5" />
            {t('save_progress')}
          </>
        )}
      </button>
    </div>
  );
}
