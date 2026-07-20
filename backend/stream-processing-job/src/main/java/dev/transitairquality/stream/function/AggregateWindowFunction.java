package dev.transitairquality.stream.function;

import dev.transitairquality.stream.model.Measurement;
import dev.transitairquality.stream.model.WindowAggregate;
import org.apache.flink.api.common.functions.AggregateFunction;
import org.apache.flink.streaming.api.datastream.DataStream;
import org.apache.flink.streaming.api.datastream.WindowedStream;
import org.apache.flink.streaming.api.functions.windowing.ProcessWindowFunction;
import org.apache.flink.streaming.api.windowing.windows.TimeWindow;
import org.apache.flink.util.Collector;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.Instant;

/**
 * Per vehicle+metric window aggregation: min, max, avg, count, and population standard
 * deviation, computed incrementally (no buffering of raw elements) via
 * {@link AggregateFunction}, then stamped with the concrete window bounds by a small
 * {@link ProcessWindowFunction}.
 *
 * <p>Works for both tumbling and sliding windows: attach to any
 * {@code WindowedStream<Measurement, String, TimeWindow>} keyed by a composite
 * {@code vehicleId#metric} string.
 */
public final class AggregateWindowFunction {

    private static final int SCALE = 4;
    private static final MathContext MC = new MathContext(12, RoundingMode.HALF_UP);

    private AggregateWindowFunction() {
    }

    public static DataStream<WindowAggregate> attach(WindowedStream<Measurement, String, TimeWindow> windowedStream) {
        return windowedStream.aggregate(new Combiner(), new Finalizer());
    }

    static final class Accumulator implements Serializable {
        String vehicleId;
        String metric;
        long count;
        BigDecimal min;
        BigDecimal max;
        BigDecimal sum = BigDecimal.ZERO;
        BigDecimal sumOfSquares = BigDecimal.ZERO;
    }

    static final class Combiner implements AggregateFunction<Measurement, Accumulator, WindowAggregate> {

        @Override
        public Accumulator createAccumulator() {
            return new Accumulator();
        }

        @Override
        public Accumulator add(Measurement value, Accumulator acc) {
            BigDecimal v = value.effectiveValue();
            if (acc.vehicleId == null) {
                acc.vehicleId = value.vehicleId();
                acc.metric = value.metric();
            }
            acc.count++;
            acc.min = acc.min == null ? v : acc.min.min(v);
            acc.max = acc.max == null ? v : acc.max.max(v);
            acc.sum = acc.sum.add(v);
            acc.sumOfSquares = acc.sumOfSquares.add(v.multiply(v, MC));
            return acc;
        }

        @Override
        public WindowAggregate getResult(Accumulator acc) {
            if (acc.count == 0) {
                return new WindowAggregate(acc.vehicleId, acc.metric, Instant.EPOCH, Instant.EPOCH,
                        BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, 0);
            }
            BigDecimal countDecimal = BigDecimal.valueOf(acc.count);
            BigDecimal avg = acc.sum.divide(countDecimal, MC);
            BigDecimal meanOfSquares = acc.sumOfSquares.divide(countDecimal, MC);
            BigDecimal variance = meanOfSquares.subtract(avg.multiply(avg, MC), MC);
            double stddevRaw = variance.compareTo(BigDecimal.ZERO) > 0 ? Math.sqrt(variance.doubleValue()) : 0.0;
            return new WindowAggregate(
                    acc.vehicleId, acc.metric, Instant.EPOCH, Instant.EPOCH,
                    acc.min.setScale(SCALE, RoundingMode.HALF_UP),
                    acc.max.setScale(SCALE, RoundingMode.HALF_UP),
                    avg.setScale(SCALE, RoundingMode.HALF_UP),
                    BigDecimal.valueOf(stddevRaw).setScale(SCALE, RoundingMode.HALF_UP),
                    acc.count
            );
        }

        @Override
        public Accumulator merge(Accumulator a, Accumulator b) {
            a.count += b.count;
            a.min = combineMin(a.min, b.min);
            a.max = combineMax(a.max, b.max);
            a.sum = a.sum.add(b.sum);
            a.sumOfSquares = a.sumOfSquares.add(b.sumOfSquares);
            if (a.vehicleId == null) {
                a.vehicleId = b.vehicleId;
                a.metric = b.metric;
            }
            return a;
        }

        private static BigDecimal combineMin(BigDecimal a, BigDecimal b) {
            if (a == null) {
                return b;
            }
            return b == null ? a : a.min(b);
        }

        private static BigDecimal combineMax(BigDecimal a, BigDecimal b) {
            if (a == null) {
                return b;
            }
            return b == null ? a : a.max(b);
        }
    }

    static final class Finalizer extends ProcessWindowFunction<WindowAggregate, WindowAggregate, String, TimeWindow> {
        @Override
        public void process(String key, ProcessWindowFunction<WindowAggregate, WindowAggregate, String, TimeWindow>.Context context, Iterable<WindowAggregate> elements, Collector<WindowAggregate> out) {
            WindowAggregate agg = elements.iterator().next();
            out.collect(new WindowAggregate(
                    agg.vehicleId(),
                    agg.metric(),
                    Instant.ofEpochMilli(context.window().getStart()),
                    Instant.ofEpochMilli(context.window().getEnd()),
                    agg.min(),
                    agg.max(),
                    agg.avg(),
                    agg.stddev(),
                    agg.count()
            ));
        }
    }
}
