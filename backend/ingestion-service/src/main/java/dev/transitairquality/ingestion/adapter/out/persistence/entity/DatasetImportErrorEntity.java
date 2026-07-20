package dev.transitairquality.ingestion.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "dataset_import_errors")
public class DatasetImportErrorEntity {
    @Id
    private UUID id;
    @Column(name = "import_id", nullable = false)
    private UUID importPk;
    @Column(name = "row_number")
    private Long rowNumber;
    private String field;
    @Column(name = "raw_value")
    private String rawValue;
    @Column(name = "error_code", nullable = false)
    private String errorCode;
    @Column(nullable = false)
    private String message;
    @Column(name = "detected_at", nullable = false)
    private Instant detectedAt = Instant.now();
    @Column(name = "import_business_id")
    private String importBusinessId;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getImportPk() { return importPk; }
    public void setImportPk(UUID importPk) { this.importPk = importPk; }
    public Long getRowNumber() { return rowNumber; }
    public void setRowNumber(Long rowNumber) { this.rowNumber = rowNumber; }
    public String getField() { return field; }
    public void setField(String field) { this.field = field; }
    public String getRawValue() { return rawValue; }
    public void setRawValue(String rawValue) { this.rawValue = rawValue; }
    public String getErrorCode() { return errorCode; }
    public void setErrorCode(String errorCode) { this.errorCode = errorCode; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public Instant getDetectedAt() { return detectedAt; }
    public void setDetectedAt(Instant detectedAt) { this.detectedAt = detectedAt; }
    public String getImportBusinessId() { return importBusinessId; }
    public void setImportBusinessId(String importBusinessId) { this.importBusinessId = importBusinessId; }
}
