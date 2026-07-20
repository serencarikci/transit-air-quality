import { OccupancyAnalytics, OccupancySeriesResponse } from '../../api/models';
import { generateTimeSeries } from './mock-helpers';
import { mockVehicles } from './fleet.mock';

export function mockOccupancySeries(vehicleId: string): OccupancySeriesResponse {
  const points = generateTimeSeries(96, 15, 0.55, 0.35, vehicleId.length).map((point) => ({
    bucket: point.timestamp,
    avgOccupancyRatio: Math.min(1.3, Math.max(0, point.value)),
    maxOccupancyCount: Math.round(point.value * 90),
    observationCount: 6,
  }));
  return { vehicleId, points };
}

export function mockOccupancyAnalytics(): OccupancyAnalytics {
  const byVehicle = mockVehicles().map((vehicle, index) => ({
    vehicleId: vehicle.vehicleId,
    avgOccupancyRatio: Math.round((0.3 + (index % 6) * 0.12) * 100) / 100,
    maxOccupancyCount: 60 + index * 3,
  }));
  return {
    fleetAverageOccupancyRatio: 0.58,
    peakOccupancyRatio: 1.12,
    overCapacityEvents: 4,
    byVehicle,
  };
}
