import { ModelVersion, Prediction } from '../../api/models';

export function mockModels(): readonly ModelVersion[] {
  return [
    {
      modelId: 'co2-forecaster',
      version: '1.4.0',
      predictionType: 'NEXT_15_MINUTE_CO2',
      status: 'ACTIVE',
      trainedAt: new Date(Date.now() - 20 * 86_400_000).toISOString(),
      activatedAt: new Date(Date.now() - 18 * 86_400_000).toISOString(),
      metrics: { mae: 42.1, rmse: 61.8 },
    },
    {
      modelId: 'occupancy-next-stop',
      version: '2.1.0',
      predictionType: 'NEXT_STOP_OCCUPANCY',
      status: 'ACTIVE',
      trainedAt: new Date(Date.now() - 10 * 86_400_000).toISOString(),
      activatedAt: new Date(Date.now() - 9 * 86_400_000).toISOString(),
      metrics: { mae: 0.08, rmse: 0.12 },
    },
    {
      modelId: 'air-quality-risk',
      version: '0.9.0',
      predictionType: 'AIR_QUALITY_RISK',
      status: 'TRAINED',
      trainedAt: new Date(Date.now() - 2 * 86_400_000).toISOString(),
      metrics: { auc: 0.87 },
    },
  ];
}

export function mockPredictions(): readonly Prediction[] {
  return Array.from({ length: 5 }, (_, index) => ({
    predictionId: `PRD-${5000 + index}`,
    predictionType: 'NEXT_15_MINUTE_CO2',
    modelId: 'co2-forecaster',
    vehicleId: `V-2700${index}`,
    predictedValue: 700 + index * 15,
    requestedAt: new Date(Date.now() - index * 90_000).toISOString(),
    completedAt: new Date(Date.now() - index * 90_000 + 2_000).toISOString(),
    status: 'COMPLETED' as const,
  }));
}
