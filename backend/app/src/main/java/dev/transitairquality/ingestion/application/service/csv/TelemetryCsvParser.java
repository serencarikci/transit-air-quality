package dev.transitairquality.ingestion.application.service.csv;

import java.util.HashMap;

import java.util.Collections;

import dev.transitairquality.domain.enums.MeasurementUnit;
import dev.transitairquality.domain.enums.MetricType;
import dev.transitairquality.domain.enums.SensorModel;
import dev.transitairquality.domain.valueobject.Anonymizer;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

public final class TelemetryCsvParser {

	public static final Set<String> REQUIRED_HEADERS = Collections
			.unmodifiableSet(new java.util.HashSet<>(Arrays.asList("vehicle_no", "plate", "bus_id", "template_id",
					"inventory_id", "sensor_id", "metric", "value", "ts", "created_at")));

	private TelemetryCsvParser() {
	}

	public static final class ParsedRow {
		private final String eventId;
		private final String vehicleId;
		private final String sensorId;
		private final SensorModel sensorModel;
		private final MetricType metric;
		private final BigDecimal value;
		private final MeasurementUnit unit;
		private final Instant eventTime;
		private final Instant ingestedAt;
		private final String anonymizedPlate;
		private final Map<String, Object> metadata;
		private final long rowNumber;

		public ParsedRow(String eventId, String vehicleId, String sensorId, SensorModel sensorModel, MetricType metric,
				BigDecimal value, MeasurementUnit unit, Instant eventTime, Instant ingestedAt, String anonymizedPlate,
				Map<String, Object> metadata, long rowNumber) {
			this.eventId = eventId;
			this.vehicleId = vehicleId;
			this.sensorId = sensorId;
			this.sensorModel = sensorModel;
			this.metric = metric;
			this.value = value;
			this.unit = unit;
			this.eventTime = eventTime;
			this.ingestedAt = ingestedAt;
			this.anonymizedPlate = anonymizedPlate;
			this.metadata = metadata;
			this.rowNumber = rowNumber;
		}

		public String eventId() {
			return eventId;
		}

		public String vehicleId() {
			return vehicleId;
		}

		public String sensorId() {
			return sensorId;
		}

		public SensorModel sensorModel() {
			return sensorModel;
		}

		public MetricType metric() {
			return metric;
		}

		public BigDecimal value() {
			return value;
		}

		public MeasurementUnit unit() {
			return unit;
		}

		public Instant eventTime() {
			return eventTime;
		}

		public Instant ingestedAt() {
			return ingestedAt;
		}

		public String anonymizedPlate() {
			return anonymizedPlate;
		}

		public Map<String, Object> metadata() {
			return metadata;
		}

		public long rowNumber() {
			return rowNumber;
		}
	}

	public static final class RowError {
		private final long rowNumber;
		private final String field;
		private final String rawValue;
		private final String code;
		private final String message;

		public RowError(long rowNumber, String field, String rawValue, String code, String message) {
			this.rowNumber = rowNumber;
			this.field = field;
			this.rawValue = rawValue;
			this.code = code;
			this.message = message;
		}

		public long rowNumber() {
			return rowNumber;
		}

		public String field() {
			return field;
		}

		public String rawValue() {
			return rawValue;
		}

		public String code() {
			return code;
		}

		public String message() {
			return message;
		}

		public long getRowNumber() {
			return rowNumber;
		}

		public String getField() {
			return field;
		}

		public String getRawValue() {
			return rawValue;
		}

		public String getCode() {
			return code;
		}

		public String getMessage() {
			return message;
		}
	}

	public static void parse(InputStream in, char delimiter, String salt, String sourceFile, boolean failFast,
			Consumer<ParsedRow> onRow, Consumer<RowError> onError) throws IOException {
		CSVFormat format = CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).setIgnoreEmptyLines(true)
				.setTrim(true).setDelimiter(delimiter).build();

		try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
				CSVParser parser = new CSVParser(reader, format)) {
			validateHeaders(parser.getHeaderMap().keySet());
			long rowNum = 1;
			for (CSVRecord record : parser) {
				rowNum++;
				try {
					onRow.accept(mapRow(record, salt, sourceFile, rowNum));
				} catch (IllegalArgumentException ex) {
					onError.accept(new RowError(rowNum, "row", record.toString(), "ROW_INVALID", ex.getMessage()));
					if (failFast) {
						throw ex;
					}
				}
			}
		}
	}

	private static void validateHeaders(Set<String> headers) {
		List<String> missing = new ArrayList<>();
		for (String required : REQUIRED_HEADERS) {
			if (!headers.contains(required)) {
				missing.add(required);
			}
		}
		if (!missing.isEmpty()) {
			throw new IllegalArgumentException("Missing CSV headers: " + missing);
		}
	}

	private static ParsedRow mapRow(CSVRecord r, String salt, String sourceFile, long rowNumber) {
		String sensorId = required(r, "sensor_id");
		String metricRaw = required(r, "metric");
		MetricType metric = parseMetric(metricRaw);
		BigDecimal value = new BigDecimal(required(r, "value"));
		Instant eventTime = parseEpoch(required(r, "ts"));
		Instant createdAt = parseEpoch(required(r, "created_at"));
		String vehicleId = firstNonBlank(r.get("bus_id"), r.get("vehicle_no"));
		String plate = r.get("plate");
		String anonymized = Anonymizer.anonymizeIdentifier(plate, salt);
		SensorModel model = inferModel(sensorId);
		MeasurementUnit unit = defaultUnit(metric);
		String eventId = UUID
				.nameUUIDFromBytes((vehicleId + "|" + sensorId + "|" + metric + "|" + eventTime + "|" + value)
						.getBytes(StandardCharsets.UTF_8))
				.toString();
		return new ParsedRow(eventId, vehicleId, sensorId, model, metric, value, unit, eventTime, createdAt, anonymized,
				metadata(r, sourceFile, anonymized), rowNumber);
	}

	private static String required(CSVRecord r, String field) {
		String v = r.get(field);
		if (v == null || v.trim().isEmpty()) {
			throw new IllegalArgumentException(field + " is blank");
		}
		return v.trim();
	}

	private static Instant parseEpoch(String raw) {
		try {
			long epoch = Long.parseLong(raw.trim());
			if (raw.trim().length() > 11) {
				return Instant.ofEpochMilli(epoch);
			}
			return Instant.ofEpochSecond(epoch);
		} catch (NumberFormatException ex) {
			throw new IllegalArgumentException("unparseable timestamp: " + raw);
		}
	}

	private static MetricType parseMetric(String raw) {
		String n = raw.trim().toUpperCase(Locale.ROOT).replace(".", "").replace("_", "");

		if (java.util.Objects.equals(String.valueOf(n), "CO2") || java.util.Objects.equals(String.valueOf(n), "CO₂")) {
			return MetricType.CO2;
		} else if (java.util.Objects.equals(String.valueOf(n), "PM25")
				|| java.util.Objects.equals(String.valueOf(n), "PM2.5")
				|| java.util.Objects.equals(String.valueOf(n), "PM2_5")) {
			return MetricType.PM25;
		} else if (java.util.Objects.equals(String.valueOf(n), "PM10")) {
			return MetricType.PM10;
		} else if (java.util.Objects.equals(String.valueOf(n), "CO")) {
			return MetricType.CO;
		} else if (java.util.Objects.equals(String.valueOf(n), "SO2")) {
			return MetricType.SO2;
		} else if (java.util.Objects.equals(String.valueOf(n), "O3")) {
			return MetricType.O3;
		} else if (java.util.Objects.equals(String.valueOf(n), "TEMPERATURE")
				|| java.util.Objects.equals(String.valueOf(n), "TEMP")) {
			return MetricType.TEMPERATURE;
		} else if (java.util.Objects.equals(String.valueOf(n), "HUMIDITY")
				|| java.util.Objects.equals(String.valueOf(n), "RH")) {
			return MetricType.HUMIDITY;
		} else if (java.util.Objects.equals(String.valueOf(n), "PRESSURE")) {
			return MetricType.PRESSURE;
		} else if (java.util.Objects.equals(String.valueOf(n), "VOC")
				|| java.util.Objects.equals(String.valueOf(n), "TVOC")) {
			return MetricType.VOC;
		} else if (java.util.Objects.equals(String.valueOf(n), "IAQ")) {
			return MetricType.IAQ;
		} else {
			return MetricType.UNKNOWN;
		}
	}

	private static SensorModel inferModel(String sensorId) {
		String s = sensorId.toLowerCase(Locale.ROOT);
		if (s.contains("bme680"))
			return SensorModel.BME680;
		if (s.contains("scd30"))
			return SensorModel.SCD30;
		if (s.contains("sgp40"))
			return SensorModel.SGP40;
		if (s.contains("ccs811"))
			return SensorModel.CCS811;
		if (s.contains("hondetec"))
			return SensorModel.HONDETEC;
		return SensorModel.UNKNOWN;
	}

	private static MeasurementUnit defaultUnit(MetricType metric) {
		if (metric == MetricType.CO2 || metric == MetricType.CO || metric == MetricType.SO2
				|| metric == MetricType.O3) {
			return MeasurementUnit.PPM;
		}
		if (metric == MetricType.PM25 || metric == MetricType.PM10) {
			return MeasurementUnit.UG_M3;
		}
		if (metric == MetricType.TEMPERATURE) {
			return MeasurementUnit.CELSIUS;
		}
		if (metric == MetricType.HUMIDITY) {
			return MeasurementUnit.PERCENT;
		}
		if (metric == MetricType.PRESSURE) {
			return MeasurementUnit.HPA;
		}
		if (metric == MetricType.VOC || metric == MetricType.IAQ) {
			return MeasurementUnit.INDEX;
		}
		return MeasurementUnit.UNKNOWN;
	}

	private static String firstNonBlank(String a, String b) {
		if (a != null && !a.trim().isEmpty())
			return a.trim();
		if (b != null && !b.trim().isEmpty())
			return b.trim();
		throw new IllegalArgumentException("vehicle id missing");
	}

	private static String nullToEmpty(String v) {
		return v == null ? "" : v;
	}

	private static Map<String, Object> metadata(CSVRecord r, String sourceFile, String anonymized) {
		Map<String, Object> map = new HashMap<String, Object>();
		map.put("template_id", nullToEmpty(r.get("template_id")));
		map.put("inventory_id", nullToEmpty(r.get("inventory_id")));
		map.put("source_file", sourceFile);
		map.put("anonymized_plate", anonymized);
		return map;
	}
}
