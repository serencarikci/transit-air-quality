package dev.transitairquality.domain.model;

import dev.transitairquality.domain.enums.ImportStatus;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class DatasetImport {

    private final UUID id;
    private final String importId;
    private final String importType;
    private final ImportStatus status;
    private final long totalRows;
    private final long processedRows;
    private final long validRows;
    private final long invalidRows;
    private final long duplicateRows;
    private final Instant startedAt;
    private final Instant completedAt;
    private final String checksumSha256;
    private final String sourceFile;
    private final String uploadedBy;

    private DatasetImport(Builder builder) {
        Objects.requireNonNull(builder.importId, "importId");
        Objects.requireNonNull(builder.importType, "importType");
        if (builder.importId.trim().isEmpty()) {
            throw new IllegalArgumentException("importId must not be blank");
        }
        this.id = builder.id != null ? builder.id : UUID.randomUUID();
        this.importId = builder.importId.trim();
        this.importType = builder.importType;
        this.status = builder.status != null ? builder.status : ImportStatus.ACCEPTED;
        this.totalRows = builder.totalRows;
        this.processedRows = builder.processedRows;
        this.validRows = builder.validRows;
        this.invalidRows = builder.invalidRows;
        this.duplicateRows = builder.duplicateRows;
        this.startedAt = builder.startedAt;
        this.completedAt = builder.completedAt;
        this.checksumSha256 = builder.checksumSha256;
        this.sourceFile = builder.sourceFile;
        this.uploadedBy = builder.uploadedBy;
    }

    public static Builder builder() {
        return new Builder();
    }

    public Duration getDuration() {
        if (startedAt == null || completedAt == null) {
            return null;
        }
        return Duration.between(startedAt, completedAt);
    }

    public UUID getId() {
        return id;
    }

    public String getImportId() {
        return importId;
    }

    public String getImportType() {
        return importType;
    }

    public ImportStatus getStatus() {
        return status;
    }

    public long getTotalRows() {
        return totalRows;
    }

    public long getProcessedRows() {
        return processedRows;
    }

    public long getValidRows() {
        return validRows;
    }

    public long getInvalidRows() {
        return invalidRows;
    }

    public long getDuplicateRows() {
        return duplicateRows;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public String getChecksumSha256() {
        return checksumSha256;
    }

    public String getSourceFile() {
        return sourceFile;
    }

    public String getUploadedBy() {
        return uploadedBy;
    }

    public static final class Builder {
        private UUID id;
        private String importId;
        private String importType;
        private ImportStatus status;
        private long totalRows;
        private long processedRows;
        private long validRows;
        private long invalidRows;
        private long duplicateRows;
        private Instant startedAt;
        private Instant completedAt;
        private String checksumSha256;
        private String sourceFile;
        private String uploadedBy;

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public Builder importId(String importId) {
            this.importId = importId;
            return this;
        }

        public Builder importType(String importType) {
            this.importType = importType;
            return this;
        }

        public Builder status(ImportStatus status) {
            this.status = status;
            return this;
        }

        public Builder totalRows(long totalRows) {
            this.totalRows = totalRows;
            return this;
        }

        public Builder processedRows(long processedRows) {
            this.processedRows = processedRows;
            return this;
        }

        public Builder validRows(long validRows) {
            this.validRows = validRows;
            return this;
        }

        public Builder invalidRows(long invalidRows) {
            this.invalidRows = invalidRows;
            return this;
        }

        public Builder duplicateRows(long duplicateRows) {
            this.duplicateRows = duplicateRows;
            return this;
        }

        public Builder startedAt(Instant startedAt) {
            this.startedAt = startedAt;
            return this;
        }

        public Builder completedAt(Instant completedAt) {
            this.completedAt = completedAt;
            return this;
        }

        public Builder checksumSha256(String checksumSha256) {
            this.checksumSha256 = checksumSha256;
            return this;
        }

        public Builder sourceFile(String sourceFile) {
            this.sourceFile = sourceFile;
            return this;
        }

        public Builder uploadedBy(String uploadedBy) {
            this.uploadedBy = uploadedBy;
            return this;
        }

        public DatasetImport build() {
            return new DatasetImport(this);
        }
    }
}
