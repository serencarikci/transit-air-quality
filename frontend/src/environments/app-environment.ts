export interface AppEnvironment {
  readonly production: boolean;
  /** Base URL of analytics-api, including the `/api/v1` prefix. */
  readonly apiBaseUrl: string;
  /** Base URL of ingestion-service, including the `/api/v1` prefix. */
  readonly ingestionBaseUrl: string;
  /** When the API is unreachable, fall back to bundled mock data instead of failing the UI. */
  readonly useMockFallback: boolean;
}
