import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { AnalyticsService } from '../../api/generated';
import { OccupancyAnalytics } from '../../api/models';
import { mockOccupancyAnalytics } from '../../shared/mocks/occupancy.mock';
import { withMockFallback } from '../../shared/utils/mock-fallback';

@Injectable({ providedIn: 'root' })
export class OccupancyService {
  private readonly analyticsService = inject(AnalyticsService);

  getOccupancyAnalytics(): Observable<OccupancyAnalytics> {
    return withMockFallback(this.analyticsService.getOccupancy(), mockOccupancyAnalytics);
  }
}
