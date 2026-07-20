import { AppEnvironment } from './app-environment';

export type { AppEnvironment } from './app-environment';

export const environment: AppEnvironment = {
  production: false,
  apiBaseUrl: 'http://localhost:8080/api/v1',
  ingestionBaseUrl: 'http://localhost:8082/api/v1',
  useMockFallback: true,
};
