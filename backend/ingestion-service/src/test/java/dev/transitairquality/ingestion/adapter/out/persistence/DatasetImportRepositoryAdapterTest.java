package dev.transitairquality.ingestion.adapter.out.persistence;

import dev.transitairquality.domain.enums.ImportStatus;
import dev.transitairquality.domain.model.DatasetImport;
import dev.transitairquality.domain.model.DatasetImportError;
import dev.transitairquality.ingestion.adapter.out.persistence.repo.SpringDataDatasetImportErrorRepository;
import dev.transitairquality.ingestion.adapter.out.persistence.repo.SpringDataDatasetImportRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@Import(DatasetImportRepositoryAdapter.class)
class DatasetImportRepositoryAdapterTest {

    @org.springframework.beans.factory.annotation.Autowired
    private DatasetImportRepositoryAdapter adapter;

    @org.springframework.beans.factory.annotation.Autowired
    private SpringDataDatasetImportRepository springDataRepository;

    @org.springframework.beans.factory.annotation.Autowired
    private SpringDataDatasetImportErrorRepository springDataErrorRepository;

    @Test
    void savesAndReloadsDatasetImportRoundTrip() {
        String importId = UUID.randomUUID().toString();
        DatasetImport toSave = DatasetImport.builder()
                .importId(importId)
                .importType("TELEMETRY")
                .status(ImportStatus.ACCEPTED)
                .checksumSha256("checksum-abc")
                .sourceFile("sample.csv")
                .uploadedBy("tester")
                .startedAt(Instant.parse("2024-01-01T00:00:00Z"))
                .build();

        DatasetImport saved = adapter.save(toSave);
        assertThat(saved.getImportId()).isEqualTo(importId);

        Optional<DatasetImport> reloaded = adapter.findByImportId(importId);
        assertThat(reloaded).isPresent();
        assertThat(reloaded.get().getImportType()).isEqualTo("TELEMETRY");
        assertThat(reloaded.get().getChecksumSha256()).isEqualTo("checksum-abc");

        Optional<DatasetImport> byChecksum = adapter.findByChecksumAndType("checksum-abc", "TELEMETRY");
        assertThat(byChecksum).isPresent();
        assertThat(byChecksum.get().getImportId()).isEqualTo(importId);

        assertThat(springDataRepository.count()).isEqualTo(1);
    }

    @Test
    void savesAndListsRowErrorsForAnImport() {
        String importId = UUID.randomUUID().toString();
        DatasetImport parent = adapter.save(DatasetImport.builder()
                .importId(importId)
                .importType("OCCUPANCY")
                .status(ImportStatus.PROCESSING)
                .checksumSha256("checksum-def")
                .sourceFile("occupancy.csv")
                .startedAt(Instant.now())
                .build());

        adapter.saveError(DatasetImportError.builder()
                .importId(parent.getImportId())
                .rowNumber(3)
                .field("BUS ID")
                .rawValue("")
                .errorCode("MISSING_VEHICLE_ID")
                .message("BUS ID is blank")
                .build());
        adapter.saveError(DatasetImportError.builder()
                .importId(parent.getImportId())
                .rowNumber(5)
                .field("PASSENGER RIDE CNT")
                .rawValue("abc")
                .errorCode("ROW_INVALID")
                .message("not a number")
                .build());

        List<DatasetImportError> errors = adapter.findErrors(importId, 0, 10);
        assertThat(errors).hasSize(2);
        assertThat(errors).extracting(DatasetImportError::getRowNumber).containsExactly(3L, 5L);
        assertThat(springDataErrorRepository.count()).isEqualTo(2);
    }
}
