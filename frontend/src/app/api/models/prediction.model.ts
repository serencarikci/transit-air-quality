import { ModelStatus, PredictionType } from './common.model';

export interface PredictionRequest {
  readonly predictionType: PredictionType;
  readonly vehicleId: string;
  readonly modelId?: string;
  readonly features?: Readonly<Record<string, unknown>>;
}

export interface Prediction {
  readonly predictionId: string;
  readonly predictionType: PredictionType;
  readonly modelId: string;
  readonly vehicleId: string;
  readonly predictedValue?: number;
  readonly predictedLabel?: string;
  readonly requestedAt: string;
  readonly completedAt?: string;
  readonly status: 'PENDING' | 'COMPLETED' | 'FAILED';
}

export interface ModelVersion {
  readonly modelId: string;
  readonly version: string;
  readonly predictionType: PredictionType;
  readonly status: ModelStatus;
  readonly trainedAt?: string;
  readonly activatedAt?: string;
  readonly metrics: Readonly<Record<string, number>>;
}

export interface TrainModelRequest {
  readonly predictionType: PredictionType;
  readonly datasetFrom?: string;
  readonly datasetTo?: string;
}
