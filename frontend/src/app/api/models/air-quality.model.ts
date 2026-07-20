import { MetricType } from './common.model';

export type RiskLevel = 'LOW' | 'MODERATE' | 'HIGH' | 'CRITICAL';

export interface AirQualityAggregatePoint {
  readonly windowStart: string;
  readonly windowEnd: string;
  readonly metric: MetricType;
  readonly min: number;
  readonly max: number;
  readonly avg: number;
  readonly stddev: number;
  readonly count: number;
  readonly airQualityRiskScore: number;
  readonly riskLevel: RiskLevel;
}

export interface VehicleAirQuality {
  readonly vehicleId: string;
  readonly currentRiskScore: number;
  readonly currentRiskLevel: RiskLevel;
  readonly contributingFactors: readonly RiskFactor[];
  readonly history: readonly AirQualityAggregatePoint[];
}

export interface RiskFactor {
  readonly metric: MetricType;
  readonly weight: number;
  readonly value: number;
  readonly description: string;
}

export interface FleetAirQualityAnalytics {
  readonly fleetAverageRiskScore: number;
  readonly highRiskVehicleCount: number;
  readonly riskLevelDistribution: Readonly<Record<RiskLevel, number>>;
  readonly byVehicle: readonly VehicleRiskSummary[];
}

export interface VehicleRiskSummary {
  readonly vehicleId: string;
  readonly riskScore: number;
  readonly riskLevel: RiskLevel;
}

export interface CorrelationAnalytics {
  readonly metricA: MetricType;
  readonly metricB: MetricType;
  readonly correlationCoefficient: number;
  readonly sampleSize: number;
}
