package dev.transitairquality.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class DatasetImportError {

    private final UUID id;
    private final String importId;
    private final long rowNumber;
    private final String field;
    private final String rawValue;
    private final String errorCode;
    private final String message;
    private final Instant detectedAt;

    private DatasetImportError(Builder builder) {
        Objects.requireNonNull(builder.importId, "importId");
        Objects.requireNonNull(builder.errorCode, "errorCode");
        this.id = builder.id != null ? builder.id : UUID.randomUUID();
        this.importId = builder.importId;
        this.rowNumber = builder.rowNumber;
        this.field = builder.field;
        this.rawValue = builder.rawValue;
        this.errorCode = builder.errorCode;
        this.message = builder.message;
        this.detectedAt = builder.detectedAt != null ? builder.detectedAt : Instant.now();
    }

    public static Builder builder() {
        return new Builder();
    }

    public UUID getId() {
        return id;
    }

    public String getImportId() {
        return importId;
    }

    public long getRowNumber() {
        return rowNumber;
    }

    public String getField() {
        return field;
    }

    public String getRawValue() {
        return rawValue;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getMessage() {
        return message;
    }

    public Instant getDetectedAt() {
        return detectedAt;
    }

    public static final class Builder {
        private UUID id;
        private String importId;
        private long rowNumber;
        private String field;
        private String rawValue;
        private String errorCode;
        private String message;
        private Instant detectedAt;

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public Builder importId(String importId) {
            this.importId = importId;
            return this;
        }

        public Builder rowNumber(long rowNumber) {
            this.rowNumber = rowNumber;
            return this;
        }

        public Builder field(String field) {
            this.field = field;
            return this;
        }

        public Builder rawValue(String rawValue) {
            this.rawValue = rawValue;
            return this;
        }

        public Builder errorCode(String errorCode) {
            this.errorCode = errorCode;
            return this;
        }

        public Builder message(String message) {
            this.message = message;
            return this;
        }

        public Builder detectedAt(Instant detectedAt) {
            this.detectedAt = detectedAt;
            return this;
        }

        public DatasetImportError build() {
            return new DatasetImportError(this);
        }
    }
}
