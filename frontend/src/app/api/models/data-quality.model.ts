import { QualityStatus } from './common.model';

export interface DataQualitySummary {
  readonly statusCounts: Readonly<Record<QualityStatus, number>>;
  readonly issueCategories: readonly DataQualityIssueCategory[];
  readonly problematicSensors: readonly ProblematicSensor[];
}

export interface DataQualityIssueCategory {
  readonly issueCode: string;
  readonly count: number;
  readonly severity: string;
}

export interface ProblematicSensor {
  readonly sensorId: string;
  readonly vehicleId?: string;
  readonly issueCount: number;
  readonly lastIssueAt: string;
  readonly dominantIssueCode: string;
}

export interface MissingInterval {
  readonly vehicleId: string;
  readonly sensorId: string;
  readonly gapStart: string;
  readonly gapEnd: string;
  readonly gapMinutes: number;
}

export interface MeasurementDensityPoint {
  readonly bucket: string;
  readonly expectedSamples: number;
  readonly actualSamples: number;
  readonly densityRatio: number;
}
