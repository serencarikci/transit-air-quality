# Generated-compatible API client

Everything in this folder is **hand-written today** but shaped exactly like the
output of `openapi-generator-cli generate -g typescript-angular` (one
injectable service per controller/tag, a `Configuration` object, a
`BASE_PATH` injection token, `Observable<T>` return types). This is because
`analytics-api` has not published an OpenAPI document yet — see
[`docs/api/README.md`](../../../../../../docs/api/README.md) (Phase 4 note).

Once `analytics-api` exposes `/v3/api-docs`, run:

```bash
npm run generate:api
```

which re-generates this folder from the live spec using
`@openapitools/openapi-generator-cli`. The generated output uses the same
file names/class names used here (`VehiclesService`, `SensorsService`,
`AnalyticsService`, `AlertsService`, `PredictionsService`, `ModelsService`,
`ImportsService`, `Configuration`), so application code that imports from
`src/app/api` does not need to change — only this folder's contents are
replaced.

Do not hand-edit generated output after running the script; instead adjust
`scripts/generate-api.js` or the hand-written stand-ins here while the spec is
unavailable.
