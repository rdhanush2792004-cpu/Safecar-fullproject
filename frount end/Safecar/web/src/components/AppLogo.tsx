import { Car, ShieldCheck } from 'lucide-react';

export function AppLogo({ size = 'md' }: { size?: 'sm' | 'md' | 'lg' }) {
  const dims =
    size === 'sm'
      ? 'h-10 w-10'
      : size === 'lg'
        ? 'h-24 w-24'
        : 'h-16 w-16';
  const iconDims =
    size === 'sm' ? 'h-5 w-5' : size === 'lg' ? 'h-12 w-12' : 'h-8 w-8';
  const badgeDims =
    size === 'sm'
      ? 'h-4 w-4 -bottom-0.5 -right-0.5'
      : size === 'lg'
        ? 'h-8 w-8 -bottom-1 -right-1'
        : 'h-6 w-6 -bottom-0.5 -right-0.5';

  return (
    <div className={`relative inline-flex items-center justify-center rounded-full bg-blue-600/10 p-1.5 ${dims}`}>
      <div className="flex h-full w-full items-center justify-center rounded-full bg-gradient-to-br from-blue-600 to-emerald-600 text-white shadow-lg shadow-blue-600/25">
        <Car className={iconDims} />
      </div>
      <div
        className={`absolute flex items-center justify-center rounded-full bg-amber-500 text-white ring-2 ring-white dark:ring-slate-900 ${badgeDims}`}
      >
        <ShieldCheck className="h-3/5 w-3/5" />
      </div>
    </div>
  );
}
