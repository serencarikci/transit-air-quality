package dev.transitairquality.stream.function;

import dev.transitairquality.events.payload.v1.AlertCreatedV1;
import dev.transitairquality.stream.config.JobConfig;
import dev.transitairquality.stream.model.Measurement;
import org.apache.flink.api.common.functions.OpenContext;
import org.apache.flink.api.common.state.ValueState;
import org.apache.flink.api.common.state.ValueStateDescriptor;
import org.apache.flink.streaming.api.functions.KeyedProcessFunction;
import org.apache.flink.util.Collector;

import java.time.Instant;
import java.util.UUID;

/**
 * Watches per-sensor traffic (stream must be keyed by {@code sensorId}) and raises a
 * {@code SENSOR_SILENCE} {@link AlertCreatedV1} when no measurement has been seen for longer
 * than {@code sensor.silence.threshold.seconds} ({@link JobConfig#sensorSilenceThreshold()}).
 *
 * <p>Uses processing-time timers (not event-time) so silence is detected purely from wall-clock
 * gaps in arrival, independent of whether the watermark advances.
 */
public class SensorSilenceFunction extends KeyedProcessFunction<String, Measurement, AlertCreatedV1> {

    private final long silenceThresholdMs;

    private transient ValueState<Long> lastSeenProcessingTime;
    private transient ValueState<String> lastVehicleId;
    private transient ValueState<Long> pendingTimer;

    public SensorSilenceFunction(JobConfig config) {
        this.silenceThresholdMs = config.sensorSilenceThreshold().toMillis();
    }

    @Override
    public void open(OpenContext openContext) {
        lastSeenProcessingTime = getRuntimeContext().getState(
                new ValueStateDescriptor<>("silence-last-seen", Long.class));
        lastVehicleId = getRuntimeContext().getState(
                new ValueStateDescriptor<>("silence-last-vehicle", String.class));
        pendingTimer = getRuntimeContext().getState(
                new ValueStateDescriptor<>("silence-pending-timer", Long.class));
    }

    @Override
    public void processElement(Measurement value, KeyedProcessFunction<String, Measurement, AlertCreatedV1>.Context ctx, Collector<AlertCreatedV1> out) throws Exception {
        long now = ctx.timerService().currentProcessingTime();
        lastSeenProcessingTime.update(now);
        lastVehicleId.update(value.vehicleId());

        Long existingTimer = pendingTimer.value();
        if (existingTimer != null) {
            ctx.timerService().deleteProcessingTimeTimer(existingTimer);
        }
        long nextTimer = now + silenceThresholdMs;
        ctx.timerService().registerProcessingTimeTimer(nextTimer);
        pendingTimer.update(nextTimer);
    }

    @Override
    public void onTimer(long timestamp, KeyedProcessFunction<String, Measurement, AlertCreatedV1>.OnTimerContext ctx, Collector<AlertCreatedV1> out) throws Exception {
        Long lastSeen = lastSeenProcessingTime.value();
        if (lastSeen == null || timestamp - lastSeen < silenceThresholdMs) {
            return;
        }
        String sensorId = ctx.getCurrentKey();
        String vehicleId = lastVehicleId.value();
        out.collect(new AlertCreatedV1(
                UUID.randomUUID().toString(),
                "SENSOR_SILENCE",
                "WARNING",
                vehicleId,
                sensorId,
                "Sensor silence detected",
                "Sensor " + sensorId + " on vehicle " + vehicleId + " has not reported for over "
                        + (silenceThresholdMs / 1000) + "s",
                Instant.now()
        ));
        pendingTimer.clear();
    }
}
