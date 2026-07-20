import { Alert } from '../../api/models';

const TYPES: readonly Alert['alertType'][] = [
  'AIR_QUALITY_RISK',
  'OCCUPANCY_THRESHOLD',
  'SENSOR_SILENCE',
  'SENSOR_ANOMALY',
  'DATA_QUALITY',
];
const SEVERITIES: readonly Alert['severity'][] = ['INFO', 'WARNING', 'HIGH', 'CRITICAL'];

export function mockAlerts(vehicleId?: string): readonly Alert[] {
  return Array.from({ length: 10 }, (_, index) => {
    const raisedAt = new Date(Date.now() - index * 45 * 60_000).toISOString();
    const resolved = index % 4 === 0;
    return {
      alertId: `ALT-${1000 + index}`,
      alertType: TYPES[index % TYPES.length],
      severity: SEVERITIES[index % SEVERITIES.length],
      vehicleId: vehicleId ?? `V-2700${index % 9}`,
      sensorId: `SNS-${index}`,
      title: `${TYPES[index % TYPES.length].replace(/_/g, ' ')}`,
      message: 'Threshold exceeded; review recommended.',
      raisedAt,
      acknowledgedAt: index % 3 === 0 ? new Date(Date.parse(raisedAt) + 5 * 60_000).toISOString() : undefined,
      acknowledgedBy: index % 3 === 0 ? 'demo-user' : undefined,
      resolvedAt: resolved ? new Date(Date.parse(raisedAt) + 20 * 60_000).toISOString() : undefined,
      resolvedBy: resolved ? 'demo-user' : undefined,
    };
  });
}
