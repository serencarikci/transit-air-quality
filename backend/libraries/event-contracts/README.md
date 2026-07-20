# Event Contracts

Versioned Kafka event envelopes, payload records, and JSON Schema definitions.

## Topics

See root README and `backend/datasets/schemas/` for the full topic list.

## Rules

- Envelope fields are stable across event types.
- Payload types are versioned (`v1` package).
- Partition keys: telemetry/passenger → `vehicleId`; imports → `importId`; sensor health → `sensorId`.
