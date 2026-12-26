import type {
  AuthResponse,
  BackendHistoryRow,
  DamageResponse,
  InspectionHistory,
} from '../types';

/**
 * In Vite dev (`npm run dev`), requests go to `/api/...` which Vite proxies
 * to `http://localhost/SafeCar/...` (avoiding CORS).
 * In production (`vite build`), `base` is `./`, so requests go to `./...`
 * allowing the built `dist/` folder to be served directly from `http://localhost/SafeCar/`.
 */
const API_BASE =
  import.meta.env.VITE_API_BASE_URL ??
  (import.meta.env.DEV ? '/api' : '.');

const UPLOADS_BASE =
  import.meta.env.VITE_UPLOADS_BASE_URL ??
  (import.meta.env.DEV ? '/uploads' : './uploads');

export function getUploadUrl(filename: string): string {
  if (!filename) return '';
  if (filename.startsWith('http://') || filename.startsWith('https://')) {
    return filename;
  }
  return `${UPLOADS_BASE.replace(/\/$/, '')}/${filename.replace(/^\//, '')}`;
}

async function postForm<T>(endpoint: string, params: Record<string, string | number>): Promise<T> {
  const body = new URLSearchParams();
  Object.entries(params).forEach(([k, v]) => body.append(k, String(v)));

  const res = await fetch(`${API_BASE}/${endpoint}`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
    },
    body: body.toString(),
  });

  if (!res.ok) {
    throw new Error(`HTTP ${res.status}: ${res.statusText}`);
  }
  return res.json() as Promise<T>;
}

export const api = {
  login(email: string, password: string): Promise<AuthResponse> {
    return postForm<AuthResponse>('login.php', { email, password });
  },

  register(email: string, password: string): Promise<AuthResponse> {
    return postForm<AuthResponse>('register.php', { email, password });
  },

  forgotPassword(email: string): Promise<AuthResponse> {
    return postForm<AuthResponse>('forgot_password.php', { email });
  },

  verifyOtp(email: string, otp: string): Promise<AuthResponse> {
    return postForm<AuthResponse>('verify_otp.php', { email, otp });
  },

  resetPassword(email: string, otp: string, newPassword: string): Promise<AuthResponse> {
    return postForm<AuthResponse>('reset_password.php', {
      email,
      otp,
      new_password: newPassword,
    });
  },

  async detectDamage(file: File | Blob, filename = 'car_photo.jpg'): Promise<DamageResponse> {
    const formData = new FormData();
    formData.append('image', file, filename);

    const res = await fetch(`${API_BASE}/detect.php`, {
      method: 'POST',
      body: formData,
    });

    if (!res.ok) {
      throw new Error(`Server error: ${res.status}`);
    }
    return res.json() as Promise<DamageResponse>;
  },

  saveReport(payload: {
    email: string;
    carName: string;
    interior: number;
    exterior: number;
    paperwork: number;
    status: string;
    description: string;
  }): Promise<AuthResponse> {
    return postForm<AuthResponse>('save_report.php', {
      email: payload.email,
      car_name: payload.carName,
      interior: payload.interior,
      exterior: payload.exterior,
      paperwork: payload.paperwork,
      status: payload.status,
      description: payload.description,
    });
  },

  async getHistory(email: string): Promise<InspectionHistory[]> {
    const res = await fetch(
      `${API_BASE}/get_history.php?email=${encodeURIComponent(email)}`
    );
    if (!res.ok) {
      throw new Error(`HTTP ${res.status}`);
    }
    const json = (await res.json()) as {
      status: string;
      data?: BackendHistoryRow[];
      message?: string;
    };
    if (json.status !== 'success' || !Array.isArray(json.data)) {
      return [];
    }
    return json.data.map((row) => {
      const intScore = Number(row.interior_score) || 0;
      const extScore = Number(row.exterior_score) || 0;
      const papScore = Number(row.paperwork_score) || 0;
      const computedScore = Math.min(
        100,
        Math.round(((intScore + extScore + papScore) * 100) / 110)
      );
      return {
        id: `db-${row.id}`,
        carName: row.car_name || 'Unknown Vehicle',
        date: row.scan_date || '',
        interiorCount: intScore,
        exteriorCount: extScore,
        paperworkCount: papScore,
        overallScore: computedScore,
        aiDamagePercent: 0,
        aiDamages: [],
        resultImageUrls: [],
        inputImageUrls: [],
        carNumber: '',
        status: row.status,
        description: row.description,
        source: 'backend',
      };
    });
  },
};
