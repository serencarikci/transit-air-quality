import { ImportErrorResponse, ImportResponse } from '../../api/models';

const STATUSES: readonly ImportResponse['status'][] = [
  'COMPLETED',
  'COMPLETED_WITH_ERRORS',
  'PROCESSING',
  'FAILED',
  'ACCEPTED',
];

export function mockImports(): readonly ImportResponse[] {
  return Array.from({ length: 8 }, (_, index) => {
    const total = 5000 + index * 250;
    const invalid = index % 5 === 1 ? 120 : 5;
    return {
      importId: `IMP-${2000 + index}`,
      importType: index % 2 === 0 ? 'TELEMETRY' : 'OCCUPANCY',
      status: STATUSES[index % STATUSES.length],
      totalRows: total,
      processedRows: total,
      validRows: total - invalid,
      invalidRows: invalid,
      duplicateRows: index % 3,
      startedAt: new Date(Date.now() - index * 3_600_000).toISOString(),
      completedAt: new Date(Date.now() - index * 3_600_000 + 120_000).toISOString(),
      durationSeconds: 120,
      sourceFile: index % 2 === 0 ? `telemetry_${index}.csv` : `occupancy_${index}.csv`,
      checksumSha256: `sha256-${index}`,
    };
  });
}

export function mockImportErrors(): readonly ImportErrorResponse[] {
  return Array.from({ length: 6 }, (_, index) => ({
    rowNumber: 100 + index * 37,
    field: index % 2 === 0 ? 'eventTime' : 'numericValue',
    rawValue: index % 2 === 0 ? 'not-a-date' : 'NaN',
    errorCode: index % 2 === 0 ? 'INVALID_TIMESTAMP' : 'INVALID_NUMBER',
    message: 'Field could not be validated.',
    detectedAt: new Date(Date.now() - index * 60_000).toISOString(),
  }));
}
