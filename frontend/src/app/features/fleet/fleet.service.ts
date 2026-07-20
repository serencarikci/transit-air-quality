import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { VehiclesService } from '../../api/generated';
import { MeasurementSeriesQuery, TimeRangeQuery } from '../../api/generated/vehicles.service';
import { Alert, MeasurementSeriesResponse, OccupancySeriesResponse, Vehicle, VehicleAirQuality } from '../../api/models';
import { mockVehicle, mockVehicles } from '../../shared/mocks/fleet.mock';
import { mockMeasurementSeries } from '../../shared/mocks/measurement.mock';
import { mockOccupancySeries } from '../../shared/mocks/occupancy.mock';
import { mockVehicleAirQuality } from '../../shared/mocks/air-quality.mock';
import { mockAlerts } from '../../shared/mocks/alerts.mock';
import { withMockFallback } from '../../shared/utils/mock-fallback';

@Injectable({ providedIn: 'root' })
export class FleetService {
  private readonly vehiclesService = inject(VehiclesService);

  listVehicles(): Observable<readonly Vehicle[]> {
    return withMockFallback(this.vehiclesService.listVehicles(), mockVehicles);
  }

  getVehicle(vehicleId: string): Observable<Vehicle> {
    return withMockFallback(this.vehiclesService.getVehicle(vehicleId), () => mockVehicle(vehicleId));
  }

  getMeasurements(vehicleId: string, query: MeasurementSeriesQuery): Observable<MeasurementSeriesResponse> {
    return withMockFallback(this.vehiclesService.getMeasurements(vehicleId, query), () =>
      mockMeasurementSeries(vehicleId, query.metric),
    );
  }

  getOccupancy(vehicleId: string, query: TimeRangeQuery): Observable<OccupancySeriesResponse> {
    return withMockFallback(this.vehiclesService.getOccupancy(vehicleId, query), () =>
      mockOccupancySeries(vehicleId),
    );
  }

  getAirQuality(vehicleId: string): Observable<VehicleAirQuality> {
    return withMockFallback(this.vehiclesService.getAirQuality(vehicleId), () => mockVehicleAirQuality(vehicleId));
  }

  getAlerts(vehicleId: string): Observable<readonly Alert[]> {
    return withMockFallback(this.vehiclesService.getAlerts(vehicleId), () => mockAlerts(vehicleId));
  }
}
