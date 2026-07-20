import { InjectionToken } from '@angular/core';

/** Base URL for analytics-api (includes `/api/v1`). */
export const BASE_PATH = new InjectionToken<string>('BASE_PATH');

/** Base URL for ingestion-service (includes `/api/v1`). */
export const INGESTION_BASE_PATH = new InjectionToken<string>('INGESTION_BASE_PATH');
