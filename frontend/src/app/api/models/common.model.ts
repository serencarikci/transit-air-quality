

export type MetricType =
  | 'CO2'
  | 'PM25'
  | 'PM10'
  | 'CO'
  | 'SO2'
  | 'O3'
  | 'TEMPERATURE'
  | 'HUMIDITY'
  | 'PRESSURE'
  | 'VOC'
  | 'IAQ'
  | 'UNKNOWN';

export type MeasurementUnit = 'PPM' | 'UG_M3' | 'CELSIUS' | 'PERCENT' | 'HPA' | 'INDEX' | 'UNKNOWN';

export type QualityStatus = 'VALID' | 'SUSPECT' | 'INVALID' | 'LATE' | 'DUPLICATE';

export type SensorModel = 'BME680' | 'SCD30' | 'SGP40' | 'CCS811' | 'HONDETEC' | 'UNKNOWN';

export type AlertSeverity = 'INFO' | 'WARNING' | 'HIGH' | 'CRITICAL';

export type AlertType =
  | 'AIR_QUALITY_RISK'
  | 'OCCUPANCY_THRESHOLD'
  | 'SENSOR_SILENCE'
  | 'SENSOR_ANOMALY'
  | 'DATA_QUALITY';

export type ImportStatus =
  | 'ACCEPTED'
  | 'VALIDATING'
  | 'PROCESSING'
  | 'COMPLETED'
  | 'COMPLETED_WITH_ERRORS'
  | 'FAILED'
  | 'DUPLICATE_REJECTED';

export type ModelStatus = 'TRAINING' | 'TRAINED' | 'ACTIVE' | 'RETIRED' | 'FAILED';

export type PredictionType =
  | 'NEXT_15_MINUTE_CO2'
  | 'NEXT_STOP_OCCUPANCY'
  | 'AIR_QUALITY_RISK'
  | 'SENSOR_ANOMALY';

export type TimeBucket = '1m' | '5m' | '15m' | '1h' | '1d';

export interface PageResponse<T> {
  readonly content: readonly T[];
  readonly totalElements: number;
  readonly totalPages: number;
  readonly page: number;
  readonly size: number;
}

export interface ListQueryParams {
  readonly page?: number;
  readonly size?: number;
  readonly sort?: string;
}

export interface ProblemDetail {
  readonly type?: string;
  readonly title: string;
  readonly status: number;
  readonly detail?: string;
  readonly instance?: string;
  readonly traceId?: string;
  readonly fieldErrors?: readonly FieldError[];
}

export interface FieldError {
  readonly field: string;
  readonly message: string;
}
