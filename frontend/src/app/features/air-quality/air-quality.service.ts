import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { AnalyticsService } from '../../api/generated';
import { CorrelationAnalytics, FleetAirQualityAnalytics } from '../../api/models';
import { mockFleetAirQuality } from '../../shared/mocks/air-quality.mock';
import { withMockFallback } from '../../shared/utils/mock-fallback';

@Injectable({ providedIn: 'root' })
export class AirQualityService {
  private readonly analyticsService = inject(AnalyticsService);

  getFleetAirQuality(): Observable<FleetAirQualityAnalytics> {
    return withMockFallback(this.analyticsService.getAirQuality(), mockFleetAirQuality);
  }

  getCorrelation(): Observable<CorrelationAnalytics> {
    return withMockFallback(this.analyticsService.getCorrelation('CO2', 'PM25'), () => ({
      metricA: 'CO2',
      metricB: 'PM25',
      correlationCoefficient: 0.62,
      sampleSize: 12500,
    }));
  }
}
