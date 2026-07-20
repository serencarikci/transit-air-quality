package dev.transitairquality.ingestion.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "dataset_imports")
public class DatasetImportEntity {
    @Id
    private UUID id;
    @Column(name = "import_id", nullable = false, unique = true)
    private String importId;
    @Column(name = "import_type", nullable = false)
    private String importType;
    @Column(name = "original_filename", nullable = false)
    private String originalFilename;
    @Column(name = "checksum_sha256", nullable = false)
    private String checksumSha256;
    @Column(nullable = false)
    private String status;
    @Column(name = "total_rows", nullable = false)
    private long totalRows;
    @Column(name = "processed_rows", nullable = false)
    private long processedRows;
    @Column(name = "valid_rows", nullable = false)
    private long validRows;
    @Column(name = "invalid_rows", nullable = false)
    private long invalidRows;
    @Column(name = "duplicate_rows", nullable = false)
    private long duplicateRows;
    @Column(name = "started_at")
    private Instant startedAt;
    @Column(name = "completed_at")
    private Instant completedAt;
    @Column(name = "uploaded_by")
    private String uploadedBy;
    @Column(name = "correlation_id")
    private String correlationId;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getImportId() { return importId; }
    public void setImportId(String importId) { this.importId = importId; }
    public String getImportType() { return importType; }
    public void setImportType(String importType) { this.importType = importType; }
    public String getOriginalFilename() { return originalFilename; }
    public void setOriginalFilename(String originalFilename) { this.originalFilename = originalFilename; }
    public String getChecksumSha256() { return checksumSha256; }
    public void setChecksumSha256(String checksumSha256) { this.checksumSha256 = checksumSha256; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public long getTotalRows() { return totalRows; }
    public void setTotalRows(long totalRows) { this.totalRows = totalRows; }
    public long getProcessedRows() { return processedRows; }
    public void setProcessedRows(long processedRows) { this.processedRows = processedRows; }
    public long getValidRows() { return validRows; }
    public void setValidRows(long validRows) { this.validRows = validRows; }
    public long getInvalidRows() { return invalidRows; }
    public void setInvalidRows(long invalidRows) { this.invalidRows = invalidRows; }
    public long getDuplicateRows() { return duplicateRows; }
    public void setDuplicateRows(long duplicateRows) { this.duplicateRows = duplicateRows; }
    public Instant getStartedAt() { return startedAt; }
    public void setStartedAt(Instant startedAt) { this.startedAt = startedAt; }
    public Instant getCompletedAt() { return completedAt; }
    public void setCompletedAt(Instant completedAt) { this.completedAt = completedAt; }
    public String getUploadedBy() { return uploadedBy; }
    public void setUploadedBy(String uploadedBy) { this.uploadedBy = uploadedBy; }
    public String getCorrelationId() { return correlationId; }
    public void setCorrelationId(String correlationId) { this.correlationId = correlationId; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
