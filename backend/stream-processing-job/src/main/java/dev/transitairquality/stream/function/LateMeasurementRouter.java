package dev.transitairquality.stream.function;

import dev.transitairquality.events.payload.v1.LateSensorMeasurementV1;
import dev.transitairquality.stream.model.Measurement;
import org.apache.flink.streaming.api.functions.KeyedProcessFunction;
import org.apache.flink.util.Collector;
import org.apache.flink.util.OutputTag;

import java.time.Instant;

/**
 * Routes measurements whose event time already fell behind the current watermark to the
 * {@link #LATE_TAG} side output (destined for {@code transit.telemetry.late.v1}); everything
 * else passes through to the main output for normalization and windowing.
 *
 * <p>Must run on a stream that already has event-time timestamps and a watermark strategy
 * assigned (see {@code TelemetryPipeline}), keyed by any stable key (e.g. {@code vehicleId}).
 */
public class LateMeasurementRouter extends KeyedProcessFunction<String, Measurement, Measurement> {

    public static final OutputTag<LateSensorMeasurementV1> LATE_TAG =
            new OutputTag<>("late-telemetry") {};

    @Override
    public void processElement(Measurement value, KeyedProcessFunction<String, Measurement, Measurement>.Context ctx, Collector<Measurement> out) {
        long watermark = ctx.timerService().currentWatermark();
        long eventTimeMillis = value.eventTime().toEpochMilli();

        if (watermark > Long.MIN_VALUE && eventTimeMillis < watermark) {
            ctx.output(LATE_TAG, new LateSensorMeasurementV1(
                    value.eventId(),
                    value.vehicleId(),
                    value.sensorId(),
                    value.metric(),
                    value.eventTime(),
                    Instant.ofEpochMilli(watermark),
                    value.rawValue()
            ));
            return;
        }
        out.collect(value);
    }
}
