package dev.transitairquality.stream.function;

import org.apache.flink.api.common.state.StateTtlConfig;
import org.apache.flink.api.common.state.ValueState;
import org.apache.flink.api.common.state.ValueStateDescriptor;
import org.apache.flink.api.common.time.Time;
import org.apache.flink.configuration.Configuration;
import org.apache.flink.streaming.api.functions.KeyedProcessFunction;
import org.apache.flink.util.Collector;

import java.time.Duration;
import java.util.Objects;

public class DeduplicateFunction<T> extends KeyedProcessFunction<String, T, T> {
	private static final long serialVersionUID = 1L;

	private final Duration retention;

	private transient ValueState<Boolean> seen;

	public DeduplicateFunction(Duration retention) {
		this.retention = retention;
	}

	@Override
	public void open(Configuration parameters) {
		ValueStateDescriptor<Boolean> descriptor = new ValueStateDescriptor<>("dedup-seen", Boolean.class);
		Time ttl = Objects.requireNonNull(Time.milliseconds(retention.toMillis()), "ttl");
		StateTtlConfig ttlConfig = StateTtlConfig.newBuilder(ttl)
				.setUpdateType(StateTtlConfig.UpdateType.OnCreateAndWrite)
				.setStateVisibility(StateTtlConfig.StateVisibility.NeverReturnExpired).build();
		descriptor.enableTimeToLive(ttlConfig);
		seen = getRuntimeContext().getState(descriptor);
	}

	@Override
	public void processElement(T value, KeyedProcessFunction<String, T, T>.Context ctx, Collector<T> out)
			throws Exception {
		Boolean alreadySeen = seen.value();
		if (alreadySeen != null && alreadySeen) {
			return;
		}
		seen.update(true);
		out.collect(value);
	}
}
