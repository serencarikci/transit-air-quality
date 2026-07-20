export interface AppEnvironment {
  readonly production: boolean;

  readonly apiBaseUrl: string;

  readonly ingestionBaseUrl: string;

  readonly useMockFallback: boolean;
}
