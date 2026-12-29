export interface ProjectFileEntry {
  path: string;
  size: number;
  category: string;
  isText: boolean;
}

export interface ProjectManifest {
  name: string;
  packageName: string;
  developer: string;
  versionName: string;
  versionCode: number;
  compileSdk: number;
  minSdk: number;
  totalFiles: number;
  totalBytes: number;
  apkBuiltInContainer: boolean;
  files: ProjectFileEntry[];
}

export interface ProjectFilePayload {
  path: string;
  size: number;
  isText: boolean;
  content?: string | null;
  mimeType?: string;
  dataUrl?: string;
}

export type ActiveTab = 'overview' | 'source' | 'build' | 'oppo';

export function formatBytes(bytes: number): string {
  if (bytes <= 0) return '0 B';
  if (bytes < 1024) return `${bytes} B`;
  const kb = bytes / 1024;
  if (kb < 1024) return `${kb.toFixed(1)} KB`;
  return `${(kb / 1024).toFixed(2)} MB`;
}
