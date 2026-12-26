export interface AuthResponse {
  status: 'success' | 'error';
  message: string;
  otp?: string;
}

export interface DamageResponse {
  damage_percent: number;
  damages: string[];
  result_image: string;
  input_image?: string;
  error?: string;
}

export interface ImageScanResult {
  id: string;
  fileName: string;
  previewUrl: string;
  damageResponse: DamageResponse;
  resultImageUrl: string;
  inputImageUrl: string;
}

export interface InspectionHistory {
  id: string;
  carName: string;
  date: string;
  interiorCount: number;
  exteriorCount: number;
  paperworkCount: number;
  overallScore: number;
  aiDamagePercent: number;
  aiDamages: string[];
  resultImageUrls: string[];
  inputImageUrls: string[];
  carNumber: string;
  status?: string;
  description?: string;
  source?: 'backend' | 'local';
}

export interface BackendHistoryRow {
  id: number | string;
  user_email: string;
  car_name: string;
  scan_date: string;
  interior_score: number;
  exterior_score: number;
  paperwork_score: number;
  status: string;
  description: string;
  created_at?: string;
}

export type LanguageCode = 'en' | 'hi' | 'ta' | 'te';

export type AppView =
  | 'home'
  | 'upload'
  | 'interior'
  | 'exterior'
  | 'paperwork'
  | 'reports'
  | 'history-detail'
  | 'profile';
