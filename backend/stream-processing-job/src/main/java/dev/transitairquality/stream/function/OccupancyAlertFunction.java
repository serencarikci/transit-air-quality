package dev.transitairquality.stream.function;

import dev.transitairquality.events.payload.v1.AlertCreatedV1;
import dev.transitairquality.stream.config.JobConfig;
import dev.transitairquality.stream.model.PassengerRecord;
import org.apache.flink.api.common.functions.FlatMapFunction;
import org.apache.flink.util.Collector;

import java.time.Instant;
import java.util.UUID;

/**
 * Emits an {@code OCCUPANCY_THRESHOLD} {@link AlertCreatedV1} whenever a passenger observation's
 * occupancy ratio exceeds {@link JobConfig#occupancyAlertThreshold()}.
 */
public class OccupancyAlertFunction implements FlatMapFunction<PassengerRecord, AlertCreatedV1> {

    private final double threshold;

    public OccupancyAlertFunction(JobConfig config) {
        this.threshold = config.occupancyAlertThreshold();
    }

    @Override
    public void flatMap(PassengerRecord value, Collector<AlertCreatedV1> out) {
        if (value.occupancyRatio() == null || value.occupancyRatio().doubleValue() <= threshold) {
            return;
        }
        out.collect(new AlertCreatedV1(
                UUID.randomUUID().toString(),
                "OCCUPANCY_THRESHOLD",
                "HIGH",
                value.vehicleId(),
                null,
                "Occupancy threshold exceeded",
                "Vehicle " + value.vehicleId() + " occupancy ratio " + value.occupancyRatio()
                        + " exceeded threshold " + threshold + " at stop " + value.stopId(),
                Instant.now()
        ));
    }
}
