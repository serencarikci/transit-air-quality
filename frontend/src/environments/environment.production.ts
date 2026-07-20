import { AppEnvironment } from './app-environment';

export const environment: AppEnvironment = {
  production: true,
  apiBaseUrl: '/api/v1',
  ingestionBaseUrl: '/ingestion/api/v1',
  useMockFallback: false,
};
