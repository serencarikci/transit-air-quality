package dev.transitairquality.events.envelope;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class EventEnvelope<T> {

    private final UUID eventId;
    private final String eventType;
    private final int eventVersion;
    private final Instant occurredAt;
    private final Instant producedAt;
    private final UUID correlationId;
    private final UUID causationId;
    private final String source;
    private final T payload;

    @JsonCreator
    public EventEnvelope(
            @JsonProperty("eventId") UUID eventId,
            @JsonProperty("eventType") String eventType,
            @JsonProperty("eventVersion") int eventVersion,
            @JsonProperty("occurredAt") Instant occurredAt,
            @JsonProperty("producedAt") Instant producedAt,
            @JsonProperty("correlationId") UUID correlationId,
            @JsonProperty("causationId") UUID causationId,
            @JsonProperty("source") String source,
            @JsonProperty("payload") T payload
    ) {
        this.eventId = Objects.requireNonNull(eventId, "eventId");
        this.eventType = Objects.requireNonNull(eventType, "eventType");
        if (eventVersion < 1) {
            throw new IllegalArgumentException("eventVersion must be >= 1");
        }
        this.eventVersion = eventVersion;
        this.occurredAt = Objects.requireNonNull(occurredAt, "occurredAt");
        this.producedAt = Objects.requireNonNull(producedAt, "producedAt");
        this.correlationId = Objects.requireNonNull(correlationId, "correlationId");
        this.causationId = causationId;
        this.source = Objects.requireNonNull(source, "source");
        if (source.trim().isEmpty()) {
            throw new IllegalArgumentException("source must not be blank");
        }
        this.payload = Objects.requireNonNull(payload, "payload");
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
        return new EventEnvelope<T>(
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

    @JsonProperty("eventId")
    public UUID getEventId() {
        return eventId;
    }

    public UUID eventId() {
        return eventId;
    }

    @JsonProperty("eventType")
    public String getEventType() {
        return eventType;
    }

    public String eventType() {
        return eventType;
    }

    @JsonProperty("eventVersion")
    public int getEventVersion() {
        return eventVersion;
    }

    public int eventVersion() {
        return eventVersion;
    }

    @JsonProperty("occurredAt")
    public Instant getOccurredAt() {
        return occurredAt;
    }

    public Instant occurredAt() {
        return occurredAt;
    }

    @JsonProperty("producedAt")
    public Instant getProducedAt() {
        return producedAt;
    }

    public Instant producedAt() {
        return producedAt;
    }

    @JsonProperty("correlationId")
    public UUID getCorrelationId() {
        return correlationId;
    }

    public UUID correlationId() {
        return correlationId;
    }

    @JsonProperty("causationId")
    public UUID getCausationId() {
        return causationId;
    }

    public UUID causationId() {
        return causationId;
    }

    @JsonProperty("source")
    public String getSource() {
        return source;
    }

    public String source() {
        return source;
    }

    @JsonProperty("payload")
    public T getPayload() {
        return payload;
    }

    public T payload() {
        return payload;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        EventEnvelope<?> other = (EventEnvelope<?>) o;
        return eventVersion == other.eventVersion
                && Objects.equals(eventId, other.eventId)
                && Objects.equals(eventType, other.eventType)
                && Objects.equals(occurredAt, other.occurredAt)
                && Objects.equals(producedAt, other.producedAt)
                && Objects.equals(correlationId, other.correlationId)
                && Objects.equals(causationId, other.causationId)
                && Objects.equals(source, other.source)
                && Objects.equals(payload, other.payload);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                eventId, eventType, eventVersion, occurredAt, producedAt,
                correlationId, causationId, source, payload
        );
    }

    @Override
    public String toString() {
        return "EventEnvelope[eventId=" + eventId + ", eventType=" + eventType + "]";
    }
}
