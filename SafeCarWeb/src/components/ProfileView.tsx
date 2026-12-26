import { useState } from 'react';
import {
  Globe,
  Headphones,
  LogOut,
  MessageSquare,
  Moon,
  Phone,
  Star,
  Sun,
  Trash2,
  X,
} from 'lucide-react';
import type { LanguageCode } from '../types';
import { useT } from '../i18n/translations';

interface ProfileViewProps {
  lang: LanguageCode;
  onChangeLang: (lang: LanguageCode) => void;
  darkMode: boolean;
  onToggleDarkMode: () => void;
  userEmail: string;
  onLogout: () => void;
  onDeleteAccount: () => void;
}

export function ProfileView({
  lang,
  onChangeLang,
  darkMode,
  onToggleDarkMode,
  userEmail,
  onLogout,
  onDeleteAccount,
}: ProfileViewProps) {
  const t = useT(lang);
  const [modal, setModal] = useState<
    null | 'feedback' | 'support' | 'language' | 'logout' | 'delete'
  >(null);
  const [rating, setRating] = useState(0);
  const [comment, setComment] = useState('');
  const [feedbackSent, setFeedbackSent] = useState(false);

  const displayName = userEmail.split('@')[0] || 'User';

  return (
    <div className="animate-fade-up space-y-6">
      <h1 className="text-2xl font-black">{t('profile')}</h1>

      {/* User Card */}
      <div className="flex flex-col items-center rounded-3xl bg-gradient-to-br from-blue-600 to-blue-700 p-8 text-center text-white shadow-lg shadow-blue-600/25">
        <div className="flex h-20 w-20 items-center justify-center rounded-full bg-white/20 text-3xl font-black">
          {displayName.charAt(0).toUpperCase()}
        </div>
        <h2 className="mt-4 text-xl font-bold capitalize">{displayName}</h2>
        <p className="text-sm text-blue-100">{userEmail}</p>
      </div>

      {/* General Settings */}
      <div className="space-y-3">
        <p className="text-xs font-bold uppercase tracking-wider text-blue-600 dark:text-blue-400">
          General Settings
        </p>

        <button
          type="button"
          onClick={onToggleDarkMode}
          className="flex w-full items-center gap-4 rounded-2xl border border-slate-200/80 bg-white p-4 text-left transition hover:bg-slate-50 dark:border-slate-800 dark:bg-slate-900 dark:hover:bg-slate-800"
        >
          <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-blue-50 text-blue-600 dark:bg-blue-950/60 dark:text-blue-400">
            {darkMode ? <Sun className="h-5 w-5" /> : <Moon className="h-5 w-5" />}
          </div>
          <div>
            <p className="font-bold">Appearance</p>
            <p className="text-xs text-slate-500 dark:text-slate-400">
              {darkMode ? 'Dark mode enabled' : 'Light mode enabled'}
            </p>
          </div>
        </button>

        <button
          type="button"
          onClick={() => setModal('feedback')}
          className="flex w-full items-center gap-4 rounded-2xl border border-slate-200/80 bg-white p-4 text-left transition hover:bg-slate-50 dark:border-slate-800 dark:bg-slate-900 dark:hover:bg-slate-800"
        >
          <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-blue-50 text-blue-600 dark:bg-blue-950/60 dark:text-blue-400">
            <MessageSquare className="h-5 w-5" />
          </div>
          <div>
            <p className="font-bold">{t('feedback')}</p>
            <p className="text-xs text-slate-500 dark:text-slate-400">
              Your feedback helps us improve!
            </p>
          </div>
        </button>

        <button
          type="button"
          onClick={() => setModal('support')}
          className="flex w-full items-center gap-4 rounded-2xl border border-slate-200/80 bg-white p-4 text-left transition hover:bg-slate-50 dark:border-slate-800 dark:bg-slate-900 dark:hover:bg-slate-800"
        >
          <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-blue-50 text-blue-600 dark:bg-blue-950/60 dark:text-blue-400">
            <Headphones className="h-5 w-5" />
          </div>
          <div>
            <p className="font-bold">{t('support')}</p>
            <p className="text-xs text-slate-500 dark:text-slate-400">
              Get help & contact us
            </p>
          </div>
        </button>

        <button
          type="button"
          onClick={() => setModal('language')}
          className="flex w-full items-center gap-4 rounded-2xl border border-slate-200/80 bg-white p-4 text-left transition hover:bg-slate-50 dark:border-slate-800 dark:bg-slate-900 dark:hover:bg-slate-800"
        >
          <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-blue-50 text-blue-600 dark:bg-blue-950/60 dark:text-blue-400">
            <Globe className="h-5 w-5" />
          </div>
          <div>
            <p className="font-bold">{t('language')}</p>
            <p className="text-xs text-slate-500 dark:text-slate-400">
              Current: {lang.toUpperCase()}
            </p>
          </div>
        </button>
      </div>

      {/* Account */}
      <div className="space-y-3">
        <p className="text-xs font-bold uppercase tracking-wider text-red-600 dark:text-red-400">
          Account
        </p>

        <button
          type="button"
          onClick={() => setModal('logout')}
          className="flex w-full items-center gap-4 rounded-2xl border border-slate-200/80 bg-white p-4 text-left text-red-600 transition hover:bg-red-50 dark:border-slate-800 dark:bg-slate-900 dark:text-red-400 dark:hover:bg-red-950/30"
        >
          <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-red-50 dark:bg-red-950/50">
            <LogOut className="h-5 w-5" />
          </div>
          <div>
            <p className="font-bold">{t('logout')}</p>
            <p className="text-xs opacity-75">Sign out from your account</p>
          </div>
        </button>

        <button
          type="button"
          onClick={() => setModal('delete')}
          className="flex w-full items-center gap-4 rounded-2xl border border-slate-200/80 bg-white p-4 text-left text-red-600 transition hover:bg-red-50 dark:border-slate-800 dark:bg-slate-900 dark:text-red-400 dark:hover:bg-red-950/30"
        >
          <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-red-50 dark:bg-red-950/50">
            <Trash2 className="h-5 w-5" />
          </div>
          <div>
            <p className="font-bold">{t('delete_account')}</p>
            <p className="text-xs opacity-75">Permanently remove your local data</p>
          </div>
        </button>
      </div>

      {/* Modals */}
      {modal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 p-4 backdrop-blur-sm">
          <div className="w-full max-w-sm rounded-3xl bg-white p-6 shadow-2xl dark:bg-slate-900">
            <div className="flex items-center justify-between">
              <h3 className="text-lg font-bold capitalize">{modal}</h3>
              <button
                type="button"
                onClick={() => setModal(null)}
                className="rounded-full p-1 hover:bg-slate-100 dark:hover:bg-slate-800"
              >
                <X className="h-5 w-5" />
              </button>
            </div>

            {modal === 'feedback' && (
              <div className="mt-4 space-y-4 text-center">
                {feedbackSent ? (
                  <p className="rounded-2xl bg-emerald-50 p-4 text-sm font-semibold text-emerald-700 dark:bg-emerald-950/40 dark:text-emerald-300">
                    Thank you for your feedback!
                  </p>
                ) : (
                  <>
                    <div className="flex justify-center gap-2">
                      {[1, 2, 3, 4, 5].map((n) => (
                        <button
                          key={n}
                          type="button"
                          onClick={() => setRating(n)}
                          className="p-1"
                        >
                          <Star
                            className={`h-7 w-7 ${
                              n <= rating
                                ? 'fill-amber-400 text-amber-400'
                                : 'text-slate-300'
                            }`}
                          />
                        </button>
                      ))}
                    </div>
                    <textarea
                      rows={3}
                      value={comment}
                      onChange={(e) => setComment(e.target.value)}
                      placeholder="Your thoughts..."
                      className="w-full rounded-2xl border border-slate-200 bg-slate-50 p-3 text-sm outline-none dark:border-slate-700 dark:bg-slate-800"
                    />
                    <button
                      type="button"
                      disabled={rating === 0}
                      onClick={() => {
                        setFeedbackSent(true);
                        setTimeout(() => {
                          setModal(null);
                          setFeedbackSent(false);
                          setRating(0);
                          setComment('');
                        }, 1200);
                      }}
                      className="w-full rounded-2xl bg-blue-600 py-3 text-sm font-bold text-white disabled:opacity-50"
                    >
                      Submit
                    </button>
                  </>
                )}
              </div>
            )}

            {modal === 'support' && (
              <div className="mt-4 space-y-4">
                <p className="text-sm text-slate-600 dark:text-slate-300">
                  Need help? Reach out to our team directly for any assistance.
                </p>
                <div className="flex items-center gap-3 rounded-2xl bg-slate-100 p-4 dark:bg-slate-800">
                  <Phone className="h-5 w-5 text-blue-600" />
                  <span className="font-bold">+91 7603867104</span>
                </div>
                <a
                  href="tel:7603867104"
                  className="block w-full rounded-2xl bg-blue-600 py-3 text-center text-sm font-bold text-white"
                >
                  Call Now
                </a>
              </div>
            )}

            {modal === 'language' && (
              <div className="mt-4 space-y-2">
                {(
                  [
                    ['English', 'en'],
                    ['Tamil (தமிழ்)', 'ta'],
                    ['Hindi (हिन्दी)', 'hi'],
                    ['Telugu (తెలుగు)', 'te'],
                  ] as const
                ).map(([label, code]) => (
                  <button
                    key={code}
                    type="button"
                    onClick={() => {
                      onChangeLang(code);
                      setModal(null);
                    }}
                    className={`w-full rounded-2xl px-4 py-3 text-left text-sm font-semibold transition ${
                      lang === code
                        ? 'bg-blue-600 text-white'
                        : 'hover:bg-slate-100 dark:hover:bg-slate-800'
                    }`}
                  >
                    {label}
                  </button>
                ))}
              </div>
            )}

            {modal === 'logout' && (
              <div className="mt-4 space-y-4">
                <p className="text-sm text-slate-600 dark:text-slate-300">
                  Are you sure you want to logout from your account?
                </p>
                <div className="flex gap-3">
                  <button
                    type="button"
                    onClick={() => setModal(null)}
                    className="flex-1 rounded-2xl border border-slate-200 py-2.5 text-sm font-semibold dark:border-slate-700"
                  >
                    Cancel
                  </button>
                  <button
                    type="button"
                    onClick={() => {
                      setModal(null);
                      onLogout();
                    }}
                    className="flex-1 rounded-2xl bg-blue-600 py-2.5 text-sm font-bold text-white"
                  >
                    Logout
                  </button>
                </div>
              </div>
            )}

            {modal === 'delete' && (
              <div className="mt-4 space-y-4">
                <p className="text-sm text-slate-600 dark:text-slate-300">
                  Are you sure you want to delete your local session and saved inspection history?
                </p>
                <div className="flex gap-3">
                  <button
                    type="button"
                    onClick={() => setModal(null)}
                    className="flex-1 rounded-2xl border border-slate-200 py-2.5 text-sm font-semibold dark:border-slate-700"
                  >
                    Cancel
                  </button>
                  <button
                    type="button"
                    onClick={() => {
                      setModal(null);
                      onDeleteAccount();
                    }}
                    className="flex-1 rounded-2xl bg-red-600 py-2.5 text-sm font-bold text-white"
                  >
                    Delete
                  </button>
                </div>
              </div>
            )}
          </div>
        </div>
      )}
    </div>
  );
}
