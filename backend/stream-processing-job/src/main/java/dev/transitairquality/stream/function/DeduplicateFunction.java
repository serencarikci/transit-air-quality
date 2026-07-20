package dev.transitairquality.stream.function;

import org.apache.flink.api.common.functions.OpenContext;
import org.apache.flink.api.common.state.ValueState;
import org.apache.flink.api.common.state.ValueStateDescriptor;
import org.apache.flink.api.common.state.StateTtlConfig;
import org.apache.flink.streaming.api.functions.KeyedProcessFunction;
import org.apache.flink.util.Collector;

import java.time.Duration;

/**
 * Generic keyed deduplication: drops any record whose key has already been seen within the
 * retention window, forwards the first occurrence.
 *
 * <p>The stream must be keyed by the natural dedup key (e.g. {@code eventId}) upstream via
 * {@code keyBy}; this function is agnostic to the record type. Dedup state uses TTL so state
 * size stays bounded instead of growing forever.
 */
public class DeduplicateFunction<T> extends KeyedProcessFunction<String, T, T> {

    private final Duration retention;

    private transient ValueState<Boolean> seen;

    public DeduplicateFunction(Duration retention) {
        this.retention = retention;
    }

    @Override
    public void open(OpenContext openContext) {
        ValueStateDescriptor<Boolean> descriptor = new ValueStateDescriptor<>("dedup-seen", Boolean.class);
        StateTtlConfig ttlConfig = StateTtlConfig
                .newBuilder(retention)
                .setUpdateType(StateTtlConfig.UpdateType.OnCreateAndWrite)
                .setStateVisibility(StateTtlConfig.StateVisibility.NeverReturnExpired)
                .build();
        descriptor.enableTimeToLive(ttlConfig);
        seen = getRuntimeContext().getState(descriptor);
    }

    @Override
    public void processElement(T value, KeyedProcessFunction<String, T, T>.Context ctx, Collector<T> out) throws Exception {
        Boolean alreadySeen = seen.value();
        if (alreadySeen != null && alreadySeen) {
            return;
        }
        seen.update(true);
        out.collect(value);
    }
}
