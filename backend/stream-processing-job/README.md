# stream-processing-job

Apache Flink 2.2.1 job for telemetry validation, deduplication, event-time windows, risk scoring, and aggregate emission.

## Build

```bash
mvn -f backend/pom.xml -pl stream-processing-job -am package
```

## Tests

```bash
mvn -f backend/pom.xml -pl stream-processing-job -am test
```

## Configuration

Environment variables mirror `.env.example` (`KAFKA_BOOTSTRAP_SERVERS`, `ALLOWED_OUT_OF_ORDERNESS_SECONDS`, JDBC_*).
