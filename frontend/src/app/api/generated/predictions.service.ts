import { HttpClient } from '@angular/common/http';
import { Inject, Injectable, Optional } from '@angular/core';
import { Observable } from 'rxjs';
import { ModelVersion, Prediction, PredictionRequest, TrainModelRequest } from '../models/prediction.model';
import { BaseApiService } from './base.service';
import { BASE_PATH } from './configuration';

/**
 * Generated-compatible client for `/predictions` and `/models`, documented in
 * docs/api/README.md. See `api/generated/README.md`.
 */
@Injectable({ providedIn: 'root' })
export class PredictionsService extends BaseApiService {
  constructor(
    private readonly http: HttpClient,
    @Optional() @Inject(BASE_PATH) private readonly basePath?: string,
  ) {
    super();
  }

  requestPrediction(body: PredictionRequest): Observable<Prediction> {
    return this.http.post<Prediction>(`${this.basePath}/predictions`, body);
  }

  getPrediction(predictionId: string): Observable<Prediction> {
    return this.http.get<Prediction>(`${this.basePath}/predictions/${encodeURIComponent(predictionId)}`);
  }

  listModels(): Observable<readonly ModelVersion[]> {
    return this.http.get<readonly ModelVersion[]>(`${this.basePath}/models`);
  }

  trainModel(body: TrainModelRequest): Observable<ModelVersion> {
    return this.http.post<ModelVersion>(`${this.basePath}/models/train`, body);
  }

  activateModel(modelId: string): Observable<ModelVersion> {
    return this.http.post<ModelVersion>(`${this.basePath}/models/${encodeURIComponent(modelId)}/activate`, {});
  }
}
