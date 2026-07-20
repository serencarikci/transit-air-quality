# Sample datasets

**All files here are SYNTHETIC** (or explicitly anonymized samples). They mirror production column layouts for parser development but do **not** represent real fleet measurements or published research results.

| Path | Content |
|------|---------|
| `telemetry/` | Long-form IoT CSV-style telemetry |
| `occupancy/` | Stop boarding and ride count CSV |
| `indoor/` | Indoor sensor JSON (SCD30, etc.) |
| `outdoor/` | Outdoor pollution JSON |

Use `make import-sample` when implemented (Phase 2+) to load into a local stack.
