export interface OccupancyPoint {
  readonly bucket: string;
  readonly avgOccupancyRatio: number;
  readonly maxOccupancyCount: number;
  readonly observationCount: number;
}

export interface OccupancySeriesResponse {
  readonly vehicleId: string;
  readonly points: readonly OccupancyPoint[];
}

export interface OccupancyAnalytics {
  readonly fleetAverageOccupancyRatio: number;
  readonly peakOccupancyRatio: number;
  readonly overCapacityEvents: number;
  readonly byVehicle: readonly OccupancyByVehicle[];
}

export interface OccupancyByVehicle {
  readonly vehicleId: string;
  readonly avgOccupancyRatio: number;
  readonly maxOccupancyCount: number;
}
