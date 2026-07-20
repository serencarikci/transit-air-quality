# Frontend

Angular 19 dashboard for fleet cabin air quality, occupancy, data quality, and alerts.

Talks to the backend **app** WAR. Defaults: `apiBaseUrl` and `ingestionBaseUrl` = `http://localhost:8080/api/v1`.

## Quick start

```bash
cd frontend
npm install
npm start
```

Open http://localhost:4200 → **Sign in** → **Continue as demo user**.

Backend is optional: with `useMockFallback: true`, failed HTTP calls use bundled mocks.

```bash
npm run build      # → dist/web-dashboard
npm test           # Karma / Jasmine, ChromeHeadless
npm run lint       # tsc --noEmit
```

## Auth (local demo)

No OIDC in the UI yet. Login mints an unsigned demo JWT (`alg: none`) into `localStorage["transitairquality.jwt"]` (`sub: demo-user`, roles `VIEWER` + `ANALYST`, ~8h).

- `authGuard` protects dashboard routes → `/login?redirectTo=…`
- `authInterceptor` sends `Authorization: Bearer …` when a token exists

Production intent: Keycloak realm `transitairquality`, client `transitairquality-dashboard`.

## Environment

`src/environments/` (`AppEnvironment`):

| Field | Meaning |
|-------|---------|
| `apiBaseUrl` | Analytics + shared API (`…/api/v1`) |
| `ingestionBaseUrl` | Imports API (`…/api/v1`, same host in local/dev) |
| `useMockFallback` | On failure, serve mocks instead of breaking the UI |

| File | Typical values |
|------|----------------|
| `environment.ts` / `environment.development.ts` | `http://localhost:8080/api/v1`, mock **on** |
| `environment.production.ts` | `/api/v1`, mock **off** |

Tokens in `app.config.ts`: `BASE_PATH`, `INGESTION_BASE_PATH`.

## Stack

Angular 19 (standalone, signals, lazy routes) · Material 19 · ECharts 5 + ngx-echarts · Leaflet · RxJS 7 · Manrope

## Layout

```text
src/app/
├── api/models/ + api/generated/   # DTOs + hand-written HttpClient services
├── core/                          # guards, interceptors, Auth / timezone / toast
├── features/                      # route pages + feature services
├── shared/                        # charts, map, KPI, mocks, mock-fallback
├── app.routes.ts
└── app.config.ts
```

```text
feature service → api/generated → backend :8080
                 ↘ on error + useMockFallback → shared/mocks
```

## Routes

All dashboard routes use `authGuard` except `/login`.

| Path | Page |
|------|------|
| `/login` | Demo JWT |
| `/overview` | KPIs, import chart, links |
| `/fleet` | Table + Leaflet map |
| `/fleet/:vehicleId` | Sensors, charts, heatmap, time range |
| `/air-quality` | Risk KPIs, correlation, ranking |
| `/occupancy` | Occupancy KPIs / charts |
| `/data-quality` | DQ charts, import errors |
| `/alerts` | Acknowledge / resolve |

Nav: Overview, Fleet, Air Quality, Occupancy, Data Quality, Alerts. Timezone toggle (UTC ↔ local) in the toolbar.

## API clients

Hand-written under `api/generated/` (OpenAPI codegen script is not wired yet).

| Service | Base | Examples |
|---------|------|----------|
| `AnalyticsService` | `BASE_PATH` | `/analytics/overview`, air-quality, occupancy, data-quality |
| `VehiclesService` | `BASE_PATH` | `/vehicles`, measurements, alerts |
| `SensorsService` | `BASE_PATH` | `/sensors`, health |
| `AlertsService` | `BASE_PATH` | `/alerts`, acknowledge, resolve |
| `ImportsService` | `INGESTION_BASE_PATH` | `/imports`, uploads |

Lists may be a bare array or `{ content: T[] }` — clients normalize both.

## Live backend

1. App on `http://localhost:8080` (ingestion + analytics under `/api/v1`)  
2. CORS allows `http://localhost:4200`  
3. Prod: reverse-proxy `/api/v1`; keep mock on until analytics controllers are complete  

## Gaps

- Real Keycloak OIDC login  
- Predictions / Imports / System Health pages (not in nav)  
- Playwright e2e not set up (`e2e/` removed)  
- No frontend Docker image yet  
