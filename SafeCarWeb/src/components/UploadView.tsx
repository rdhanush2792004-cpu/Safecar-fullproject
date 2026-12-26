import { useRef, useState } from 'react';
import {
  AlertTriangle,
  ArrowLeft,
  Camera,
  CheckCircle2,
  FileBarChart,
  Loader2,
  QrCode,
  RefreshCw,
  Trash2,
  Upload,
  X,
} from 'lucide-react';
import { api, getUploadUrl } from '../api/client';
import { ScoreRing } from './ScoreRing';
import type { DamageResponse, ImageScanResult, LanguageCode } from '../types';
import { useT } from '../i18n/translations';

interface PendingPhoto {
  id: string;
  file: File;
  previewUrl: string;
}

interface UploadViewProps {
  lang: LanguageCode;
  carName: string;
  carNumber: string;
  onCarNumberChange: (val: string) => void;
  scanResults: ImageScanResult[];
  overallDamage: DamageResponse | null;
  onScanComplete: (
    overall: DamageResponse,
    results: ImageScanResult[],
    carNumber: string
  ) => void;
  onResetScan: () => void;
  onViewReport: () => void;
  onBack: () => void;
}

export function UploadView({
  lang,
  carName,
  carNumber,
  onCarNumberChange,
  scanResults,
  overallDamage,
  onScanComplete,
  onResetScan,
  onViewReport,
  onBack,
}: UploadViewProps) {
  const t = useT(lang);
  const fileInputRef = useRef<HTMLInputElement>(null);
  const videoRef = useRef<HTMLVideoElement>(null);
  const streamRef = useRef<MediaStream | null>(null);

  const [photos, setPhotos] = useState<PendingPhoto[]>([]);
  const [isScanning, setIsScanning] = useState(false);
  const [scanProgress, setScanProgress] = useState(0);
  const [scanError, setScanError] = useState<string | null>(null);
  const [cameraOpen, setCameraOpen] = useState(false);
  const [lightboxUrl, setLightboxUrl] = useState<string | null>(null);

  const handleFilesSelected = (files: FileList | null) => {
    if (!files) return;
    const added: PendingPhoto[] = Array.from(files)
      .filter((f) => f.type.startsWith('image/'))
      .map((file) => ({
        id: `${Date.now()}-${Math.random().toString(36).slice(2)}`,
        file,
        previewUrl: URL.createObjectURL(file),
      }));
    setPhotos((prev) => [...prev, ...added]);
    setScanError(null);
  };

  const removePhoto = (id: string) => {
    setPhotos((prev) => {
      const target = prev.find((p) => p.id === id);
      if (target) URL.revokeObjectURL(target.previewUrl);
      return prev.filter((p) => p.id !== id);
    });
  };

  const openCamera = async () => {
    setScanError(null);
    try {
      const stream = await navigator.mediaDevices.getUserMedia({
        video: { facingMode: 'environment' },
      });
      streamRef.current = stream;
      setCameraOpen(true);
      setTimeout(() => {
        if (videoRef.current) {
          videoRef.current.srcObject = stream;
        }
      }, 50);
    } catch (err) {
      setScanError(
        `Camera access unavailable (${err instanceof Error ? err.message : 'Permission denied'}). You can still upload photos from your device.`
      );
    }
  };

  const closeCamera = () => {
    streamRef.current?.getTracks().forEach((tr) => tr.stop());
    streamRef.current = null;
    setCameraOpen(false);
  };

  const capturePhoto = () => {
    const video = videoRef.current;
    if (!video) return;
    const canvas = document.createElement('canvas');
    canvas.width = video.videoWidth || 1280;
    canvas.height = video.videoHeight || 720;
    const ctx = canvas.getContext('2d');
    if (!ctx) return;
    ctx.drawImage(video, 0, 0, canvas.width, canvas.height);
    canvas.toBlob(
      (blob) => {
        if (!blob) return;
        const file = new File([blob], `capture_${Date.now()}.jpg`, {
          type: 'image/jpeg',
        });
        setPhotos((prev) => [
          ...prev,
          {
            id: `${Date.now()}-cam`,
            file,
            previewUrl: URL.createObjectURL(file),
          },
        ]);
        closeCamera();
      },
      'image/jpeg',
      0.92
    );
  };

  const runScan = async () => {
    if (photos.length === 0) return;
    setIsScanning(true);
    setScanError(null);
    setScanProgress(0);

    const results: ImageScanResult[] = [];
    const allDamages: string[] = [];
    let maxDamagePercent = 0;

    for (let i = 0; i < photos.length; i++) {
      setScanProgress(i + 1);
      try {
        const res = await api.detectDamage(photos[i].file, photos[i].file.name);
        if (res.error) {
          setScanError(res.error);
        } else {
          results.push({
            id: photos[i].id,
            fileName: photos[i].file.name,
            previewUrl: photos[i].previewUrl,
            damageResponse: res,
            resultImageUrl: getUploadUrl(res.result_image),
            inputImageUrl: res.input_image
              ? getUploadUrl(res.input_image)
              : photos[i].previewUrl,
          });
          allDamages.push(...(res.damages || []));
          if (res.damage_percent > maxDamagePercent) {
            maxDamagePercent = res.damage_percent;
          }
        }
      } catch (err) {
        setScanError(
          `Failed to scan photo ${i + 1}: ${err instanceof Error ? err.message : 'Network error'}`
        );
      }
    }

    setIsScanning(false);

    if (results.length > 0) {
      const combined: DamageResponse = {
        damage_percent: maxDamagePercent,
        damages: Array.from(new Set(allDamages)),
        result_image: results[0].damageResponse.result_image,
      };
      onScanComplete(combined, results, carNumber);
    }
  };

  const severityMeta = (pct: number) => {
    if (pct === 0)
      return {
        label: t('no_damage'),
        color: 'text-emerald-600 dark:text-emerald-400',
        ring: 'border-emerald-500 bg-emerald-500/10',
        badge: 'bg-emerald-500/15 text-emerald-700 dark:text-emerald-300',
      };
    if (pct < 30)
      return {
        label: t('minor_damage'),
        color: 'text-emerald-600 dark:text-emerald-400',
        ring: 'border-emerald-500 bg-emerald-500/10',
        badge: 'bg-emerald-500/15 text-emerald-700 dark:text-emerald-300',
      };
    if (pct < 60)
      return {
        label: t('moderate_damage'),
        color: 'text-amber-600 dark:text-amber-400',
        ring: 'border-amber-500 bg-amber-500/10',
        badge: 'bg-amber-500/15 text-amber-700 dark:text-amber-300',
      };
    return {
      label: t('severe_damage'),
      color: 'text-red-600 dark:text-red-400',
      ring: 'border-red-500 bg-red-500/10',
      badge: 'bg-red-500/15 text-red-700 dark:text-red-300',
    };
  };

  return (
    <div className="animate-fade-up space-y-6">
      {/* Header */}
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
          <h1 className="text-2xl font-black">{t('vehicle_inspection')}</h1>
        </div>
      </div>

      {/* Upload / Pre-Scan View */}
      {scanResults.length === 0 && (
        <div className="space-y-6 rounded-3xl border border-slate-200/80 bg-white p-6 shadow-sm dark:border-slate-800 dark:bg-slate-900">
          <div className="text-center">
            <p className="text-sm font-medium text-slate-600 dark:text-slate-300">
              {t('upload_header_msg')}
            </p>
            <p className="mt-1 text-xs font-bold text-blue-600 dark:text-blue-400">
              {photos.length} photo(s) added
            </p>
          </div>

          {/* Photo Grid */}
          {photos.length > 0 && (
            <div className="grid grid-cols-2 gap-4 sm:grid-cols-3 md:grid-cols-4">
              {photos.map((p, idx) => {
                const currentlyScanning = isScanning && scanProgress === idx + 1;
                return (
                  <div
                    key={p.id}
                    className={`group relative aspect-square overflow-hidden rounded-2xl border bg-slate-100 transition dark:bg-slate-800 ${
                      currentlyScanning
                        ? 'border-cyan-400 ring-2 ring-cyan-400/50'
                        : 'border-slate-200 dark:border-slate-700'
                    }`}
                  >
                    <img
                      src={p.previewUrl}
                      alt={`Vehicle ${idx + 1}`}
                      className="h-full w-full object-cover transition duration-300 group-hover:scale-105"
                    />
                    {currentlyScanning && (
                      <div className="pointer-events-none absolute inset-0 bg-blue-950/35">
                        <div className="animate-scan-beam absolute left-0 right-0 h-1 bg-gradient-to-r from-transparent via-cyan-400 to-transparent shadow-[0_0_12px_2px_rgba(34,211,238,0.85)]" />
                        <span className="absolute bottom-2 right-2 rounded-lg bg-cyan-500 px-2 py-0.5 text-[10px] font-bold text-slate-950">
                          SCANNING...
                        </span>
                      </div>
                    )}
                    {!isScanning && (
                      <button
                        type="button"
                        onClick={() => removePhoto(p.id)}
                        className="absolute right-2 top-2 flex h-7 w-7 items-center justify-center rounded-full bg-red-600 text-white shadow transition hover:scale-110 hover:bg-red-700"
                        aria-label="Remove photo"
                      >
                        <Trash2 className="h-3.5 w-3.5" />
                      </button>
                    )}
                    <span className="absolute bottom-2 left-2 rounded-lg bg-black/70 px-2 py-0.5 text-xs font-bold text-white">
                      #{idx + 1}
                    </span>
                  </div>
                );
              })}
            </div>
          )}

          {/* Drag & Drop + Camera Buttons */}
          <div
            onDragOver={(e) => e.preventDefault()}
            onDrop={(e) => {
              e.preventDefault();
              handleFilesSelected(e.dataTransfer.files);
            }}
            className="flex flex-col items-center justify-center rounded-2xl border-2 border-dashed border-slate-300 bg-slate-50/70 p-8 text-center transition hover:border-blue-400 dark:border-slate-700 dark:bg-slate-800/40"
          >
            <Upload className="h-8 w-8 text-blue-600 dark:text-blue-400" />
            <p className="mt-2 text-sm font-semibold text-slate-700 dark:text-slate-200">
              Drag & drop car photos here, or choose an option below
            </p>
            <div className="mt-4 flex flex-wrap justify-center gap-3">
              <button
                type="button"
                onClick={() => fileInputRef.current?.click()}
                className="inline-flex items-center gap-2 rounded-xl bg-blue-600 px-4 py-2.5 text-xs font-bold text-white hover:bg-blue-700"
              >
                <Upload className="h-4 w-4" />
                {t('upload_photos')}
              </button>
              <button
                type="button"
                onClick={openCamera}
                className="inline-flex items-center gap-2 rounded-xl border border-slate-300 bg-white px-4 py-2.5 text-xs font-bold text-slate-700 hover:bg-slate-100 dark:border-slate-700 dark:bg-slate-800 dark:text-slate-200"
              >
                <Camera className="h-4 w-4" />
                {t('camera')}
              </button>
            </div>
            <input
              ref={fileInputRef}
              type="file"
              accept="image/*"
              multiple
              className="hidden"
              onChange={(e) => handleFilesSelected(e.target.files)}
            />
          </div>

          {/* Car Number Input */}
          <div>
            <label className="mb-1.5 block text-xs font-semibold uppercase tracking-wide text-slate-500 dark:text-slate-400">
              Car Number (e.g. TN-01-AB-1234)
            </label>
            <input
              type="text"
              value={carNumber}
              onChange={(e) => onCarNumberChange(e.target.value.toUpperCase())}
              placeholder="Enter car license plate"
              className="w-full rounded-2xl border border-slate-200 bg-slate-50 px-4 py-3 text-sm font-medium outline-none focus:border-blue-500 focus:bg-white dark:border-slate-700 dark:bg-slate-800"
            />
          </div>

          {/* Scan Button */}
          <button
            type="button"
            disabled={photos.length === 0 || isScanning}
            onClick={runScan}
            className="flex w-full items-center justify-center gap-2.5 rounded-2xl bg-blue-600 py-4 text-base font-bold text-white shadow-lg shadow-blue-600/25 transition hover:bg-blue-700 disabled:cursor-not-allowed disabled:opacity-50"
          >
            {isScanning ? (
              <>
                <Loader2 className="h-5 w-5 animate-spin" />
                Scanning {scanProgress} / {photos.length}...
              </>
            ) : (
              <>
                <QrCode className="h-5 w-5" />
                {t('scan_now')} ({photos.length})
              </>
            )}
          </button>
        </div>
      )}

      {/* Error Banner */}
      {scanError && (
        <div className="flex items-start gap-3 rounded-2xl border border-red-200 bg-red-50 p-4 text-sm text-red-700 dark:border-red-900/50 dark:bg-red-950/40 dark:text-red-300">
          <AlertTriangle className="mt-0.5 h-5 w-5 shrink-0" />
          <p>{scanError}</p>
        </div>
      )}

      {/* AI Results Section */}
      {scanResults.length > 0 && overallDamage && (
        <div className="space-y-6">
          {/* Overall Summary Card */}
          {(() => {
            const meta = severityMeta(overallDamage.damage_percent);
            return (
              <div className="animate-scale-in flex flex-col items-center rounded-3xl border border-slate-200/80 bg-white p-8 text-center shadow-sm dark:border-slate-800 dark:bg-slate-900">
                <h2 className="text-lg font-bold text-blue-600 dark:text-blue-400">
                  {t('ai_detection_summary')}
                </h2>
                <div className="mt-5">
                  <ScoreRing
                    value={overallDamage.damage_percent}
                    colorClass={meta.color}
                    label={`${overallDamage.damage_percent}%`}
                    sublabel={t('exterior')}
                  />
                </div>
                <span
                  className={`mt-4 rounded-full px-5 py-1.5 text-sm font-bold ${meta.badge}`}
                >
                  {meta.label}
                </span>

                {overallDamage.damages.length > 0 && (
                  <div className="mt-6 w-full max-w-md space-y-2 text-left">
                    <p className="text-xs font-bold uppercase tracking-wider text-slate-500">
                      {t('detected_issues')}
                    </p>
                    {overallDamage.damages.map((d, idx) => (
                      <div
                        key={idx}
                        className="flex items-center gap-2.5 rounded-xl bg-red-50 px-4 py-2.5 text-sm font-semibold text-red-700 dark:bg-red-950/40 dark:text-red-300"
                      >
                        <AlertTriangle className="h-4 w-4 shrink-0" />
                        <span className="capitalize">{d.replace(/-/g, ' ')}</span>
                      </div>
                    ))}
                  </div>
                )}
              </div>
            );
          })()}

          {/* Comparison Cards */}
          <div>
            <h3 className="mb-4 text-lg font-extrabold">AI Marked Images</h3>
            <div className="space-y-4">
              {scanResults.map((res, idx) => {
                const meta = severityMeta(res.damageResponse.damage_percent);
                return (
                  <div
                    key={res.id}
                    className="rounded-3xl border border-slate-200/80 bg-white p-5 shadow-sm dark:border-slate-800 dark:bg-slate-900"
                  >
                    <div className="flex items-center justify-between">
                      <span className="font-bold">Photo {idx + 1}</span>
                      <span
                        className={`rounded-xl px-3 py-1 text-xs font-bold ${meta.badge}`}
                      >
                        {Math.round(res.damageResponse.damage_percent)}% damage
                      </span>
                    </div>

                    <div className="mt-4 grid grid-cols-1 gap-4 sm:grid-cols-2">
                      <div
                        onClick={() => setLightboxUrl(res.inputImageUrl)}
                        className="relative h-56 cursor-zoom-in overflow-hidden rounded-2xl bg-slate-100 dark:bg-slate-800"
                      >
                        <img
                          src={res.inputImageUrl}
                          alt={`Original ${idx + 1}`}
                          className="h-full w-full object-cover"
                        />
                        <span className="absolute left-3 top-3 rounded-lg bg-black/70 px-2.5 py-1 text-xs font-semibold text-white">
                          {t('original_label')}
                        </span>
                      </div>

                      <div
                        onClick={() => setLightboxUrl(res.resultImageUrl)}
                        className="relative h-56 cursor-zoom-in overflow-hidden rounded-2xl bg-slate-100 dark:bg-slate-800"
                      >
                        <img
                          src={res.resultImageUrl}
                          alt={`AI Marked ${idx + 1}`}
                          className="h-full w-full object-cover"
                        />
                        <span className="absolute left-3 top-3 rounded-lg bg-blue-600/90 px-2.5 py-1 text-xs font-semibold text-white">
                          {t('ai_marked_label')}
                        </span>
                      </div>
                    </div>

                    <div className="mt-3 flex flex-wrap gap-2">
                      {res.damageResponse.damages.length > 0 ? (
                        res.damageResponse.damages.map((dmg, i) => (
                          <span
                            key={i}
                            className="inline-flex items-center gap-1 rounded-lg bg-red-50 px-2.5 py-1 text-xs font-semibold capitalize text-red-700 dark:bg-red-950/40 dark:text-red-300"
                          >
                            <AlertTriangle className="h-3.5 w-3.5" />
                            {dmg.replace(/-/g, ' ')}
                          </span>
                        ))
                      ) : (
                        <span className="inline-flex items-center gap-1 text-xs font-semibold text-emerald-600">
                          <CheckCircle2 className="h-4 w-4" />
                          {t('no_damage')}
                        </span>
                      )}
                    </div>
                  </div>
                );
              })}
            </div>
          </div>

          {/* Action Buttons */}
          <div className="flex flex-col gap-3 sm:flex-row">
            <button
              type="button"
              onClick={onViewReport}
              className="flex flex-1 items-center justify-center gap-2 rounded-2xl bg-emerald-600 py-4 text-sm font-bold text-white shadow-lg shadow-emerald-600/20 hover:bg-emerald-700"
            >
              <FileBarChart className="h-5 w-5" />
              {t('view_full_report')}
            </button>
            <button
              type="button"
              onClick={() => {
                setPhotos([]);
                onResetScan();
              }}
              className="flex flex-1 items-center justify-center gap-2 rounded-2xl border border-slate-300 py-4 text-sm font-bold text-slate-700 hover:bg-slate-100 dark:border-slate-700 dark:text-slate-200 dark:hover:bg-slate-800"
            >
              <RefreshCw className="h-5 w-5" />
              {t('scan_again')}
            </button>
          </div>
        </div>
      )}

      {/* Webcam Modal */}
      {cameraOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/75 p-4">
          <div className="w-full max-w-lg overflow-hidden rounded-3xl bg-slate-900 text-white shadow-2xl">
            <div className="flex items-center justify-between px-5 py-3">
              <span className="text-sm font-bold">Capture Vehicle Photo</span>
              <button
                type="button"
                onClick={closeCamera}
                className="rounded-full p-1 hover:bg-white/10"
              >
                <X className="h-5 w-5" />
              </button>
            </div>
            <video
              ref={videoRef}
              autoPlay
              playsInline
              className="aspect-video w-full bg-black object-cover"
            />
            <div className="flex justify-center gap-4 p-4">
              <button
                type="button"
                onClick={capturePhoto}
                className="inline-flex items-center gap-2 rounded-2xl bg-blue-600 px-6 py-3 text-sm font-bold hover:bg-blue-700"
              >
                <Camera className="h-4 w-4" />
                Capture
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Lightbox */}
      {lightboxUrl && (
        <div
          onClick={() => setLightboxUrl(null)}
          className="fixed inset-0 z-50 flex items-center justify-center bg-black/85 p-4"
        >
          <img
            src={lightboxUrl}
            alt="Zoomed preview"
            className="max-h-[90vh] max-w-[90vw] rounded-2xl object-contain"
          />
        </div>
      )}
    </div>
  );
}
