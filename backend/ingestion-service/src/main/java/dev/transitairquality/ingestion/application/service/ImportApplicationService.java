package dev.transitairquality.ingestion.application.service;

import dev.transitairquality.domain.enums.ImportStatus;
import dev.transitairquality.domain.model.DatasetImport;
import dev.transitairquality.domain.model.DatasetImportError;
import dev.transitairquality.domain.valueobject.Anonymizer;
import dev.transitairquality.events.TopicNames;
import dev.transitairquality.events.envelope.EventEnvelope;
import dev.transitairquality.events.payload.v1.DatasetImportStatusChangedV1;
import dev.transitairquality.events.payload.v1.PassengerObservationReceivedV1;
import dev.transitairquality.events.payload.v1.SensorMeasurementReceivedV1;
import dev.transitairquality.ingestion.application.port.in.ImportOccupancyUseCase;
import dev.transitairquality.ingestion.application.port.in.ImportTelemetryUseCase;
import dev.transitairquality.ingestion.application.port.in.IngestPayloadUseCase;
import dev.transitairquality.ingestion.application.port.in.QueryImportsUseCase;
import dev.transitairquality.ingestion.application.port.out.DatasetImportRepositoryPort;
import dev.transitairquality.ingestion.application.port.out.EventPublisherPort;
import dev.transitairquality.ingestion.application.port.out.ImportMetricsPort;
import dev.transitairquality.ingestion.application.service.csv.OccupancyCsvParser;
import dev.transitairquality.ingestion.application.service.csv.TelemetryCsvParser;
import dev.transitairquality.ingestion.config.ImportProperties;
import dev.transitairquality.ingestion.domain.ImportException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ImportApplicationService implements ImportTelemetryUseCase, ImportOccupancyUseCase,
        IngestPayloadUseCase, QueryImportsUseCase {

    private static final Logger log = LoggerFactory.getLogger(ImportApplicationService.class);

    private final DatasetImportRepositoryPort imports;
    private final EventPublisherPort events;
    private final ImportMetricsPort metrics;
    private final ImportProperties properties;
    private final TaskExecutor importExecutor;

    public ImportApplicationService(
            DatasetImportRepositoryPort imports,
            EventPublisherPort events,
            ImportMetricsPort metrics,
            ImportProperties properties,
            @Qualifier("importExecutor") TaskExecutor importExecutor) {
        this.imports = imports;
        this.events = events;
        this.metrics = metrics;
        this.properties = properties;
        this.importExecutor = importExecutor;
    }

    @Override
    @Transactional
    public DatasetImport importTelemetry(String filename, String contentType, long sizeBytes, InputStream content,
                                         String uploadedBy, boolean failFast, char delimiter) {
        byte[] bytes = readBounded(content, sizeBytes);
        validateUpload(filename, contentType, bytes.length);
        String checksum = Anonymizer.checksumSha256(bytes);
        Optional<DatasetImport> existing = imports.findByChecksumAndType(checksum, "TELEMETRY");
        if (existing.isPresent()) {
            DatasetImport dup = DatasetImport.builder()
                    .id(existing.get().getId())
                    .importId(existing.get().getImportId())
                    .importType("TELEMETRY")
                    .status(ImportStatus.DUPLICATE_REJECTED)
                    .checksumSha256(checksum)
                    .sourceFile(filename)
                    .uploadedBy(uploadedBy)
                    .startedAt(Instant.now())
                    .completedAt(Instant.now())
                    .build();
            return imports.save(dup);
        }

        String importId = UUID.randomUUID().toString();
        DatasetImport accepted = DatasetImport.builder()
                .importId(importId)
                .importType("TELEMETRY")
                .status(ImportStatus.ACCEPTED)
                .checksumSha256(checksum)
                .sourceFile(filename)
                .uploadedBy(uploadedBy)
                .startedAt(Instant.now())
                .build();
        DatasetImport saved = imports.save(accepted);
        publishStatus(saved, UUID.randomUUID());

        final boolean fail = failFast;
        final char delim = delimiter == 0 ? properties.delimiter() : delimiter;
        importExecutor.execute(() -> processTelemetry(saved.getImportId(), bytes, filename, fail, delim));
        return saved;
    }

    @Override
    @Transactional
    public DatasetImport importOccupancy(String filename, String contentType, long sizeBytes, InputStream content,
                                         String uploadedBy, boolean failFast, char delimiter) {
        byte[] bytes = readBounded(content, sizeBytes);
        validateUpload(filename, contentType, bytes.length);
        String checksum = Anonymizer.checksumSha256(bytes);
        Optional<DatasetImport> existing = imports.findByChecksumAndType(checksum, "OCCUPANCY");
        if (existing.isPresent()) {
            return imports.save(DatasetImport.builder()
                    .id(existing.get().getId())
                    .importId(existing.get().getImportId())
                    .importType("OCCUPANCY")
                    .status(ImportStatus.DUPLICATE_REJECTED)
                    .checksumSha256(checksum)
                    .sourceFile(filename)
                    .uploadedBy(uploadedBy)
                    .startedAt(Instant.now())
                    .completedAt(Instant.now())
                    .build());
        }
        String importId = UUID.randomUUID().toString();
        DatasetImport saved = imports.save(DatasetImport.builder()
                .importId(importId)
                .importType("OCCUPANCY")
                .status(ImportStatus.ACCEPTED)
                .checksumSha256(checksum)
                .sourceFile(filename)
                .uploadedBy(uploadedBy)
                .startedAt(Instant.now())
                .build());
        publishStatus(saved, UUID.randomUUID());
        final boolean fail = failFast;
        final char delim = delimiter == 0 ? properties.delimiter() : delimiter;
        importExecutor.execute(() -> processOccupancy(saved.getImportId(), bytes, filename, fail, delim));
        return saved;
    }

    private void processTelemetry(String importId, byte[] bytes, String filename, boolean failFast, char delimiter) {
        Instant started = Instant.now();
        AtomicLong total = new AtomicLong();
        AtomicLong valid = new AtomicLong();
        AtomicLong invalid = new AtomicLong();
        UUID correlationId = UUID.randomUUID();
        updateStatus(importId, ImportStatus.PROCESSING, total.get(), valid.get(), invalid.get(), 0, null);
        try {
            TelemetryCsvParser.parse(new ByteArrayInputStream(bytes), delimiter, properties.anonymizationSalt(),
                    filename, failFast,
                    row -> {
                        total.incrementAndGet();
                        if (row.metric() == dev.transitairquality.domain.enums.MetricType.UNKNOWN) {
                            invalid.incrementAndGet();
                            imports.saveError(DatasetImportError.builder()
                                    .importId(importId)
                                    .rowNumber(row.rowNumber())
                                    .field("metric")
                                    .rawValue(String.valueOf(row.metric()))
                                    .errorCode("UNKNOWN_METRIC")
                                    .message("Unknown metric")
                                    .detectedAt(Instant.now())
                                    .build());
                            return;
                        }
                        if (isFuture(row.eventTime())) {
                            invalid.incrementAndGet();
                            imports.saveError(DatasetImportError.builder()
                                    .importId(importId)
                                    .rowNumber(row.rowNumber())
                                    .field("ts")
                                    .rawValue(row.eventTime().toString())
                                    .errorCode("FUTURE_TIMESTAMP")
                                    .message("Event timestamp is in the future")
                                    .detectedAt(Instant.now())
                                    .build());
                            return;
                        }
                        if ((row.metric() == dev.transitairquality.domain.enums.MetricType.PM25
                                || row.metric() == dev.transitairquality.domain.enums.MetricType.PM10
                                || row.metric() == dev.transitairquality.domain.enums.MetricType.CO2)
                                && row.value().signum() < 0) {
                            invalid.incrementAndGet();
                            imports.saveError(DatasetImportError.builder()
                                    .importId(importId)
                                    .rowNumber(row.rowNumber())
                                    .field("value")
                                    .rawValue(row.value().toPlainString())
                                    .errorCode("NEGATIVE_VALUE")
                                    .message("Negative measurement value")
                                    .detectedAt(Instant.now())
                                    .build());
                            return;
                        }
                        SensorMeasurementReceivedV1 payload = new SensorMeasurementReceivedV1(
                                row.eventId(), row.vehicleId(), row.sensorId(), row.sensorModel().name(),
                                row.metric().name(), row.value(), row.unit().name(), row.eventTime(),
                                Instant.now(), null, null, filename, row.metadata());
                        EventEnvelope<SensorMeasurementReceivedV1> envelope = EventEnvelope.of(
                                "SensorMeasurementReceived", row.eventTime(), correlationId, null, "csv-import", payload);
                        events.publish(TopicNames.TELEMETRY_RAW_V1, row.vehicleId(), envelope);
                        valid.incrementAndGet();
                    },
                    err -> {
                        invalid.incrementAndGet();
                        imports.saveError(DatasetImportError.builder()
                                .importId(importId)
                                .rowNumber(err.rowNumber())
                                .field(err.field())
                                .rawValue(err.rawValue())
                                .errorCode(err.code())
                                .message(err.message())
                                .detectedAt(Instant.now())
                                .build());
                    });
            ImportStatus status = invalid.get() > 0 ? ImportStatus.COMPLETED_WITH_ERRORS : ImportStatus.COMPLETED;
            DatasetImport done = updateStatus(importId, status, total.get(), valid.get(), invalid.get(), 0, Instant.now());
            publishStatus(done, correlationId);
            metrics.recordRows("TELEMETRY", total.get());
            metrics.recordErrors("TELEMETRY", invalid.get());
            metrics.recordDuration("TELEMETRY", Duration.between(started, Instant.now()).toMillis() / 1000.0);
        } catch (Exception ex) {
            log.error("Telemetry import failed importId={}", importId, ex);
            DatasetImport failed = updateStatus(importId, ImportStatus.FAILED, total.get(), valid.get(), invalid.get(), 0, Instant.now());
            publishStatus(failed, correlationId);
        }
    }

    private void processOccupancy(String importId, byte[] bytes, String filename, boolean failFast, char delimiter) {
        Instant started = Instant.now();
        AtomicLong total = new AtomicLong();
        AtomicLong valid = new AtomicLong();
        AtomicLong invalid = new AtomicLong();
        UUID correlationId = UUID.randomUUID();
        updateStatus(importId, ImportStatus.PROCESSING, 0, 0, 0, 0, null);
        try {
            OccupancyCsvParser.parse(new ByteArrayInputStream(bytes), delimiter, failFast,
                    row -> {
                        total.incrementAndGet();
                        PassengerObservationReceivedV1 payload = new PassengerObservationReceivedV1(
                                row.vehicleId(), row.stopId(), null, row.eventTime(),
                                row.passengerRideCount(), row.boardingCount(), null, row.vehicleCapacity(),
                                row.occupancyCount(), row.occupancyRatio(), row.multiplier(), filename);
                        events.publish(TopicNames.PASSENGER_RAW_V1, row.vehicleId(),
                                EventEnvelope.of("PassengerObservationReceived", row.eventTime(), correlationId, null, "csv-import", payload));
                        valid.incrementAndGet();
                    },
                    err -> {
                        invalid.incrementAndGet();
                        imports.saveError(DatasetImportError.builder()
                                .importId(importId)
                                .rowNumber(err.rowNumber())
                                .field(err.field())
                                .rawValue(err.rawValue())
                                .errorCode(err.code())
                                .message(err.message())
                                .detectedAt(Instant.now())
                                .build());
                    });
            ImportStatus status = invalid.get() > 0 ? ImportStatus.COMPLETED_WITH_ERRORS : ImportStatus.COMPLETED;
            DatasetImport done = updateStatus(importId, status, total.get(), valid.get(), invalid.get(), 0, Instant.now());
            publishStatus(done, correlationId);
            metrics.recordRows("OCCUPANCY", total.get());
            metrics.recordErrors("OCCUPANCY", invalid.get());
            metrics.recordDuration("OCCUPANCY", Duration.between(started, Instant.now()).toMillis() / 1000.0);
        } catch (Exception ex) {
            log.error("Occupancy import failed importId={}", importId, ex);
            publishStatus(updateStatus(importId, ImportStatus.FAILED, total.get(), valid.get(), invalid.get(), 0, Instant.now()), correlationId);
        }
    }

    @Override
    public UUID ingestIndoor(Map<String, Object> payload, String correlationId) {
        return publishPayload(payload, correlationId, true);
    }

    @Override
    public UUID ingestOutdoor(Map<String, Object> payload, String correlationId) {
        return publishPayload(payload, correlationId, false);
    }

    @SuppressWarnings("unchecked")
    private UUID publishPayload(Map<String, Object> payload, String correlationId, boolean indoor) {
        String vehicleId = stringVal(payload.get("vehicleId"));
        String sensorId = stringVal(payload.get("sensorId"));
        String sensorModel = stringVal(payload.get("sensorModel")).toUpperCase(Locale.ROOT);
        Instant eventTime = Instant.parse(stringVal(payload.get("eventTime")));
        Map<String, Object> measurements = (Map<String, Object>) payload.get("measurements");
        if (measurements == null || measurements.isEmpty()) {
            throw new ImportException("https://transitairquality.dev/problems/invalid-payload", "measurements required", 400);
        }
        UUID corr = correlationId == null || correlationId.isBlank() ? UUID.randomUUID() : UUID.fromString(correlationId);
        UUID last = null;
        for (Map.Entry<String, Object> entry : measurements.entrySet()) {
            String metricKey = entry.getKey();
            BigDecimal value = new BigDecimal(String.valueOf(entry.getValue()));
            String metric = normalizeMetric(metricKey);
            String eventId = UUID.randomUUID().toString();
            SensorMeasurementReceivedV1 body = new SensorMeasurementReceivedV1(
                    eventId, vehicleId, sensorId, sensorModel, metric, value,
                    unitFor(metric), eventTime, Instant.now(), null, null,
                    indoor ? "indoor-payload" : "outdoor-payload",
                    Map.of("payloadType", indoor ? "indoor" : "outdoor"));
            events.publish(TopicNames.TELEMETRY_RAW_V1, vehicleId,
                    EventEnvelope.of("SensorMeasurementReceived", eventTime, corr, null,
                            indoor ? "indoor-payload" : "outdoor-payload", body));
            last = UUID.fromString(eventId);
        }
        return last;
    }

    private static String normalizeMetric(String key) {
        String k = key.toLowerCase(Locale.ROOT).replace(" ", "").replace("_", "").replace(".", "");
        return switch (k) {
            case "co2" -> "CO2";
            case "pm25", "pm2.5" -> "PM25";
            case "pm10" -> "PM10";
            case "co" -> "CO";
            case "so2" -> "SO2";
            case "o3" -> "O3";
            case "temperature", "temp" -> "TEMPERATURE";
            case "humidity", "rh" -> "HUMIDITY";
            case "pressure" -> "PRESSURE";
            case "voc", "tvoc" -> "VOC";
            default -> key.toUpperCase(Locale.ROOT);
        };
    }

    private static String unitFor(String metric) {
        return switch (metric) {
            case "CO2", "CO", "SO2", "O3" -> "PPM";
            case "PM25", "PM10" -> "UG_M3";
            case "TEMPERATURE" -> "CELSIUS";
            case "HUMIDITY" -> "PERCENT";
            default -> "UNKNOWN";
        };
    }

    @Override
    public List<DatasetImport> list(int page, int size) {
        return imports.findAll(page, Math.min(size, 100));
    }

    @Override
    public Optional<DatasetImport> findByImportId(String importId) {
        return imports.findByImportId(importId);
    }

    @Override
    public List<DatasetImportError> errors(String importId, int page, int size) {
        return imports.findErrors(importId, page, Math.min(size, 200));
    }

    private DatasetImport updateStatus(String importId, ImportStatus status, long total, long valid, long invalid,
                                       long duplicate, Instant completedAt) {
        DatasetImport current = imports.findByImportId(importId)
                .orElseThrow(() -> new ImportException("https://transitairquality.dev/problems/import-not-found", "Import not found", 404));
        return imports.save(DatasetImport.builder()
                .id(current.getId())
                .importId(current.getImportId())
                .importType(current.getImportType())
                .status(status)
                .totalRows(total)
                .processedRows(valid + invalid)
                .validRows(valid)
                .invalidRows(invalid)
                .duplicateRows(duplicate)
                .startedAt(current.getStartedAt())
                .completedAt(completedAt)
                .checksumSha256(current.getChecksumSha256())
                .sourceFile(current.getSourceFile())
                .uploadedBy(current.getUploadedBy())
                .build());
    }

    private void publishStatus(DatasetImport imp, UUID correlationId) {
        DatasetImportStatusChangedV1 payload = new DatasetImportStatusChangedV1(
                imp.getImportId(), imp.getImportType(), imp.getStatus().name(),
                imp.getTotalRows(), imp.getProcessedRows(), imp.getValidRows(),
                imp.getInvalidRows(), imp.getDuplicateRows(),
                imp.getStartedAt(), imp.getCompletedAt(), imp.getChecksumSha256());
        events.publish(TopicNames.IMPORT_STATUS_V1, imp.getImportId(),
                EventEnvelope.of("DatasetImportStatusChanged",
                        imp.getStartedAt() != null ? imp.getStartedAt() : Instant.now(),
                        correlationId, null, "ingestion-service", payload));
    }

    private void validateUpload(String filename, String contentType, long size) {
        if (filename == null || filename.isBlank()) {
            throw new ImportException("https://transitairquality.dev/problems/invalid-upload", "filename required", 400);
        }
        if (size > properties.maxFileSizeBytes()) {
            throw new ImportException("https://transitairquality.dev/problems/file-too-large",
                    "File exceeds maximum size of " + properties.maxFileSizeBytes() + " bytes", 413);
        }
        if (contentType != null && !contentType.isBlank()) {
            String ct = contentType.toLowerCase(Locale.ROOT);
            if (!(ct.contains("csv") || ct.contains("text") || ct.contains("octet-stream"))) {
                throw new ImportException("https://transitairquality.dev/problems/invalid-mime",
                        "Unsupported content type: " + contentType, 415);
            }
        }
    }

    private byte[] readBounded(InputStream content, long declaredSize) {
        try {
            byte[] bytes = content.readAllBytes();
            if (bytes.length > properties.maxFileSizeBytes()) {
                throw new ImportException("https://transitairquality.dev/problems/file-too-large", "File too large", 413);
            }
            return bytes;
        } catch (IOException ex) {
            throw new ImportException("https://transitairquality.dev/problems/read-failed", "Failed to read upload", 400);
        }
    }

    private static boolean isFuture(Instant eventTime) {
        return eventTime.isAfter(Instant.now().plusSeconds(300));
    }

    private static String stringVal(Object o) {
        if (o == null) {
            throw new ImportException("https://transitairquality.dev/problems/invalid-payload", "required field missing", 400);
        }
        return o.toString();
    }
}
