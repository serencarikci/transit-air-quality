package dev.transitairquality.stream.pipeline;

import dev.transitairquality.events.payload.v1.AirQualityAggregateV1;
import dev.transitairquality.events.payload.v1.AlertCreatedV1;
import dev.transitairquality.events.payload.v1.DataQualityIssueRaisedV1;
import dev.transitairquality.events.payload.v1.LateSensorMeasurementV1;
import dev.transitairquality.stream.config.JobConfig;
import dev.transitairquality.stream.function.AggregateWindowFunction;
import dev.transitairquality.stream.function.DeduplicateFunction;
import dev.transitairquality.stream.function.LateMeasurementRouter;
import dev.transitairquality.stream.function.NormalizeMeasurementFunction;
import dev.transitairquality.stream.function.RiskScoreCalculator;
import dev.transitairquality.stream.function.SensorSilenceFunction;
import dev.transitairquality.stream.function.ValidateMeasurementFunction;
import dev.transitairquality.stream.model.Measurement;
import dev.transitairquality.stream.model.WindowAggregate;
import org.apache.flink.api.common.eventtime.WatermarkStrategy;
import org.apache.flink.streaming.api.datastream.DataStream;
import org.apache.flink.streaming.api.datastream.SingleOutputStreamOperator;
import org.apache.flink.streaming.api.windowing.assigners.SlidingEventTimeWindows;
import org.apache.flink.streaming.api.windowing.assigners.TumblingEventTimeWindows;
import org.apache.flink.streaming.api.windowing.time.Time;

import java.math.BigDecimal;
import java.time.Duration;

public final class TelemetryPipeline {

	private TelemetryPipeline() {
	}

	public static final class Result {
		private final DataStream<Measurement> validated;
		private final DataStream<DataQualityIssueRaisedV1> invalid;
		private final DataStream<LateSensorMeasurementV1> late;
		private final DataStream<WindowAggregate> tumblingAggregates;
		private final DataStream<WindowAggregate> slidingAggregates;
		private final DataStream<AirQualityAggregateV1> tumblingAirQualityAggregates;
		private final DataStream<AirQualityAggregateV1> slidingAirQualityAggregates;
		private final DataStream<AlertCreatedV1> sensorSilenceAlerts;

		public Result(DataStream<Measurement> validated, DataStream<DataQualityIssueRaisedV1> invalid,
				DataStream<LateSensorMeasurementV1> late, DataStream<WindowAggregate> tumblingAggregates,
				DataStream<WindowAggregate> slidingAggregates,
				DataStream<AirQualityAggregateV1> tumblingAirQualityAggregates,
				DataStream<AirQualityAggregateV1> slidingAirQualityAggregates,
				DataStream<AlertCreatedV1> sensorSilenceAlerts) {
			this.validated = validated;
			this.invalid = invalid;
			this.late = late;
			this.tumblingAggregates = tumblingAggregates;
			this.slidingAggregates = slidingAggregates;
			this.tumblingAirQualityAggregates = tumblingAirQualityAggregates;
			this.slidingAirQualityAggregates = slidingAirQualityAggregates;
			this.sensorSilenceAlerts = sensorSilenceAlerts;
		}

		public DataStream<Measurement> validated() {
			return validated;
		}

		public DataStream<DataQualityIssueRaisedV1> invalid() {
			return invalid;
		}

		public DataStream<LateSensorMeasurementV1> late() {
			return late;
		}

		public DataStream<WindowAggregate> tumblingAggregates() {
			return tumblingAggregates;
		}

		public DataStream<WindowAggregate> slidingAggregates() {
			return slidingAggregates;
		}

		public DataStream<AirQualityAggregateV1> tumblingAirQualityAggregates() {
			return tumblingAirQualityAggregates;
		}

		public DataStream<AirQualityAggregateV1> slidingAirQualityAggregates() {
			return slidingAirQualityAggregates;
		}

		public DataStream<AlertCreatedV1> sensorSilenceAlerts() {
			return sensorSilenceAlerts;
		}
	}

	public static Result build(DataStream<String> rawTelemetry, JobConfig config) {
		SingleOutputStreamOperator<Measurement> parsed = rawTelemetry.process(new ValidateMeasurementFunction())
				.name("validate-telemetry").uid("validate-telemetry");
		DataStream<DataQualityIssueRaisedV1> invalid = parsed.getSideOutput(ValidateMeasurementFunction.INVALID_TAG);

		DataStream<Measurement> deduplicated = parsed.keyBy(Measurement::eventId)
				.process(new DeduplicateFunction<Measurement>(dedupRetention(config))).name("deduplicate-telemetry")
				.uid("deduplicate-telemetry");

		DataStream<Measurement> withWatermarks = deduplicated.assignTimestampsAndWatermarks(
				WatermarkStrategy.<Measurement>forBoundedOutOfOrderness(config.allowedOutOfOrderness())
						.withTimestampAssigner((m, recordTimestamp) -> m.eventTime().toEpochMilli()));

		SingleOutputStreamOperator<Measurement> routed = withWatermarks.keyBy(Measurement::vehicleId)
				.process(new LateMeasurementRouter()).name("route-late-telemetry").uid("route-late-telemetry");
		DataStream<LateSensorMeasurementV1> late = routed.getSideOutput(LateMeasurementRouter.LATE_TAG);

		DataStream<Measurement> normalized = routed.map(new NormalizeMeasurementFunction()).name("normalize-telemetry")
				.uid("normalize-telemetry");

		DataStream<WindowAggregate> tumblingAggregates = AggregateWindowFunction
				.attach(normalized.keyBy(TelemetryPipeline::vehicleMetricKey)
						.window(TumblingEventTimeWindows.of(Time.milliseconds(config.oneMinuteWindow().toMillis()))))
				.name("tumbling-1m-aggregate").uid("tumbling-1m-aggregate");

		DataStream<WindowAggregate> slidingAggregates = AggregateWindowFunction
				.attach(normalized.keyBy(TelemetryPipeline::vehicleMetricKey)
						.window(SlidingEventTimeWindows.of(Time.milliseconds(config.fiveMinuteWindow().toMillis()),
								Time.milliseconds(config.slidingWindowStep().toMillis()))))
				.name("sliding-5m-aggregate").uid("sliding-5m-aggregate");

		RiskScoreCalculator riskScoreCalculator = new RiskScoreCalculator(config);
		DataStream<AirQualityAggregateV1> tumblingAirQualityAggregates = tumblingAggregates
				.map(agg -> toAirQualityAggregate(agg, riskScoreCalculator)).name("air-quality-risk-score-1m")
				.uid("air-quality-risk-score-1m");
		DataStream<AirQualityAggregateV1> slidingAirQualityAggregates = slidingAggregates
				.map(agg -> toAirQualityAggregate(agg, riskScoreCalculator)).name("air-quality-risk-score-5m")
				.uid("air-quality-risk-score-5m");

		DataStream<AlertCreatedV1> sensorSilenceAlerts = normalized.keyBy(Measurement::sensorId)
				.process(new SensorSilenceFunction(config)).name("sensor-silence-monitor")
				.uid("sensor-silence-monitor");

		return new Result(normalized, invalid, late, tumblingAggregates, slidingAggregates,
				tumblingAirQualityAggregates, slidingAirQualityAggregates, sensorSilenceAlerts);
	}

	private static String vehicleMetricKey(Measurement measurement) {
		return measurement.vehicleId() + "#" + measurement.metric();
	}

	private static AirQualityAggregateV1 toAirQualityAggregate(WindowAggregate agg,
			RiskScoreCalculator riskScoreCalculator) {
		BigDecimal riskScore = riskScoreCalculator.riskScore(agg.metric(), agg.avg());
		return new AirQualityAggregateV1(agg.vehicleId(), agg.windowStart(), agg.windowEnd(), agg.metric(), agg.min(),
				agg.max(), agg.avg(), agg.stddev(), agg.count(), riskScore, riskScoreCalculator.riskLevel(riskScore));
	}

	public static Duration dedupRetention(JobConfig config) {
		return Duration.ofMillis(config.allowedOutOfOrderness().toMillis() * 2);
	}
}
