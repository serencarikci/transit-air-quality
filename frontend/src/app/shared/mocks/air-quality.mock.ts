import { FleetAirQualityAnalytics, RiskLevel, VehicleAirQuality } from '../../api/models';
import { generateTimeSeries } from './mock-helpers';
import { mockVehicles } from './fleet.mock';

function riskLevelFor(score: number): RiskLevel {
  if (score >= 0.75) return 'CRITICAL';
  if (score >= 0.5) return 'HIGH';
  if (score >= 0.25) return 'MODERATE';
  return 'LOW';
}

export function mockVehicleAirQuality(vehicleId: string): VehicleAirQuality {
  const history = generateTimeSeries(48, 30, 0.35, 0.3, vehicleId.length).map((point, index) => {
    const score = Math.min(1, Math.max(0, point.value));
    const windowStart = point.timestamp;
    const windowEnd = new Date(new Date(point.timestamp).getTime() + 30 * 60_000).toISOString();
    return {
      windowStart,
      windowEnd,
      metric: 'CO2' as const,
      min: 400 + index,
      max: 900 + index,
      avg: 650 + index,
      stddev: 40,
      count: 30,
      airQualityRiskScore: score,
      riskLevel: riskLevelFor(score),
    };
  });
  const current = history.at(-1);
  return {
    vehicleId,
    currentRiskScore: current?.airQualityRiskScore ?? 0.2,
    currentRiskLevel: current?.riskLevel ?? 'LOW',
    contributingFactors: [
      { metric: 'CO2', weight: 0.5, value: current?.avg ?? 650, description: 'CO2 above threshold' },
      { metric: 'PM25', weight: 0.3, value: 22, description: 'PM2.5 at moderate level' },
      { metric: 'HUMIDITY', weight: 0.2, value: 61, description: 'Humidity is normal' },
    ],
    history,
  };
}

export function mockFleetAirQuality(): FleetAirQualityAnalytics {
  const byVehicle = mockVehicles().map((vehicle) => ({
    vehicleId: vehicle.vehicleId,
    riskScore: vehicle.latestRiskScore ?? 0.2,
    riskLevel: vehicle.latestRiskLevel ?? 'LOW',
  }));
  const distribution: Record<RiskLevel, number> = { LOW: 0, MODERATE: 0, HIGH: 0, CRITICAL: 0 };
  for (const entry of byVehicle) {
    distribution[entry.riskLevel] += 1;
  }
  return {
    fleetAverageRiskScore:
      Math.round((byVehicle.reduce((sum, entry) => sum + entry.riskScore, 0) / byVehicle.length) * 100) / 100,
    highRiskVehicleCount: byVehicle.filter((entry) => entry.riskLevel === 'HIGH' || entry.riskLevel === 'CRITICAL')
      .length,
    riskLevelDistribution: distribution,
    byVehicle,
  };
}
