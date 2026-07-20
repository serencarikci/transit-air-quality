package dev.transitairquality.ingestion.adapter.out.messaging;

import dev.transitairquality.events.envelope.EventEnvelope;
import dev.transitairquality.ingestion.application.port.out.EventPublisherPort;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

@Component
public class KafkaEventPublisherAdapter implements EventPublisherPort {

    private static final Logger log = LoggerFactory.getLogger(KafkaEventPublisherAdapter.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper jsonMapper;

    public KafkaEventPublisherAdapter(KafkaTemplate<String, String> kafkaTemplate, JsonMapper jsonMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.jsonMapper = jsonMapper;
    }

    @Override
    @Retry(name = "kafkaPublish")
    @CircuitBreaker(name = "kafkaPublish")
    public void publish(String topic, String partitionKey, EventEnvelope<?> envelope) {
        try {
            String json = jsonMapper.writeValueAsString(envelope);
            kafkaTemplate.send(topic, partitionKey, json);
        } catch (JacksonException ex) {
            log.error("Failed to serialize event for topic={}", topic, ex);
            throw new IllegalStateException("Failed to serialize event", ex);
        }
    }
}
