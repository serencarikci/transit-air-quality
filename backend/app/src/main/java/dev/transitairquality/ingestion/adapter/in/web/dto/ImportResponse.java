package dev.transitairquality.ingestion.adapter.in.web.dto;

import java.util.Objects;

import java.time.Instant;

public class ImportResponse {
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
	private final Long durationSeconds;
	private final String sourceFile;
	private final String checksumSha256;

	public ImportResponse(String importId, String importType, String status, long totalRows, long processedRows,
			long validRows, long invalidRows, long duplicateRows, Instant startedAt, Instant completedAt,
			Long durationSeconds, String sourceFile, String checksumSha256) {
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
		this.durationSeconds = durationSeconds;
		this.sourceFile = sourceFile;
		this.checksumSha256 = checksumSha256;
	}

	public String importId() {
		return importId;
	}

	public String getImportId() {
		return importId;
	}

	public String importType() {
		return importType;
	}

	public String getImportType() {
		return importType;
	}

	public String status() {
		return status;
	}

	public String getStatus() {
		return status;
	}

	public long totalRows() {
		return totalRows;
	}

	public long getTotalRows() {
		return totalRows;
	}

	public long processedRows() {
		return processedRows;
	}

	public long getProcessedRows() {
		return processedRows;
	}

	public long validRows() {
		return validRows;
	}

	public long getValidRows() {
		return validRows;
	}

	public long invalidRows() {
		return invalidRows;
	}

	public long getInvalidRows() {
		return invalidRows;
	}

	public long duplicateRows() {
		return duplicateRows;
	}

	public long getDuplicateRows() {
		return duplicateRows;
	}

	public Instant startedAt() {
		return startedAt;
	}

	public Instant getStartedAt() {
		return startedAt;
	}

	public Instant completedAt() {
		return completedAt;
	}

	public Instant getCompletedAt() {
		return completedAt;
	}

	public Long durationSeconds() {
		return durationSeconds;
	}

	public Long getDurationSeconds() {
		return durationSeconds;
	}

	public String sourceFile() {
		return sourceFile;
	}

	public String getSourceFile() {
		return sourceFile;
	}

	public String checksumSha256() {
		return checksumSha256;
	}

	public String getChecksumSha256() {
		return checksumSha256;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		ImportResponse other = (ImportResponse) o;
		return Objects.equals(this.importId, other.importId) && Objects.equals(this.importType, other.importType)
				&& Objects.equals(this.status, other.status) && this.totalRows == other.totalRows
				&& this.processedRows == other.processedRows && this.validRows == other.validRows
				&& this.invalidRows == other.invalidRows && this.duplicateRows == other.duplicateRows
				&& Objects.equals(this.startedAt, other.startedAt)
				&& Objects.equals(this.completedAt, other.completedAt)
				&& Objects.equals(this.durationSeconds, other.durationSeconds)
				&& Objects.equals(this.sourceFile, other.sourceFile)
				&& Objects.equals(this.checksumSha256, other.checksumSha256);
	}

	@Override
	public int hashCode() {
		return Objects.hash(importId, importType, status, totalRows, processedRows, validRows, invalidRows,
				duplicateRows, startedAt, completedAt, durationSeconds, sourceFile, checksumSha256);
	}

	@Override
	public String toString() {
		return "ImportResponse[" + "importId=" + importId + ", " + "importType=" + importType + ", " + "status="
				+ status + ", " + "totalRows=" + totalRows + ", " + "processedRows=" + processedRows + ", "
				+ "validRows=" + validRows + ", " + "invalidRows=" + invalidRows + ", " + "duplicateRows="
				+ duplicateRows + ", " + "startedAt=" + startedAt + ", " + "completedAt=" + completedAt + ", "
				+ "durationSeconds=" + durationSeconds + ", " + "sourceFile=" + sourceFile + ", " + "checksumSha256="
				+ checksumSha256 + "]";
	}
}
