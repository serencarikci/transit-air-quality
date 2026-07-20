import { SensorModel } from './common.model';

export interface Sensor {
  readonly sensorId: string;
  readonly model: SensorModel;
  readonly serialNumber: string;
  readonly firmwareVersion: string;
  readonly registeredAt: string;
  readonly vehicleId?: string;
  readonly mountLocation?: string;
  readonly installedAt?: string;
  readonly removedAt?: string;
}

export interface SensorHealth {
  readonly sensorId: string;
  readonly healthScore: number;
  readonly lastSeenAt?: string;
  readonly silenceMinutes?: number;
  readonly anomalyCount24h: number;
  readonly qualityBreakdown: Readonly<Record<string, number>>;
}
