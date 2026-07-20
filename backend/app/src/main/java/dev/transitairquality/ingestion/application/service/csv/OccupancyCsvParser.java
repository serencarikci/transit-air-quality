package dev.transitairquality.ingestion.application.service.csv;

import java.util.Collections;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

public final class OccupancyCsvParser {

	public static final Set<String> REQUIRED_HEADERS = Collections
			.unmodifiableSet(new HashSet<>(Arrays.asList("DATE TIME", "BUS ID", "STOP ID", "PASSENGER RIDE CNT",
					"MULTIPLIER", "BUS CAPACITY", "BOARDING CNT AT THIS STOP")));

	private static final DateTimeFormatter[] FORMATTERS = new DateTimeFormatter[] {
			DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"), DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"),
			DateTimeFormatter.ISO_LOCAL_DATE_TIME };

	private OccupancyCsvParser() {
	}

	public static final class ParsedRow {
		private final String eventId;
		private final String vehicleId;
		private final String stopId;
		private final Instant eventTime;
		private final Integer passengerRideCount;
		private final Integer boardingCount;
		private final Integer vehicleCapacity;
		private final Integer occupancyCount;
		private final BigDecimal occupancyRatio;
		private final BigDecimal multiplier;
		private final long rowNumber;

		public ParsedRow(String eventId, String vehicleId, String stopId, Instant eventTime, Integer passengerRideCount,
				Integer boardingCount, Integer vehicleCapacity, Integer occupancyCount, BigDecimal occupancyRatio,
				BigDecimal multiplier, long rowNumber) {
			this.eventId = eventId;
			this.vehicleId = vehicleId;
			this.stopId = stopId;
			this.eventTime = eventTime;
			this.passengerRideCount = passengerRideCount;
			this.boardingCount = boardingCount;
			this.vehicleCapacity = vehicleCapacity;
			this.occupancyCount = occupancyCount;
			this.occupancyRatio = occupancyRatio;
			this.multiplier = multiplier;
			this.rowNumber = rowNumber;
		}

		public String eventId() {
			return eventId;
		}

		public String vehicleId() {
			return vehicleId;
		}

		public String stopId() {
			return stopId;
		}

		public Instant eventTime() {
			return eventTime;
		}

		public Integer passengerRideCount() {
			return passengerRideCount;
		}

		public Integer boardingCount() {
			return boardingCount;
		}

		public Integer vehicleCapacity() {
			return vehicleCapacity;
		}

		public Integer occupancyCount() {
			return occupancyCount;
		}

		public BigDecimal occupancyRatio() {
			return occupancyRatio;
		}

		public BigDecimal multiplier() {
			return multiplier;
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

	public static void parse(InputStream in, char delimiter, boolean failFast, Consumer<ParsedRow> onRow,
			Consumer<RowError> onError) throws IOException {
		CSVFormat format = CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).setIgnoreEmptyLines(true)
				.setTrim(true).setDelimiter(delimiter).build();

		try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
				CSVParser parser = new CSVParser(reader, format)) {
			List<String> missing = new ArrayList<>();
			for (String h : REQUIRED_HEADERS) {
				if (!parser.getHeaderMap().containsKey(h)) {
					missing.add(h);
				}
			}
			if (!missing.isEmpty()) {
				throw new IllegalArgumentException("Missing occupancy headers: " + missing);
			}
			long rowNum = 1;
			for (CSVRecord record : parser) {
				rowNum++;
				try {
					onRow.accept(map(record, rowNum));
				} catch (IllegalArgumentException ex) {
					onError.accept(new RowError(rowNum, "row", record.toString(), "ROW_INVALID", ex.getMessage()));
					if (failFast) {
						throw ex;
					}
				}
			}
		}
	}

	private static ParsedRow map(CSVRecord r, long rowNumber) {
		String vehicleId = req(r, "BUS ID");
		String stopId = req(r, "STOP ID");
		Instant eventTime = parseDateTime(req(r, "DATE TIME"));
		int ride = parseInt(req(r, "PASSENGER RIDE CNT"));
		int boarding = parseInt(req(r, "BOARDING CNT AT THIS STOP"));
		int capacity = parseInt(req(r, "BUS CAPACITY"));
		BigDecimal multiplier = new BigDecimal(req(r, "MULTIPLIER"));
		int occupancy = ride;
		BigDecimal ratio = capacity <= 0 ? BigDecimal.ZERO
				: BigDecimal.valueOf(occupancy).divide(BigDecimal.valueOf(capacity), 4, RoundingMode.HALF_UP);
		if (ratio.compareTo(BigDecimal.ZERO) < 0 || ratio.compareTo(BigDecimal.ONE) > 0) {
			throw new IllegalArgumentException("occupancyRatio out of range: " + ratio);
		}
		if (occupancy > capacity) {
			throw new IllegalArgumentException("occupancyCount > vehicleCapacity");
		}
		if (occupancy < 0 || boarding < 0) {
			throw new IllegalArgumentException("negative occupancy");
		}
		String eventId = UUID
				.nameUUIDFromBytes(
						(vehicleId + "|" + stopId + "|" + eventTime + "|" + ride).getBytes(StandardCharsets.UTF_8))
				.toString();
		return new ParsedRow(eventId, vehicleId, stopId, eventTime, ride, boarding, capacity, occupancy, ratio,
				multiplier, rowNumber);
	}

	private static String req(CSVRecord r, String field) {
		String v = r.get(field);
		if (v == null || v.trim().isEmpty()) {
			throw new IllegalArgumentException(field + " is blank");
		}
		return v.trim();
	}

	private static int parseInt(String raw) {
		return Integer.parseInt(raw.trim());
	}

	private static Instant parseDateTime(String raw) {
		for (DateTimeFormatter f : FORMATTERS) {
			try {
				return LocalDateTime.parse(raw.trim(), f).toInstant(ZoneOffset.UTC);
			} catch (DateTimeParseException ignored) {

			}
		}
		try {
			return Instant.parse(raw.trim());
		} catch (DateTimeParseException ex) {
			throw new IllegalArgumentException("unparseable DATE TIME: " + raw);
		}
	}
}
