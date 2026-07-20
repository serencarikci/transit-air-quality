import { MeasurementUnit, MetricType, QualityStatus } from './common.model';

export interface Measurement {
  readonly eventId: string;
  readonly vehicleId: string;
  readonly sensorId: string;
  readonly metric: MetricType;
  readonly numericValue: number;
  readonly unit: MeasurementUnit;
  readonly eventTime: string;
  readonly qualityStatus: QualityStatus;
  readonly latitude?: number;
  readonly longitude?: number;
}

/** One point of a bucketed continuous aggregate, as returned by `/measurements?bucket=`. */
export interface MeasurementBucket {
  readonly bucket: string;
  readonly metric: MetricType;
  readonly minValue: number;
  readonly maxValue: number;
  readonly avgValue: number;
  readonly stddevValue: number;
  readonly sampleCount: number;
}

export interface MeasurementSeriesResponse {
  readonly vehicleId: string;
  readonly metric: MetricType;
  readonly bucket: string;
  readonly points: readonly MeasurementBucket[];
}
