package dev.transitairquality.ingestion.application.service;

import dev.transitairquality.domain.enums.ImportStatus;
import dev.transitairquality.domain.model.DatasetImport;
import dev.transitairquality.domain.model.DatasetImportError;
import dev.transitairquality.events.envelope.EventEnvelope;
import dev.transitairquality.ingestion.application.port.out.DatasetImportRepositoryPort;
import dev.transitairquality.ingestion.application.port.out.EventPublisherPort;
import dev.transitairquality.ingestion.application.port.out.ImportMetricsPort;
import dev.transitairquality.ingestion.config.ImportProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.task.SyncTaskExecutor;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import static org.assertj.core.api.Assertions.assertThat;

class ImportIdempotencyTest {

    private InMemoryImports repo;
    private ImportApplicationService service;

    @BeforeEach
    void setUp() {
        repo = new InMemoryImports();
        service = new ImportApplicationService(
                repo,
                new NoopPublisher(),
                new NoopMetrics(),
                new ImportProperties(1024 * 1024, 100, ',', true, "salt"),
                new SyncTaskExecutor()
        );
    }

    @Test
    void duplicateChecksumIsRejected() {
        String csv = """
                vehicle_no,plate,bus_id,template_id,inventory_id,sensor_id,metric,value,ts,created_at
                27006,PLATE1,27006,T1,I1,scd30-01,CO2,900,1660831980,1660831981
                """;
        byte[] bytes = csv.getBytes(StandardCharsets.UTF_8);
        DatasetImport first = service.importTelemetry("a.csv", "text/csv", bytes.length,
                new ByteArrayInputStream(bytes), "tester", false, ',');
        DatasetImport second = service.importTelemetry("a.csv", "text/csv", bytes.length,
                new ByteArrayInputStream(bytes), "tester", false, ',');
        assertThat(first.getStatus()).isIn(ImportStatus.ACCEPTED, ImportStatus.PROCESSING, ImportStatus.COMPLETED, ImportStatus.COMPLETED_WITH_ERRORS);
        assertThat(second.getStatus()).isEqualTo(ImportStatus.DUPLICATE_REJECTED);
    }

    static final class InMemoryImports implements DatasetImportRepositoryPort {
        private final ConcurrentHashMap<String, DatasetImport> byId = new ConcurrentHashMap<>();
        private final ConcurrentHashMap<String, DatasetImport> byChecksum = new ConcurrentHashMap<>();
        private final List<DatasetImportError> errors = new ArrayList<>();

        @Override
        public DatasetImport save(DatasetImport datasetImport) {
            byId.put(datasetImport.getImportId(), datasetImport);
            if (datasetImport.getChecksumSha256() != null) {
                byChecksum.put(datasetImport.getChecksumSha256() + "|" + datasetImport.getImportType(), datasetImport);
            }
            return datasetImport;
        }

        @Override
        public Optional<DatasetImport> findByImportId(String importId) {
            return Optional.ofNullable(byId.get(importId));
        }

        @Override
        public Optional<DatasetImport> findByChecksumAndType(String checksum, String importType) {
            return Optional.ofNullable(byChecksum.get(checksum + "|" + importType))
                    .filter(i -> i.getStatus() != ImportStatus.DUPLICATE_REJECTED);
        }

        @Override
        public List<DatasetImport> findAll(int page, int size) {
            return byId.values().stream().skip((long) page * size).limit(size).toList();
        }

        @Override
        public void saveError(DatasetImportError error) {
            errors.add(error);
        }

        @Override
        public List<DatasetImportError> findErrors(String importId, int page, int size) {
            return errors.stream().filter(e -> e.getImportId().equals(importId)).skip((long) page * size).limit(size).toList();
        }
    }

    static final class NoopPublisher implements EventPublisherPort {
        @Override
        public void publish(String topic, String partitionKey, EventEnvelope<?> envelope) {
            // no-op for unit test
        }
    }

    static final class NoopMetrics implements ImportMetricsPort {
        @Override public void recordRows(String importType, long rows) {}
        @Override public void recordErrors(String importType, long errors) {}
        @Override public void recordDuration(String importType, double seconds) {}
    }
}
