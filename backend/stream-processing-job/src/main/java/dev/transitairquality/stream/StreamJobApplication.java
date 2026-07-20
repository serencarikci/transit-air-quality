package dev.transitairquality.stream;

import dev.transitairquality.events.payload.v1.AlertCreatedV1;
import dev.transitairquality.events.payload.v1.DataQualityIssueRaisedV1;
import dev.transitairquality.events.payload.v1.PassengerObservationValidatedV1;
import dev.transitairquality.events.payload.v1.SensorMeasurementValidatedV1;
import dev.transitairquality.stream.config.JobConfig;
import dev.transitairquality.stream.model.Measurement;
import dev.transitairquality.stream.model.PassengerRecord;
import dev.transitairquality.stream.pipeline.OccupancyPipeline;
import dev.transitairquality.stream.pipeline.TelemetryPipeline;
import dev.transitairquality.stream.sink.JdbcMeasurementSink;
import dev.transitairquality.stream.sink.KafkaAggregateSink;
import org.apache.flink.api.common.eventtime.WatermarkStrategy;
import org.apache.flink.api.common.serialization.SimpleStringSchema;
import org.apache.flink.configuration.Configuration;
import org.apache.flink.configuration.RestartStrategyOptions;
import org.apache.flink.connector.kafka.source.KafkaSource;
import org.apache.flink.connector.kafka.source.enumerator.initializer.OffsetsInitializer;
import org.apache.flink.streaming.api.CheckpointingMode;
import org.apache.flink.streaming.api.datastream.DataStream;
import org.apache.flink.streaming.api.environment.CheckpointConfig;
import org.apache.flink.streaming.api.environment.StreamExecutionEnvironment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Entry point for the TransitAirQuality Phase 3 Flink job.
 *
 * <p>Wires {@link TelemetryPipeline} (telemetry raw → validated/late/invalid/aggregates) and
 * {@link OccupancyPipeline} (passenger raw → validated/alerts/aggregates) between real Kafka
 * sources/sinks, configures checkpointing and the restart strategy, and optionally attaches the
 * {@link JdbcMeasurementSink} when {@code jdbc.enabled=true}.
 *
 * <p>See the module README for how to submit this job to a Flink cluster.
 */
public final class StreamJobApplication {

    private static final Logger LOG = LoggerFactory.getLogger(StreamJobApplication.class);

    private StreamJobApplication() {
    }

    public static void main(String[] args) throws Exception {
        JobConfig config = JobConfig.load(args);

        Configuration flinkConfig = new Configuration();
        flinkConfig.set(RestartStrategyOptions.RESTART_STRATEGY, "fixed-delay");
        flinkConfig.set(RestartStrategyOptions.RESTART_STRATEGY_FIXED_DELAY_ATTEMPTS, config.restartAttempts());
        flinkConfig.set(RestartStrategyOptions.RESTART_STRATEGY_FIXED_DELAY_DELAY, config.restartDelay());

        StreamExecutionEnvironment env = StreamExecutionEnvironment.getExecutionEnvironment(flinkConfig);
        if (config.jobParallelism() > 0) {
            env.setParallelism(config.jobParallelism());
        }

        env.enableCheckpointing(config.checkpointIntervalMs());
        CheckpointConfig checkpointConfig = env.getCheckpointConfig();
        checkpointConfig.setCheckpointingMode(CheckpointingMode.EXACTLY_ONCE);
        checkpointConfig.setMinPauseBetweenCheckpoints(config.checkpointMinPauseMs());
        checkpointConfig.setCheckpointTimeout(config.checkpointTimeoutMs());
        checkpointConfig.setTolerableCheckpointFailureNumber(3);
        checkpointConfig.setExternalizedCheckpointCleanup(CheckpointConfig.ExternalizedCheckpointCleanup.RETAIN_ON_CANCELLATION);

        DataStream<String> rawTelemetry = env.fromSource(
                telemetrySource(config), WatermarkStrategy.noWatermarks(), "telemetry-raw-source");
        DataStream<String> rawPassenger = env.fromSource(
                passengerSource(config), WatermarkStrategy.noWatermarks(), "passenger-raw-source");

        TelemetryPipeline.Result telemetry = TelemetryPipeline.build(rawTelemetry, config);
        OccupancyPipeline.Result occupancy = OccupancyPipeline.build(rawPassenger, config);

        wireSinks(config, telemetry, occupancy);

        env.execute("transitairquality-stream-processing-job");
    }

    private static KafkaSource<String> telemetrySource(JobConfig config) {
        return KafkaSource.<String>builder()
                .setBootstrapServers(config.kafkaBootstrapServers())
                .setTopics(config.telemetryRawTopic())
                .setGroupId(config.kafkaConsumerGroupId())
                .setStartingOffsets(OffsetsInitializer.earliest())
                .setValueOnlyDeserializer(new SimpleStringSchema())
                .build();
    }

    private static KafkaSource<String> passengerSource(JobConfig config) {
        return KafkaSource.<String>builder()
                .setBootstrapServers(config.kafkaBootstrapServers())
                .setTopics(config.passengerRawTopic())
                .setGroupId(config.kafkaConsumerGroupId())
                .setStartingOffsets(OffsetsInitializer.earliest())
                .setValueOnlyDeserializer(new SimpleStringSchema())
                .build();
    }

    private static void wireSinks(JobConfig config, TelemetryPipeline.Result telemetry, OccupancyPipeline.Result occupancy) {
        telemetry.validated()
                .map(StreamJobApplication::toValidatedTelemetry)
                .sinkTo(KafkaAggregateSink.build(config, config.telemetryValidatedTopic(), "SensorMeasurementValidated", Measurement::vehicleId))
                .name("sink-telemetry-validated");

        DataStream<DataQualityIssueRaisedV1> allInvalid = telemetry.invalid().union(occupancy.invalid());
        allInvalid
                .sinkTo(KafkaAggregateSink.build(config, config.dataQualityIssueTopic(), "DataQualityIssueRaised", StreamJobApplication::issueKey))
                .name("sink-data-quality-issue");
        telemetry.invalid()
                .sinkTo(KafkaAggregateSink.build(config, config.telemetryInvalidTopic(), "DataQualityIssueRaised", StreamJobApplication::issueKey))
                .name("sink-telemetry-invalid-dead-letter");

        telemetry.late()
                .sinkTo(KafkaAggregateSink.build(config, config.telemetryLateTopic(), "LateSensorMeasurement", late -> late.vehicleId()))
                .name("sink-telemetry-late");

        telemetry.tumblingAirQualityAggregates().union(telemetry.slidingAirQualityAggregates())
                .sinkTo(KafkaAggregateSink.build(config, config.airQualityAggregateTopic(), "AirQualityAggregate", aggregate -> aggregate.vehicleId()))
                .name("sink-air-quality-aggregate");

        DataStream<AlertCreatedV1> allAlerts = telemetry.sensorSilenceAlerts().union(occupancy.occupancyAlerts());
        allAlerts
                .sinkTo(KafkaAggregateSink.build(config, config.alertCreatedTopic(), "AlertCreated", StreamJobApplication::alertKey))
                .name("sink-alert-created");

        occupancy.validated()
                .map(StreamJobApplication::toValidatedPassenger)
                .sinkTo(KafkaAggregateSink.build(config, config.passengerValidatedTopic(), "PassengerObservationValidated", PassengerRecord::vehicleId))
                .name("sink-passenger-validated");

        occupancy.occupancyAggregates()
                .sinkTo(KafkaAggregateSink.build(config, config.occupancyAggregateTopic(), "OccupancyAggregate", aggregate -> aggregate.vehicleId()))
                .name("sink-occupancy-aggregate");

        if (config.jdbcEnabled()) {
            LOG.info("JDBC sink enabled: writing validated measurements to {}", config.jdbcUrl());
            telemetry.validated().addSink(new JdbcMeasurementSink(config)).name("sink-jdbc-timescale");
        } else {
            LOG.info("JDBC sink disabled (jdbc.enabled=false); validated measurements are Kafka-only");
        }
    }

    private static SensorMeasurementValidatedV1 toValidatedTelemetry(Measurement m) {
        return new SensorMeasurementValidatedV1(
                m.eventId(), m.vehicleId(), m.sensorId(), m.sensorModel(), m.metric(),
                m.effectiveValue(), m.effectiveUnit(), m.eventTime(), m.qualityStatus(), m.metadata()
        );
    }

    private static PassengerObservationValidatedV1 toValidatedPassenger(PassengerRecord p) {
        return new PassengerObservationValidatedV1(
                p.vehicleId(), p.stopId(), p.tripId(), p.eventTime(), p.occupancyCount(), p.occupancyRatio(), p.qualityStatus()
        );
    }

    private static String issueKey(DataQualityIssueRaisedV1 issue) {
        return issue.entityId() != null ? issue.entityId() : "unknown";
    }

    private static String alertKey(AlertCreatedV1 alert) {
        if (alert.vehicleId() != null) {
            return alert.vehicleId();
        }
        return alert.sensorId() != null ? alert.sensorId() : "unknown";
    }
}
