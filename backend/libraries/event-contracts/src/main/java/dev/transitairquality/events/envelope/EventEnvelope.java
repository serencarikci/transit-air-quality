package dev.transitairquality.events.envelope;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Canonical event envelope shared by all TransitAirQuality Kafka topics.
 * Jackson-agnostic so consumers may use Jackson 2 or 3.
 */
public record EventEnvelope<T>(
        UUID eventId,
        String eventType,
        int eventVersion,
        Instant occurredAt,
        Instant producedAt,
        UUID correlationId,
        UUID causationId,
        String source,
        T payload
) {
    public EventEnvelope {
        Objects.requireNonNull(eventId, "eventId");
        Objects.requireNonNull(eventType, "eventType");
        if (eventVersion < 1) {
            throw new IllegalArgumentException("eventVersion must be >= 1");
        }
        Objects.requireNonNull(occurredAt, "occurredAt");
        Objects.requireNonNull(producedAt, "producedAt");
        Objects.requireNonNull(correlationId, "correlationId");
        Objects.requireNonNull(source, "source");
        if (source.isBlank()) {
            throw new IllegalArgumentException("source must not be blank");
        }
        Objects.requireNonNull(payload, "payload");
    }

    public static <T> EventEnvelope<T> of(
            String eventType,
            Instant occurredAt,
            UUID correlationId,
            UUID causationId,
            String source,
            T payload
    ) {
        Instant now = Instant.now();
        return new EventEnvelope<>(
                UUID.randomUUID(),
                eventType,
                1,
                occurredAt,
                now,
                correlationId,
                causationId,
                source,
                payload
        );
    }
}
