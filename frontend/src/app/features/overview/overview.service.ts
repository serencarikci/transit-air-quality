import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { AnalyticsService } from '../../api/generated';
import { OverviewSnapshot } from '../../api/models';
import { mockOverviewSnapshot } from '../../shared/mocks/overview.mock';
import { withMockFallback } from '../../shared/utils/mock-fallback';

@Injectable({ providedIn: 'root' })
export class OverviewService {
  private readonly analyticsService = inject(AnalyticsService);

  getOverview(): Observable<OverviewSnapshot> {
    return withMockFallback(this.analyticsService.getOverview(), mockOverviewSnapshot);
  }
}
