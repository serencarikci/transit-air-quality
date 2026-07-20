package dev.transitairquality.events.payload.v1;

import java.util.Objects;
import java.time.Instant;

public class DatasetImportStatusChangedV1 {
  private final String importId;
  private final String importType;
  private final String status;
  private final long totalRows;
  private final long processedRows;
  private final long validRows;
  private final long invalidRows;
  private final long duplicateRows;
  private final Instant startedAt;
  private final Instant completedAt;
  private final String checksumSha256;

  public DatasetImportStatusChangedV1(String importId, String importType, String status, long totalRows, long processedRows, long validRows, long invalidRows, long duplicateRows, Instant startedAt, Instant completedAt, String checksumSha256) {
    this.importId = importId;
    this.importType = importType;
    this.status = status;
    this.totalRows = totalRows;
    this.processedRows = processedRows;
    this.validRows = validRows;
    this.invalidRows = invalidRows;
    this.duplicateRows = duplicateRows;
    this.startedAt = startedAt;
    this.completedAt = completedAt;
    this.checksumSha256 = checksumSha256;
  }

  public String getImportId() {
    return importId;
  }

  public String importId() {
    return importId;
  }

  public String getImportType() {
    return importType;
  }

  public String importType() {
    return importType;
  }

  public String getStatus() {
    return status;
  }

  public String status() {
    return status;
  }

  public long getTotalRows() {
    return totalRows;
  }

  public long totalRows() {
    return totalRows;
  }

  public long getProcessedRows() {
    return processedRows;
  }

  public long processedRows() {
    return processedRows;
  }

  public long getValidRows() {
    return validRows;
  }

  public long validRows() {
    return validRows;
  }

  public long getInvalidRows() {
    return invalidRows;
  }

  public long invalidRows() {
    return invalidRows;
  }

  public long getDuplicateRows() {
    return duplicateRows;
  }

  public long duplicateRows() {
    return duplicateRows;
  }

  public Instant getStartedAt() {
    return startedAt;
  }

  public Instant startedAt() {
    return startedAt;
  }

  public Instant getCompletedAt() {
    return completedAt;
  }

  public Instant completedAt() {
    return completedAt;
  }

  public String getChecksumSha256() {
    return checksumSha256;
  }

  public String checksumSha256() {
    return checksumSha256;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    DatasetImportStatusChangedV1 other = (DatasetImportStatusChangedV1) o;
    return Objects.equals(this.importId, other.importId) &&
        Objects.equals(this.importType, other.importType) &&
        Objects.equals(this.status, other.status) &&
        Objects.equals(this.totalRows, other.totalRows) &&
        Objects.equals(this.processedRows, other.processedRows) &&
        Objects.equals(this.validRows, other.validRows) &&
        Objects.equals(this.invalidRows, other.invalidRows) &&
        Objects.equals(this.duplicateRows, other.duplicateRows) &&
        Objects.equals(this.startedAt, other.startedAt) &&
        Objects.equals(this.completedAt, other.completedAt) &&
        Objects.equals(this.checksumSha256, other.checksumSha256);
  }

  @Override
  public int hashCode() {
    return Objects.hash(importId, importType, status, totalRows, processedRows, validRows, invalidRows, duplicateRows, startedAt, completedAt, checksumSha256);
  }

  @Override
  public String toString() {
    return "DatasetImportStatusChangedV1[importId=" + importId + ", importType=" + importType + ", status=" + status + ", totalRows=" + totalRows + ", processedRows=" + processedRows + ", validRows=" + validRows + ", invalidRows=" + invalidRows + ", duplicateRows=" + duplicateRows + ", startedAt=" + startedAt + ", completedAt=" + completedAt + ", checksumSha256=" + checksumSha256 + "]";
  }
}
