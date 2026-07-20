export interface OverviewSnapshot {
  readonly activeVehicleCount: number;
  readonly activeSensorCount: number;
  readonly latestMeasurementAt?: string;
  readonly highRiskVehicleCount: number;
  readonly dataQualityIssueCount: number;
  readonly importStatusSummary: readonly ImportStatusCount[];
  readonly co2Summary: MetricSummary;
  readonly pm25Summary: MetricSummary;
  readonly occupancySummary: OccupancySummaryStats;
}

export interface ImportStatusCount {
  readonly status: string;
  readonly count: number;
}

export interface MetricSummary {
  readonly avg: number;
  readonly min: number;
  readonly max: number;
  readonly unit: string;
}

export interface OccupancySummaryStats {
  readonly fleetAverageRatio: number;
  readonly peakRatio: number;
  readonly overCapacityVehicleCount: number;
}
