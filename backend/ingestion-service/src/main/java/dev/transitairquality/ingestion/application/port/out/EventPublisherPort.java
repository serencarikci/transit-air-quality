package dev.transitairquality.ingestion.application.port.out;

import dev.transitairquality.events.envelope.EventEnvelope;

public interface EventPublisherPort {
    void publish(String topic, String partitionKey, EventEnvelope<?> envelope);
}
