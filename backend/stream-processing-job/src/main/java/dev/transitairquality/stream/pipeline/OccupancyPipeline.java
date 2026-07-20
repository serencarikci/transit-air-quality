package dev.transitairquality.stream.pipeline;

import dev.transitairquality.events.payload.v1.AlertCreatedV1;
import dev.transitairquality.events.payload.v1.DataQualityIssueRaisedV1;
import dev.transitairquality.events.payload.v1.OccupancyAggregateV1;
import dev.transitairquality.stream.config.JobConfig;
import dev.transitairquality.stream.function.OccupancyAggregateFunction;
import dev.transitairquality.stream.function.OccupancyAlertFunction;
import dev.transitairquality.stream.function.ValidatePassengerFunction;
import dev.transitairquality.stream.model.PassengerRecord;
import org.apache.flink.api.common.eventtime.WatermarkStrategy;
import org.apache.flink.streaming.api.datastream.DataStream;
import org.apache.flink.streaming.api.datastream.SingleOutputStreamOperator;
import org.apache.flink.streaming.api.windowing.assigners.TumblingEventTimeWindows;
import org.apache.flink.streaming.api.windowing.time.Time;

public final class OccupancyPipeline {

	private OccupancyPipeline() {
	}

	public static final class Result {
		private final DataStream<PassengerRecord> validated;
		private final DataStream<DataQualityIssueRaisedV1> invalid;
		private final DataStream<AlertCreatedV1> occupancyAlerts;
		private final DataStream<OccupancyAggregateV1> occupancyAggregates;

		public Result(DataStream<PassengerRecord> validated, DataStream<DataQualityIssueRaisedV1> invalid,
				DataStream<AlertCreatedV1> occupancyAlerts, DataStream<OccupancyAggregateV1> occupancyAggregates) {
			this.validated = validated;
			this.invalid = invalid;
			this.occupancyAlerts = occupancyAlerts;
			this.occupancyAggregates = occupancyAggregates;
		}

		public DataStream<PassengerRecord> validated() {
			return validated;
		}

		public DataStream<DataQualityIssueRaisedV1> invalid() {
			return invalid;
		}

		public DataStream<AlertCreatedV1> occupancyAlerts() {
			return occupancyAlerts;
		}

		public DataStream<OccupancyAggregateV1> occupancyAggregates() {
			return occupancyAggregates;
		}
	}

	public static Result build(DataStream<String> rawPassenger, JobConfig config) {
		SingleOutputStreamOperator<PassengerRecord> parsed = rawPassenger.process(new ValidatePassengerFunction())
				.name("validate-passenger").uid("validate-passenger");
		DataStream<DataQualityIssueRaisedV1> invalid = parsed.getSideOutput(ValidatePassengerFunction.INVALID_TAG);

		DataStream<PassengerRecord> withWatermarks = parsed.assignTimestampsAndWatermarks(
				WatermarkStrategy.<PassengerRecord>forBoundedOutOfOrderness(config.allowedOutOfOrderness())
						.withTimestampAssigner((p, recordTimestamp) -> p.eventTime().toEpochMilli()));

		DataStream<AlertCreatedV1> occupancyAlerts = withWatermarks.flatMap(new OccupancyAlertFunction(config))
				.name("occupancy-alert").uid("occupancy-alert");

		DataStream<OccupancyAggregateV1> occupancyAggregates = OccupancyAggregateFunction
				.attach(withWatermarks.keyBy(PassengerRecord::vehicleId).window(
						TumblingEventTimeWindows.of(Time.milliseconds(config.oneMinuteWindow().toMillis()))), config)
				.name("occupancy-1m-aggregate").uid("occupancy-1m-aggregate");

		return new Result(withWatermarks, invalid, occupancyAlerts, occupancyAggregates);
	}
}
