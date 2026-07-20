# PostgreSQL / TimescaleDB

SQL migrations in [migrations/](migrations/) apply on first container start:

- V1 — extensions, master data, fact tables
- V2 — hypertables and indexes
- V3 — continuous aggregates
- V4 — retention and compression (production-oriented)

Database name default: `transitairquality`.
