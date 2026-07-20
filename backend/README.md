# Backend

Java 21 monorepo (Maven):

- `libraries/` — domain-model, event-contracts, test-fixtures
- `ingestion-service/` — CSV/JSON ingest + Kafka
- `analytics-api/` — REST analytics API
- `stream-processing-job/` — Apache Flink job
- `infrastructure/` — Postgres migrations, Kafka topics, Keycloak, observability
- `datasets/` — synthetic samples + JSON schemas

```bash
# from repo root
mvn -f backend/pom.xml test
# or
make test
```
