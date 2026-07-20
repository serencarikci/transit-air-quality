import { MeasurementBucket, MeasurementSeriesResponse } from '../../api/models';
import { generateTimeSeries } from './mock-helpers';

export function mockMeasurementSeries(
  vehicleId: string,
  metric: string,
  baseline = 650,
  amplitude = 120,
): MeasurementSeriesResponse {
  const points: MeasurementBucket[] = generateTimeSeries(96, 15, baseline, amplitude, vehicleId.length + metric.length).map(
    (point) => ({
      bucket: point.timestamp,
      metric: metric as MeasurementBucket['metric'],
      minValue: Math.max(0, point.value - amplitude * 0.2),
      maxValue: point.value + amplitude * 0.2,
      avgValue: point.value,
      stddevValue: amplitude * 0.1,
      sampleCount: 15,
    }),
  );
  return { vehicleId, metric: metric as MeasurementSeriesResponse['metric'], bucket: '15m', points };
}
