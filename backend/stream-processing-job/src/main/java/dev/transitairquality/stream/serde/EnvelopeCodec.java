package dev.transitairquality.stream.serde;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import dev.transitairquality.events.envelope.EventEnvelope;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

/**
 * Shared Jackson {@link ObjectMapper} plus helpers to encode/decode {@link EventEnvelope}
 * JSON payloads on and off Kafka. Not a Flink construct: any function that needs JSON should
 * hold one instance (created lazily, since {@link ObjectMapper} is not guaranteed serializable
 * across Flink task restarts in every Jackson version).
 */
public final class EnvelopeCodec implements Serializable {

    public static final String SOURCE = "stream-processing-job";

    private transient ObjectMapper mapper;

    public ObjectMapper mapper() {
        if (mapper == null) {
            mapper = new ObjectMapper().registerModule(new JavaTimeModule());
        }
        return mapper;
    }

    public <T> EventEnvelope<T> decode(String json, Class<T> payloadType) throws JsonProcessingException {
        JavaType type = mapper().getTypeFactory().constructParametricType(EventEnvelope.class, payloadType);
        @SuppressWarnings("unchecked")
        EventEnvelope<T> envelope = (EventEnvelope<T>) mapper().readValue(json, type);
        return envelope;
    }

    public <T> String encode(String eventType, Instant occurredAt, UUID correlationId, T payload) throws JsonProcessingException {
        EventEnvelope<T> envelope = EventEnvelope.of(eventType, occurredAt, correlationId, null, SOURCE, payload);
        return mapper().writeValueAsString(envelope);
    }
}
