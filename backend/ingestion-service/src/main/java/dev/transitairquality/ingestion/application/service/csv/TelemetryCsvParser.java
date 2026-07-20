package dev.transitairquality.ingestion.application.service.csv;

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
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

public final class TelemetryCsvParser {

    public static final Set<String> REQUIRED_HEADERS = Set.of(
            "vehicle_no", "plate", "bus_id", "template_id", "inventory_id",
            "sensor_id", "metric", "value", "ts", "created_at"
    );

    private TelemetryCsvParser() {}

    public record ParsedRow(
            String eventId,
            String vehicleId,
            String sensorId,
            SensorModel sensorModel,
            MetricType metric,
            BigDecimal value,
            MeasurementUnit unit,
            Instant eventTime,
            Instant ingestedAt,
            String anonymizedPlate,
            Map<String, Object> metadata,
            long rowNumber
    ) {}

    public record RowError(long rowNumber, String field, String rawValue, String code, String message) {}

    public static void parse(
            InputStream in,
            char delimiter,
            String salt,
            String sourceFile,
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
        String eventId = UUID.nameUUIDFromBytes(
                (vehicleId + "|" + sensorId + "|" + metric + "|" + eventTime + "|" + value).getBytes(StandardCharsets.UTF_8)
        ).toString();
        return new ParsedRow(
                eventId,
                vehicleId,
                sensorId,
                model,
                metric,
                value,
                unit,
                eventTime,
                createdAt,
                anonymized,
                Map.of(
                        "template_id", nullToEmpty(r.get("template_id")),
                        "inventory_id", nullToEmpty(r.get("inventory_id")),
                        "source_file", sourceFile,
                        "anonymized_plate", anonymized
                ),
                rowNumber
        );
    }

    private static String required(CSVRecord r, String field) {
        String v = r.get(field);
        if (v == null || v.isBlank()) {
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
        return switch (n) {
            case "CO2", "CO₂" -> MetricType.CO2;
            case "PM25", "PM2.5", "PM2_5" -> MetricType.PM25;
            case "PM10" -> MetricType.PM10;
            case "CO" -> MetricType.CO;
            case "SO2" -> MetricType.SO2;
            case "O3" -> MetricType.O3;
            case "TEMPERATURE", "TEMP" -> MetricType.TEMPERATURE;
            case "HUMIDITY", "RH" -> MetricType.HUMIDITY;
            case "PRESSURE" -> MetricType.PRESSURE;
            case "VOC", "TVOC" -> MetricType.VOC;
            case "IAQ" -> MetricType.IAQ;
            default -> MetricType.UNKNOWN;
        };
    }

    private static SensorModel inferModel(String sensorId) {
        String s = sensorId.toLowerCase(Locale.ROOT);
        if (s.contains("bme680")) return SensorModel.BME680;
        if (s.contains("scd30")) return SensorModel.SCD30;
        if (s.contains("sgp40")) return SensorModel.SGP40;
        if (s.contains("ccs811")) return SensorModel.CCS811;
        if (s.contains("hondetec")) return SensorModel.HONDETEC;
        return SensorModel.UNKNOWN;
    }

    private static MeasurementUnit defaultUnit(MetricType metric) {
        return switch (metric) {
            case CO2, CO, SO2, O3 -> MeasurementUnit.PPM;
            case PM25, PM10 -> MeasurementUnit.UG_M3;
            case TEMPERATURE -> MeasurementUnit.CELSIUS;
            case HUMIDITY -> MeasurementUnit.PERCENT;
            case PRESSURE -> MeasurementUnit.HPA;
            case VOC, IAQ -> MeasurementUnit.INDEX;
            default -> MeasurementUnit.UNKNOWN;
        };
    }

    private static String firstNonBlank(String a, String b) {
        if (a != null && !a.isBlank()) return a.trim();
        if (b != null && !b.isBlank()) return b.trim();
        throw new IllegalArgumentException("vehicle id missing");
    }

    private static String nullToEmpty(String v) {
        return v == null ? "" : v;
    }
}
