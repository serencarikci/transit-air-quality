package dev.transitairquality.ingestion.adapter.out.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.transitairquality.events.envelope.EventEnvelope;
import dev.transitairquality.ingestion.application.port.out.EventPublisherPort;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class KafkaEventPublisherAdapter implements EventPublisherPort {

	private static final Logger log = LoggerFactory.getLogger(KafkaEventPublisherAdapter.class);

	private final KafkaTemplate<String, String> kafkaTemplate;
	private final ObjectMapper objectMapper;

	public KafkaEventPublisherAdapter(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
		this.kafkaTemplate = kafkaTemplate;
		this.objectMapper = objectMapper;
	}

	@Override
	@Retry(name = "kafkaPublish")
	@CircuitBreaker(name = "kafkaPublish")
	public void publish(String topic, String partitionKey, EventEnvelope<?> envelope) {
		try {
			String json = objectMapper.writeValueAsString(envelope);
			kafkaTemplate.send(topic, partitionKey, json);
		} catch (JsonProcessingException ex) {
			log.error("Failed to serialize event for topic={}", topic, ex);
			throw new IllegalStateException("Failed to serialize event", ex);
		}
	}
}
