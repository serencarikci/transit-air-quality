# Transit Air Quality — Frontend

Angular dashboard for the Transit Air Quality platform. It visualizes fleet cabin air quality, occupancy, data quality, and alerts by calling **analytics-api** (and optionally **ingestion-service**).

Package name: `web-dashboard`  
Default URL: [http://localhost:4200](http://localhost:4200)

---

## Quick start

```bash
cd frontend
npm install
npm start
```

1. Open http://localhost:4200  
2. Click **Sign in**  
3. Click **Continue as demo user**

You do **not** need the backend running for a local demo. With `useMockFallback: true`, failed API calls are replaced by bundled mock data.

---

## Demo user / auth

There is **no real Keycloak / OIDC login** in this phase.

| What | Detail |
|------|--------|
| Login page | `/login` — mints a local demo JWT |
| Storage key | `localStorage["transitairquality.jwt"]` |
| Token shape | Unsigned JWT (`alg: none`), payload includes `sub: "demo-user"`, roles `VIEWER` + `ANALYST`, ~8h expiry |
| Guard | `authGuard` blocks dashboard routes; unauthenticated users redirect to `/login?redirectTo=…` |
| HTTP | `authInterceptor` adds `Authorization: Bearer <token>` when a token exists |

Relevant files:

- `src/app/features/login/login.component.ts`
- `src/app/core/services/auth.service.ts`
- `src/app/core/guards/auth.guard.ts`
- `src/app/core/interceptors/auth.interceptor.ts`

**Production intent:** replace `loginAsDemoUser()` with Keycloak realm `transitairquality`, client `transitairquality-dashboard`.

---

## Tech stack

| Layer | Choice |
|-------|--------|
| Framework | Angular **19.2** (standalone components, signals, lazy routes) |
| Language | TypeScript **~5.7** |
| UI | Angular Material **19** + CDK (prebuilt theme `azure-blue`, overridden via CSS variables) |
| Charts | **ECharts 5.5** via **ngx-echarts 19** (tree-shaken custom build) |
| Maps | **Leaflet 1.9** (`app-fleet-map`) + OpenStreetMap tiles |
| HTTP | Angular `HttpClient` + functional interceptors |
| Reactive | RxJS **7.8** |
| Font | **Manrope** (single UI typeface) + Material Icons |
| Unit tests | Karma + Jasmine + ChromeHeadless |
| E2E (scripted) | Playwright (`e2e/` not fully wired yet) |

### Leaflet

- Used on **Fleet** (`/fleet`) to plot vehicle lat/lon markers.
- Component: `src/app/shared/components/fleet-map/fleet-map.component.ts`
- Markers are colored by risk: `LOW` / `MODERATE` / `HIGH` / `CRITICAL`
- CSS: `node_modules/leaflet/dist/leaflet.css` (loaded in `angular.json`)
- Default Istanbul-ish view: `[41.015, 28.979]`, zoom `11`
- Tiles: `https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png`
- Marker icon URLs are resolved via `import.meta.url` so esbuild/Vite does not break Leaflet’s default icon paths

### ECharts

- Registered once in `src/app/shared/utils/echarts-setup.ts` and provided with `provideEchartsCore({ echarts })`
- Shared components:
  - `app-bar-chart` — categorical bars (overview imports, risk distribution, occupancy)
  - `app-line-chart` — time series (vehicle detail CO₂ / PM / occupancy)
  - `app-heatmap-chart` — missing-data style heatmaps (vehicle detail)

---

## Scripts

```bash
npm start          # ng serve --port 4200 (development)
npm run build      # production build → dist/web-dashboard
npm run build:prod # explicit production configuration
npm run watch      # rebuild on change
npm test           # Karma unit tests, headless Chrome, single run
npm run test:watch # Karma watch mode
npm run lint       # tsc -p tsconfig.app.json --noEmit
npm run e2e        # playwright test (expects e2e setup)
npm run e2e:ui     # playwright UI mode
```

---

## Environment config

Typed in `src/environments/app-environment.ts`:

| Field | Meaning |
|-------|---------|
| `apiBaseUrl` | analytics-api base, including `/api/v1` |
| `ingestionBaseUrl` | ingestion-service base, including `/api/v1` |
| `useMockFallback` | on API failure, return mock data instead of breaking the UI |
| `production` | build flag |

| File | Values |
|------|--------|
| `environment.ts` (dev default) | `http://localhost:8080/api/v1`, `http://localhost:8082/api/v1`, `useMockFallback: true` |
| `environment.development.ts` | same as local defaults |
| `environment.production.ts` | `/api/v1`, `/ingestion/api/v1`, `useMockFallback: false` |

Production builds replace `environment.ts` via `angular.json` `fileReplacements`.

Injection tokens (wired in `app.config.ts`):

- `BASE_PATH` → `environment.apiBaseUrl`
- `INGESTION_BASE_PATH` → `environment.ingestionBaseUrl`

---

## Architecture

```
src/app/
├── api/
│   ├── models/          # DTOs mirrored from backend domain
│   └── generated/       # thin HttpClient services (manual, not OpenAPI codegen yet)
├── core/
│   ├── guards/          # authGuard
│   ├── interceptors/    # auth + error
│   └── services/        # AuthService, NotificationService, TimezoneService
├── features/            # route-level pages + feature services
├── shared/
│   ├── components/      # KPI, charts, map, loading, empty-state, time-range
│   ├── mocks/           # demo datasets
│   └── utils/           # mock-fallback, echarts-setup
├── app.component.*      # shell: sidenav + toolbar + router-outlet
├── app.config.ts
└── app.routes.ts
```

### Data flow

```
UI feature service
  → generated API client (HttpClient)
  → analytics-api / ingestion-service
  → on error + useMockFallback → shared/mocks/*
```

`withMockFallback()` lives in `src/app/shared/utils/mock-fallback.ts`.

`errorInterceptor` shows snackbars for real failures, but stays quiet for connection/`5xx` errors when mock fallback is enabled (so local demos are not noisy).

### API clients (`src/app/api/generated/`)

| Service | Base | Main endpoints |
|---------|------|----------------|
| `AnalyticsService` | `BASE_PATH` | `/analytics/overview`, `/air-quality`, `/occupancy`, `/correlation`, `/data-quality`, `/missing-data`, `/measurement-density` |
| `VehiclesService` | `BASE_PATH` | `/vehicles`, `/vehicles/{id}`, `…/measurements`, `…/occupancy`, `…/air-quality`, `…/alerts` |
| `SensorsService` | `BASE_PATH` | `/sensors`, `/sensors/{id}/health` |
| `AlertsService` | `BASE_PATH` | `/alerts`, `…/acknowledge`, `…/resolve` |
| `ImportsService` | `INGESTION_BASE_PATH` | `/imports`, `/imports/{id}/errors`, upload telemetry/occupancy |

List responses may be either a bare array or `{ content: T[] }`; `unwrapList()` normalizes both.

Models live under `src/app/api/models/` (`Vehicle`, `OverviewSnapshot`, `Alert`, `MetricType`, risk levels, etc.).

---

## Routes & pages

All dashboard routes use `authGuard` except `/login`.

| Path | Component | What it shows |
|------|-----------|---------------|
| `/login` | Login | Demo JWT minting |
| `/overview` | Overview | KPI cards, import status bar chart, quick links |
| `/fleet` | Fleet list | Searchable table + **Leaflet** map |
| `/fleet/:vehicleId` | Vehicle detail | Sensors, alerts, AQ risk, CO₂/PM/occupancy charts, missing-data heatmap, time-range picker |
| `/air-quality` | Air quality | Fleet risk KPIs, correlation, risk distribution chart, ranking table |
| `/occupancy` | Occupancy | Fleet occupancy KPIs + per-vehicle chart/table |
| `/data-quality` | Data quality | Status/category charts, problematic sensors, missing intervals, import errors |
| `/alerts` | Alerts | Severity-sorted table; acknowledge / resolve actions |
| `**` | — | Redirects to `/overview` |

Lazy loading: each feature is `loadComponent(() => import(...))`.  
`withComponentInputBinding()` maps `:vehicleId` to `VehicleDetailComponent.vehicleId` signal input.

---

## Shell UX

- Left sidenav: Overview, Fleet, Air Quality, Occupancy, Data Quality, Alerts
- Top toolbar: timezone toggle (UTC ↔ local), signed-in subject, Sign out / Sign in
- Theme tokens: CSS variables in `src/styles.scss` (`--taq-*`, Material `--mat-sys-*`)
- Typography: Manrope everywhere (Material list/button tokens overridden so sidenav matches)

Timezone formatting: `TimezoneService` (`src/app/core/services/timezone.service.ts`).

Toasts: `NotificationService` → `MatSnackBar`.

---

## Shared UI building blocks

| Selector | Role |
|----------|------|
| `app-kpi-card` | Metric card |
| `app-loading` | Spinner + label |
| `app-empty-state` | Empty / error placeholder |
| `app-bar-chart` / `app-line-chart` / `app-heatmap-chart` | ECharts wrappers |
| `app-fleet-map` | Leaflet map |
| `app-time-range-picker` | From/to + bucket (`1m`/`5m`/`15m`/`1h`/`1d`) |

---

## Mock data

Under `src/app/shared/mocks/`:

`overview`, `fleet`, `air-quality`, `occupancy`, `alerts`, `data-quality`, `imports`, `predictions`, `sensor`, `measurement`, plus `mock-helpers.ts` for synthetic series.

Feature services wrap every API call with `withMockFallback(...)`.

---

## Build & tooling notes

- Builder: `@angular-devkit/build-angular:application` (esbuild/Vite-based)
- Prefix: `app`
- Styles in `angular.json`: Material `azure-blue` → Leaflet CSS → `src/styles.scss`
- Assets: `public/` (favicon)
- Output: `dist/web-dashboard`
- Unit test example: `src/app/features/overview/overview.service.spec.ts` (provides `BASE_PATH` + `HttpTestingController`)

`npm run generate:api` points at `scripts/generate-api.js`, but the current HTTP clients are **hand-written** under `api/generated/`. Treat OpenAPI codegen as future work.

---

## Backend expectations

For live (non-mock) data:

1. **analytics-api** on `http://localhost:8080` (dev)
2. Optionally **ingestion-service** on `http://localhost:8082` (imports / errors)
3. CORS must allow `http://localhost:4200`
4. In production, reverse-proxy `/api/v1` and `/ingestion/api/v1` to those services (`environment.production.ts`)

If analytics-api controllers are still incomplete, keep `useMockFallback: true` for demos.

---

## Known gaps / not in scope yet

- Keycloak OIDC (demo JWT only)
- Predictions / Imports / System Health pages (removed from nav until implemented)
- Playwright e2e suite not populated
- Frontend Docker image not present (compose may reference it later)
- Real OpenAPI client generation

---

## License

Same as the repository root (`LICENSE`).
