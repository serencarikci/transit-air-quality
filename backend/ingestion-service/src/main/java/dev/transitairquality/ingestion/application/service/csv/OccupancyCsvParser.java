package dev.transitairquality.ingestion.application.service.csv;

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
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

public final class OccupancyCsvParser {

    public static final Set<String> REQUIRED_HEADERS = Set.of(
            "DATE TIME", "BUS ID", "STOP ID", "PASSENGER RIDE CNT",
            "MULTIPLIER", "BUS CAPACITY", "BOARDING CNT AT THIS STOP"
    );

    private static final DateTimeFormatter[] FORMATTERS = new DateTimeFormatter[] {
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"),
            DateTimeFormatter.ISO_LOCAL_DATE_TIME
    };

    private OccupancyCsvParser() {}

    public record ParsedRow(
            String eventId,
            String vehicleId,
            String stopId,
            Instant eventTime,
            Integer passengerRideCount,
            Integer boardingCount,
            Integer vehicleCapacity,
            Integer occupancyCount,
            BigDecimal occupancyRatio,
            BigDecimal multiplier,
            long rowNumber
    ) {}

    public record RowError(long rowNumber, String field, String rawValue, String code, String message) {}

    public static void parse(
            InputStream in,
            char delimiter,
            boolean failFast,
            Consumer<ParsedRow> onRow,
            Consumer<RowError> onError
    ) throws IOException {
        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setIgnoreEmptyLines(true)
                .setTrim(true)
                .setDelimiter(delimiter)
                .build();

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
        BigDecimal ratio = capacity <= 0
                ? BigDecimal.ZERO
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
        String eventId = UUID.nameUUIDFromBytes(
                (vehicleId + "|" + stopId + "|" + eventTime + "|" + ride).getBytes(StandardCharsets.UTF_8)
        ).toString();
        return new ParsedRow(eventId, vehicleId, stopId, eventTime, ride, boarding, capacity, occupancy, ratio, multiplier, rowNumber);
    }

    private static String req(CSVRecord r, String field) {
        String v = r.get(field);
        if (v == null || v.isBlank()) {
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
                // try next
            }
        }
        try {
            return Instant.parse(raw.trim());
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("unparseable DATE TIME: " + raw);
        }
    }
}
