import { DataQualitySummary, MeasurementDensityPoint, MissingInterval } from '../../api/models';

export function mockDataQualitySummary(): DataQualitySummary {
  return {
    statusCounts: { VALID: 18420, SUSPECT: 640, INVALID: 95, LATE: 210, DUPLICATE: 34 },
    issueCategories: [
      { issueCode: 'SENSOR_SILENCE', count: 42, severity: 'HIGH' },
      { issueCode: 'OUT_OF_RANGE', count: 31, severity: 'WARNING' },
      { issueCode: 'DUPLICATE_EVENT', count: 34, severity: 'INFO' },
      { issueCode: 'CLOCK_SKEW', count: 12, severity: 'WARNING' },
    ],
    problematicSensors: Array.from({ length: 6 }, (_, index) => ({
      sensorId: `SNS-${100 + index}`,
      vehicleId: `V-2700${index}`,
      issueCount: 20 - index * 2,
      lastIssueAt: new Date(Date.now() - index * 3_600_000).toISOString(),
      dominantIssueCode: index % 2 === 0 ? 'SENSOR_SILENCE' : 'OUT_OF_RANGE',
    })),
  };
}

export function mockMissingIntervals(): readonly MissingInterval[] {
  return Array.from({ length: 8 }, (_, index) => ({
    vehicleId: `V-2700${index % 5}`,
    sensorId: `SNS-${index}`,
    gapStart: new Date(Date.now() - (index + 2) * 3_600_000).toISOString(),
    gapEnd: new Date(Date.now() - (index + 1) * 3_600_000).toISOString(),
    gapMinutes: 45 + index * 5,
  }));
}

export function mockMeasurementDensity(): readonly MeasurementDensityPoint[] {
  return Array.from({ length: 24 }, (_, index) => {
    const expected = 60;
    const actual = Math.max(10, Math.round(expected * (0.7 + Math.sin(index / 3) * 0.25)));
    return {
      bucket: new Date(Date.now() - (24 - index) * 3_600_000).toISOString(),
      expectedSamples: expected,
      actualSamples: actual,
      densityRatio: Math.round((actual / expected) * 100) / 100,
    };
  });
}
