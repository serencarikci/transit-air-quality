import { OverviewSnapshot } from '../../api/models';

export function mockOverviewSnapshot(): OverviewSnapshot {
  return {
    activeVehicleCount: 11,
    activeSensorCount: 44,
    latestMeasurementAt: new Date().toISOString(),
    highRiskVehicleCount: 3,
    dataQualityIssueCount: 119,
    importStatusSummary: [
      { status: 'COMPLETED', count: 5 },
      { status: 'COMPLETED_WITH_ERRORS', count: 2 },
      { status: 'PROCESSING', count: 1 },
      { status: 'FAILED', count: 1 },
    ],
    co2Summary: { avg: 712, min: 410, max: 1420, unit: 'ppm' },
    pm25Summary: { avg: 18.4, min: 4.2, max: 62.1, unit: 'µg/m³' },
    occupancySummary: { fleetAverageRatio: 0.58, peakRatio: 1.12, overCapacityVehicleCount: 2 },
  };
}
