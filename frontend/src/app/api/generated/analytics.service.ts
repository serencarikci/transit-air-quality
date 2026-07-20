import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  CorrelationAnalytics,
  DataQualitySummary,
  FleetAirQualityAnalytics,
  MeasurementDensityPoint,
  MetricType,
  MissingInterval,
  OccupancyAnalytics,
  OverviewSnapshot,
} from '../models';
import { BASE_PATH } from './configuration';
import { toParams, unwrapList } from './http-utils';

@Injectable({ providedIn: 'root' })
export class AnalyticsService {
  private readonly http = inject(HttpClient);
  private readonly basePath = inject(BASE_PATH);

  getOverview(): Observable<OverviewSnapshot> {
    return this.http.get<OverviewSnapshot>(`${this.basePath}/analytics/overview`);
  }

  getAirQuality(): Observable<FleetAirQualityAnalytics> {
    return this.http.get<FleetAirQualityAnalytics>(`${this.basePath}/analytics/air-quality`);
  }

  getOccupancy(): Observable<OccupancyAnalytics> {
    return this.http.get<OccupancyAnalytics>(`${this.basePath}/analytics/occupancy`);
  }

  getCorrelation(metricA: MetricType, metricB: MetricType): Observable<CorrelationAnalytics> {
    return this.http.get<CorrelationAnalytics>(`${this.basePath}/analytics/correlation`, {
      params: toParams({ metricA, metricB }),
    });
  }

  getDataQuality(): Observable<DataQualitySummary> {
    return this.http.get<DataQualitySummary>(`${this.basePath}/analytics/data-quality`);
  }

  getMissingData(): Observable<readonly MissingInterval[]> {
    return unwrapList(
      this.http.get<MissingInterval[] | { content: MissingInterval[] }>(
        `${this.basePath}/analytics/missing-data`,
      ),
    );
  }

  getMeasurementDensity(): Observable<readonly MeasurementDensityPoint[]> {
    return unwrapList(
      this.http.get<MeasurementDensityPoint[] | { content: MeasurementDensityPoint[] }>(
        `${this.basePath}/analytics/measurement-density`,
      ),
    );
  }
}
