# Libraries

Shared Maven modules consumed by Java applications.

| Module | Purpose |
|--------|---------|
| [domain-model/](domain-model/) | Pure domain types, enums, `Anonymizer` |
| [event-contracts/](event-contracts/) | Kafka topic names, envelope, versioned payload records |
| [test-fixtures/](test-fixtures/) | Synthetic builders for tests |

Domain code must not depend on Spring or Kafka client libraries.
