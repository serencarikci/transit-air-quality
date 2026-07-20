import { AlertSeverity, AlertType } from './common.model';

export interface Alert {
  readonly alertId: string;
  readonly alertType: AlertType;
  readonly severity: AlertSeverity;
  readonly vehicleId?: string;
  readonly sensorId?: string;
  readonly title: string;
  readonly message: string;
  readonly raisedAt: string;
  readonly acknowledgedAt?: string;
  readonly acknowledgedBy?: string;
  readonly resolvedAt?: string;
  readonly resolvedBy?: string;
}

export interface AlertActionRequest {
  readonly actor: string;
  readonly note?: string;
}
