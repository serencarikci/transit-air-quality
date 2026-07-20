import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { ImportErrorResponse, ImportResponse, ImportUploadOptions } from '../models';
import { INGESTION_BASE_PATH } from './configuration';
import { toParams, unwrapList } from './http-utils';

@Injectable({ providedIn: 'root' })
export class ImportsService {
  private readonly http = inject(HttpClient);
  private readonly basePath = inject(INGESTION_BASE_PATH);

  listImports(): Observable<readonly ImportResponse[]> {
    return unwrapList(
      this.http.get<ImportResponse[] | { content: ImportResponse[] }>(`${this.basePath}/imports`),
    );
  }

  getImportErrors(importId: string): Observable<readonly ImportErrorResponse[]> {
    return unwrapList(
      this.http.get<ImportErrorResponse[] | { content: ImportErrorResponse[] }>(
        `${this.basePath}/imports/${encodeURIComponent(importId)}/errors`,
      ),
    );
  }

  uploadTelemetry(file: File, options?: ImportUploadOptions): Observable<ImportResponse> {
    return this.upload('telemetry', file, options);
  }

  uploadOccupancy(file: File, options?: ImportUploadOptions): Observable<ImportResponse> {
    return this.upload('occupancy', file, options);
  }

  private upload(kind: string, file: File, options?: ImportUploadOptions): Observable<ImportResponse> {
    const form = new FormData();
    form.append('file', file);
    return this.http.post<ImportResponse>(`${this.basePath}/imports/${kind}`, form, {
      params: toParams({
        failFast: options?.failFast,
        delimiter: options?.delimiter,
        uploadedBy: options?.uploadedBy,
      }),
    });
  }
}
