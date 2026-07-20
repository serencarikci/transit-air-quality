import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { AnalyticsService, ImportsService } from '../../api/generated';
import { DataQualitySummary, ImportErrorResponse, MissingInterval } from '../../api/models';
import { mockDataQualitySummary, mockMissingIntervals } from '../../shared/mocks/data-quality.mock';
import { mockImportErrors, mockImports } from '../../shared/mocks/imports.mock';
import { withMockFallback } from '../../shared/utils/mock-fallback';

@Injectable({ providedIn: 'root' })
export class DataQualityService {
  private readonly analyticsService = inject(AnalyticsService);
  private readonly importsService = inject(ImportsService);

  getSummary(): Observable<DataQualitySummary> {
    return withMockFallback(this.analyticsService.getDataQuality(), mockDataQualitySummary);
  }

  getMissingIntervals(): Observable<readonly MissingInterval[]> {
    return withMockFallback(this.analyticsService.getMissingData(), mockMissingIntervals);
  }

  /** Errors from the most recent import, used to populate the "import errors" table. */
  getRecentImportErrors(): Observable<readonly ImportErrorResponse[]> {
    const [latest] = mockImports();
    return withMockFallback(this.importsService.getImportErrors(latest.importId), mockImportErrors);
  }
}
