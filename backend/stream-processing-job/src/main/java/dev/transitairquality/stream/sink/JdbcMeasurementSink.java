package dev.transitairquality.stream.sink;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.transitairquality.stream.config.JobConfig;
import dev.transitairquality.stream.model.Measurement;
import org.apache.flink.api.common.functions.OpenContext;
import org.apache.flink.runtime.state.FunctionInitializationContext;
import org.apache.flink.runtime.state.FunctionSnapshotContext;
import org.apache.flink.streaming.api.checkpoint.CheckpointedFunction;
import org.apache.flink.streaming.api.functions.sink.RichSinkFunction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Batched, idempotent (upsert on {@code (event_id, event_time)} conflict) JDBC sink writing
 * validated/normalized measurements to the {@code sensor_measurements} TimescaleDB hypertable.
 *
 * <p>Plain JDBC is used deliberately instead of {@code flink-connector-jdbc}, which does not yet
 * publish an artifact aligned to Flink 2.2 (see the module README). Batches flush when they
 * reach {@link JobConfig#jdbcBatchSize()} and always flush on checkpoint
 * ({@link CheckpointedFunction#snapshotState}) so no buffered row is lost on failure/restart.
 * Only wired into the pipeline when {@link JobConfig#jdbcEnabled()} is {@code true}.
 */
public class JdbcMeasurementSink extends RichSinkFunction<Measurement> implements CheckpointedFunction {

    private static final Logger LOG = LoggerFactory.getLogger(JdbcMeasurementSink.class);

    private static final String UPSERT_SQL = """
            INSERT INTO sensor_measurements
              (id, event_id, vehicle_id, sensor_id, sensor_model, metric, numeric_value, unit,
               event_time, ingested_at, latitude, longitude, quality_status, source_file, metadata)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?::jsonb)
            ON CONFLICT (event_id, event_time) DO UPDATE SET
              numeric_value = EXCLUDED.numeric_value,
              unit = EXCLUDED.unit,
              quality_status = EXCLUDED.quality_status,
              metadata = EXCLUDED.metadata
            """;

    private final JobConfig config;

    private transient Connection connection;
    private transient PreparedStatement upsertStatement;
    private transient int pendingCount;
    private transient ObjectMapper metadataMapper;

    public JdbcMeasurementSink(JobConfig config) {
        this.config = config;
    }

    @Override
    public void open(OpenContext openContext) throws Exception {
        connection = DriverManager.getConnection(config.jdbcUrl(), config.jdbcUsername(), config.jdbcPassword());
        connection.setAutoCommit(false);
        upsertStatement = connection.prepareStatement(UPSERT_SQL);
        metadataMapper = new ObjectMapper();
        pendingCount = 0;
    }

    @Override
    public void invoke(Measurement value, Context context) throws Exception {
        bind(value);
        upsertStatement.addBatch();
        pendingCount++;
        if (pendingCount >= config.jdbcBatchSize()) {
            flush();
        }
    }

    private void bind(Measurement value) throws Exception {
        upsertStatement.setObject(1, UUID.randomUUID());
        upsertStatement.setString(2, value.eventId());
        upsertStatement.setString(3, value.vehicleId());
        upsertStatement.setString(4, value.sensorId());
        upsertStatement.setString(5, value.sensorModel());
        upsertStatement.setString(6, value.metric());
        upsertStatement.setBigDecimal(7, value.effectiveValue());
        upsertStatement.setString(8, value.effectiveUnit());
        upsertStatement.setTimestamp(9, Timestamp.from(value.eventTime()));
        upsertStatement.setTimestamp(10, Timestamp.from(value.ingestedAt() != null ? value.ingestedAt() : Instant.now()));
        setNullableBigDecimal(11, value.latitude());
        setNullableBigDecimal(12, value.longitude());
        upsertStatement.setString(13, value.qualityStatus());
        upsertStatement.setString(14, value.sourceFile());
        Map<String, Object> metadata = value.metadata() != null ? value.metadata() : Map.of();
        upsertStatement.setString(15, metadataMapper.writeValueAsString(metadata));
    }

    private void setNullableBigDecimal(int index, java.math.BigDecimal value) throws Exception {
        if (value == null) {
            upsertStatement.setNull(index, Types.NUMERIC);
        } else {
            upsertStatement.setBigDecimal(index, value);
        }
    }

    private void flush() throws Exception {
        if (pendingCount == 0) {
            return;
        }
        upsertStatement.executeBatch();
        connection.commit();
        LOG.debug("Flushed {} measurement(s) to TimescaleDB", pendingCount);
        pendingCount = 0;
    }

    @Override
    public void snapshotState(FunctionSnapshotContext context) throws Exception {
        flush();
    }

    @Override
    public void initializeState(FunctionInitializationContext context) {
        // No operator state to restore: batches are flushed on every checkpoint, so a restart
        // only ever replays at-least-once from the last committed Kafka offset.
    }

    @Override
    public void close() throws Exception {
        try {
            flush();
        } finally {
            if (upsertStatement != null) {
                upsertStatement.close();
            }
            if (connection != null) {
                connection.close();
            }
        }
    }
}
