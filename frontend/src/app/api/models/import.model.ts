import { ImportStatus } from './common.model';

export interface ImportResponse {
  readonly importId: string;
  readonly importType: string;
  readonly status: ImportStatus;
  readonly totalRows: number;
  readonly processedRows: number;
  readonly validRows: number;
  readonly invalidRows: number;
  readonly duplicateRows: number;
  readonly startedAt: string;
  readonly completedAt?: string;
  readonly durationSeconds?: number;
  readonly sourceFile: string;
  readonly checksumSha256: string;
}

export interface ImportErrorResponse {
  readonly rowNumber: number;
  readonly field: string;
  readonly rawValue: string;
  readonly errorCode: string;
  readonly message: string;
  readonly detectedAt: string;
}

export interface ImportUploadOptions {
  readonly failFast?: boolean;
  readonly delimiter?: string;
  readonly uploadedBy?: string;
}
