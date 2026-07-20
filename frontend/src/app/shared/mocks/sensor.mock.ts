import { Sensor, SensorHealth } from '../../api/models';

const MODELS: readonly Sensor['model'][] = ['BME680', 'SCD30', 'SGP40', 'HONDETEC'];

export function mockSensors(vehicleId?: string): readonly Sensor[] {
  return Array.from({ length: 4 }, (_, index) => ({
    sensorId: `SNS-${vehicleId ?? 'FLEET'}-${index}`,
    model: MODELS[index % MODELS.length],
    serialNumber: `SN${100000 + index}`,
    firmwareVersion: `1.${index}.0`,
    registeredAt: new Date(Date.now() - 200 * 86_400_000).toISOString(),
    vehicleId,
    mountLocation: index % 2 === 0 ? 'cabin-front' : 'cabin-rear',
    installedAt: new Date(Date.now() - 180 * 86_400_000).toISOString(),
  }));
}

export function mockSensorHealth(sensorId: string): SensorHealth {
  return {
    sensorId,
    healthScore: 0.87,
    lastSeenAt: new Date(Date.now() - 3 * 60_000).toISOString(),
    silenceMinutes: 3,
    anomalyCount24h: 1,
    qualityBreakdown: { VALID: 92, SUSPECT: 6, INVALID: 1, LATE: 1 },
  };
}
