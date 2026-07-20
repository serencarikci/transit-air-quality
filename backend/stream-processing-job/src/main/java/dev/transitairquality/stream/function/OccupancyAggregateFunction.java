package dev.transitairquality.stream.function;

import dev.transitairquality.events.payload.v1.OccupancyAggregateV1;
import dev.transitairquality.stream.config.JobConfig;
import dev.transitairquality.stream.model.PassengerRecord;
import org.apache.flink.api.common.functions.AggregateFunction;
import org.apache.flink.streaming.api.datastream.DataStream;
import org.apache.flink.streaming.api.datastream.WindowedStream;
import org.apache.flink.streaming.api.functions.windowing.ProcessWindowFunction;
import org.apache.flink.streaming.api.windowing.windows.TimeWindow;
import org.apache.flink.util.Collector;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;

/**
 * Per-vehicle tumbling window aggregation of occupancy observations into
 * {@link OccupancyAggregateV1}: average occupancy ratio, max observed occupancy count,
 * observation count, and whether any observation in the window breached
 * {@link JobConfig#occupancyAlertThreshold()}.
 */
public final class OccupancyAggregateFunction {

    private static final int SCALE = 4;

    private OccupancyAggregateFunction() {
    }

    public static DataStream<OccupancyAggregateV1> attach(WindowedStream<PassengerRecord, String, TimeWindow> windowedStream, JobConfig config) {
        return windowedStream.aggregate(new Combiner(config.occupancyAlertThreshold()), new Finalizer());
    }

    static final class Accumulator implements Serializable {
        long count;
        BigDecimal ratioSum = BigDecimal.ZERO;
        int maxOccupancyCount = Integer.MIN_VALUE;
        boolean alertTriggered;
    }

    static final class Combiner implements AggregateFunction<PassengerRecord, Accumulator, OccupancyAggregateV1> {

        private final double threshold;

        Combiner(double threshold) {
            this.threshold = threshold;
        }

        @Override
        public Accumulator createAccumulator() {
            return new Accumulator();
        }

        @Override
        public Accumulator add(PassengerRecord value, Accumulator acc) {
            acc.count++;
            if (value.occupancyRatio() != null) {
                acc.ratioSum = acc.ratioSum.add(value.occupancyRatio());
                if (value.occupancyRatio().doubleValue() > threshold) {
                    acc.alertTriggered = true;
                }
            }
            if (value.occupancyCount() != null) {
                acc.maxOccupancyCount = Math.max(acc.maxOccupancyCount, value.occupancyCount());
            }
            return acc;
        }

        @Override
        public OccupancyAggregateV1 getResult(Accumulator acc) {
            BigDecimal avgRatio = acc.count == 0
                    ? BigDecimal.ZERO
                    : acc.ratioSum.divide(BigDecimal.valueOf(acc.count), 8, RoundingMode.HALF_UP).setScale(SCALE, RoundingMode.HALF_UP);
            Integer maxCount = acc.maxOccupancyCount == Integer.MIN_VALUE ? null : acc.maxOccupancyCount;
            return new OccupancyAggregateV1(null, Instant.EPOCH, Instant.EPOCH, avgRatio, maxCount, acc.count, acc.alertTriggered);
        }

        @Override
        public Accumulator merge(Accumulator a, Accumulator b) {
            a.count += b.count;
            a.ratioSum = a.ratioSum.add(b.ratioSum);
            a.maxOccupancyCount = Math.max(a.maxOccupancyCount, b.maxOccupancyCount);
            a.alertTriggered = a.alertTriggered || b.alertTriggered;
            return a;
        }
    }

    static final class Finalizer extends ProcessWindowFunction<OccupancyAggregateV1, OccupancyAggregateV1, String, TimeWindow> {
        @Override
        public void process(String vehicleId, ProcessWindowFunction<OccupancyAggregateV1, OccupancyAggregateV1, String, TimeWindow>.Context context, Iterable<OccupancyAggregateV1> elements, Collector<OccupancyAggregateV1> out) {
            OccupancyAggregateV1 agg = elements.iterator().next();
            out.collect(new OccupancyAggregateV1(
                    vehicleId,
                    Instant.ofEpochMilli(context.window().getStart()),
                    Instant.ofEpochMilli(context.window().getEnd()),
                    agg.avgOccupancyRatio(),
                    agg.maxOccupancyCount(),
                    agg.observationCount(),
                    agg.alertTriggered()
            ));
        }
    }
}
