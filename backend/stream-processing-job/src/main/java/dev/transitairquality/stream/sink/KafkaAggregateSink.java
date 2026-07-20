package dev.transitairquality.stream.sink;

import dev.transitairquality.stream.config.JobConfig;
import dev.transitairquality.stream.serde.EnvelopeCodec;
import org.apache.flink.api.common.serialization.SerializationSchema;
import org.apache.flink.connector.base.DeliveryGuarantee;
import org.apache.flink.connector.kafka.sink.KafkaRecordSerializationSchema;
import org.apache.flink.connector.kafka.sink.KafkaSink;

import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.UUID;

public final class KafkaAggregateSink {

	private KafkaAggregateSink() {
	}

	@FunctionalInterface
	public interface KeyExtractor<T> extends Serializable {
		String apply(T value);
	}

	public static <T> KafkaSink<T> build(JobConfig config, String topic, String eventType,
			KeyExtractor<T> keyExtractor) {
		KafkaRecordSerializationSchema<T> recordSerializer = KafkaRecordSerializationSchema.<T>builder().setTopic(topic)
				.setKeySerializationSchema(value -> keyExtractor.apply(value).getBytes(StandardCharsets.UTF_8))
				.setValueSerializationSchema(new EnvelopeSerializationSchema<>(eventType)).build();

		return KafkaSink.<T>builder().setBootstrapServers(config.kafkaBootstrapServers())
				.setRecordSerializer(recordSerializer).setDeliverGuarantee(DeliveryGuarantee.AT_LEAST_ONCE).build();
	}

	private static final class EnvelopeSerializationSchema<T> implements SerializationSchema<T> {
		private static final long serialVersionUID = 1L;

		private final String eventType;
		private transient EnvelopeCodec codec;

		private EnvelopeSerializationSchema(String eventType) {
			this.eventType = eventType;
		}

		@Override
		public byte[] serialize(T element) {
			try {
				if (codec == null) {
					codec = new EnvelopeCodec();
				}
				String json = codec.encode(eventType, Instant.now(), UUID.randomUUID(), element);
				return json.getBytes(StandardCharsets.UTF_8);
			} catch (Exception e) {
				throw new IllegalStateException("Failed to serialize " + eventType + " payload", e);
			}
		}
	}
}
