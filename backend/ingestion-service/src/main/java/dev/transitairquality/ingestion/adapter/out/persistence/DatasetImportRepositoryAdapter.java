package dev.transitairquality.ingestion.adapter.out.persistence;

import dev.transitairquality.domain.enums.ImportStatus;
import dev.transitairquality.domain.model.DatasetImport;
import dev.transitairquality.domain.model.DatasetImportError;
import dev.transitairquality.ingestion.adapter.out.persistence.entity.DatasetImportEntity;
import dev.transitairquality.ingestion.adapter.out.persistence.entity.DatasetImportErrorEntity;
import dev.transitairquality.ingestion.adapter.out.persistence.repo.SpringDataDatasetImportErrorRepository;
import dev.transitairquality.ingestion.adapter.out.persistence.repo.SpringDataDatasetImportRepository;
import dev.transitairquality.ingestion.application.port.out.DatasetImportRepositoryPort;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class DatasetImportRepositoryAdapter implements DatasetImportRepositoryPort {

    private final SpringDataDatasetImportRepository imports;
    private final SpringDataDatasetImportErrorRepository errors;

    public DatasetImportRepositoryAdapter(SpringDataDatasetImportRepository imports,
                                          SpringDataDatasetImportErrorRepository errors) {
        this.imports = imports;
        this.errors = errors;
    }

    @Override
    @Transactional
    public DatasetImport save(DatasetImport domain) {
        DatasetImportEntity entity = imports.findByImportId(domain.getImportId()).orElseGet(DatasetImportEntity::new);
        entity.setId(domain.getId());
        entity.setImportId(domain.getImportId());
        entity.setImportType(domain.getImportType());
        entity.setOriginalFilename(domain.getSourceFile() != null ? domain.getSourceFile() : "unknown");
        entity.setChecksumSha256(domain.getChecksumSha256() != null ? domain.getChecksumSha256() : "");
        entity.setStatus(domain.getStatus().name());
        entity.setTotalRows(domain.getTotalRows());
        entity.setProcessedRows(domain.getProcessedRows());
        entity.setValidRows(domain.getValidRows());
        entity.setInvalidRows(domain.getInvalidRows());
        entity.setDuplicateRows(domain.getDuplicateRows());
        entity.setStartedAt(domain.getStartedAt());
        entity.setCompletedAt(domain.getCompletedAt());
        entity.setUploadedBy(domain.getUploadedBy());
        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(java.time.Instant.now());
        }
        return toDomain(imports.save(entity));
    }

    @Override
    public Optional<DatasetImport> findByImportId(String importId) {
        return imports.findByImportId(importId).map(this::toDomain);
    }

    @Override
    public Optional<DatasetImport> findByChecksumAndType(String checksum, String importType) {
        return imports.findByChecksumSha256AndImportType(checksum, importType).map(this::toDomain);
    }

    @Override
    public List<DatasetImport> findAll(int page, int size) {
        return imports.findAllByOrderByCreatedAtDesc(PageRequest.of(page, size)).stream().map(this::toDomain).toList();
    }

    @Override
    @Transactional
    public void saveError(DatasetImportError error) {
        DatasetImportEntity parent = imports.findByImportId(error.getImportId())
                .orElseThrow(() -> new IllegalArgumentException("Unknown import " + error.getImportId()));
        DatasetImportErrorEntity entity = new DatasetImportErrorEntity();
        entity.setId(error.getId());
        entity.setImportPk(parent.getId());
        entity.setImportBusinessId(error.getImportId());
        entity.setRowNumber(error.getRowNumber());
        entity.setField(error.getField());
        entity.setRawValue(error.getRawValue());
        entity.setErrorCode(error.getErrorCode());
        entity.setMessage(error.getMessage());
        entity.setDetectedAt(error.getDetectedAt());
        errors.save(entity);
    }

    @Override
    public List<DatasetImportError> findErrors(String importId, int page, int size) {
        return errors.findByImportBusinessIdOrderByRowNumberAsc(importId, PageRequest.of(page, size)).stream()
                .map(e -> DatasetImportError.builder()
                        .id(e.getId())
                        .importId(importId)
                        .rowNumber(e.getRowNumber() == null ? 0L : e.getRowNumber())
                        .field(e.getField())
                        .rawValue(e.getRawValue())
                        .errorCode(e.getErrorCode())
                        .message(e.getMessage())
                        .detectedAt(e.getDetectedAt())
                        .build())
                .toList();
    }

    private DatasetImport toDomain(DatasetImportEntity e) {
        return DatasetImport.builder()
                .id(e.getId())
                .importId(e.getImportId())
                .importType(e.getImportType())
                .status(ImportStatus.valueOf(e.getStatus()))
                .totalRows(e.getTotalRows())
                .processedRows(e.getProcessedRows())
                .validRows(e.getValidRows())
                .invalidRows(e.getInvalidRows())
                .duplicateRows(e.getDuplicateRows())
                .startedAt(e.getStartedAt())
                .completedAt(e.getCompletedAt())
                .checksumSha256(e.getChecksumSha256())
                .sourceFile(e.getOriginalFilename())
                .uploadedBy(e.getUploadedBy())
                .build();
    }
}
