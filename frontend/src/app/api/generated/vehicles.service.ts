import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  Alert,
  MeasurementSeriesResponse,
  MetricType,
  OccupancySeriesResponse,
  TimeBucket,
  Vehicle,
  VehicleAirQuality,
} from '../models';
import { BASE_PATH } from './configuration';
import { toParams, unwrapList } from './http-utils';

export interface TimeRangeQuery {
  readonly from: string;
  readonly to: string;
  readonly bucket?: TimeBucket;
}

export interface MeasurementSeriesQuery extends TimeRangeQuery {
  readonly metric: MetricType;
}

@Injectable({ providedIn: 'root' })
export class VehiclesService {
  private readonly http = inject(HttpClient);
  private readonly basePath = inject(BASE_PATH);

  listVehicles(): Observable<readonly Vehicle[]> {
    return unwrapList(
      this.http.get<Vehicle[] | { content: Vehicle[] }>(`${this.basePath}/vehicles`),
    );
  }

  getVehicle(vehicleId: string): Observable<Vehicle> {
    return this.http.get<Vehicle>(`${this.basePath}/vehicles/${encodeURIComponent(vehicleId)}`);
  }

  getMeasurements(vehicleId: string, query: MeasurementSeriesQuery): Observable<MeasurementSeriesResponse> {
    return this.http.get<MeasurementSeriesResponse>(
      `${this.basePath}/vehicles/${encodeURIComponent(vehicleId)}/measurements`,
      { params: toParams({ ...query }) },
    );
  }

  getOccupancy(vehicleId: string, query: TimeRangeQuery): Observable<OccupancySeriesResponse> {
    return this.http.get<OccupancySeriesResponse>(
      `${this.basePath}/vehicles/${encodeURIComponent(vehicleId)}/occupancy`,
      { params: toParams({ ...query }) },
    );
  }

  getAirQuality(vehicleId: string): Observable<VehicleAirQuality> {
    return this.http.get<VehicleAirQuality>(
      `${this.basePath}/vehicles/${encodeURIComponent(vehicleId)}/air-quality`,
    );
  }

  getAlerts(vehicleId: string): Observable<readonly Alert[]> {
    return unwrapList(
      this.http.get<Alert[] | { content: Alert[] }>(
        `${this.basePath}/vehicles/${encodeURIComponent(vehicleId)}/alerts`,
      ),
    );
  }
}
