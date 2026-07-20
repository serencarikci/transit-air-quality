package dev.transitairquality.ingestion.adapter.in.web.dto;

import java.util.Objects;

import java.time.Instant;

public class ImportErrorResponse {
	private final long rowNumber;
	private final String field;
	private final String rawValue;
	private final String errorCode;
	private final String message;
	private final Instant detectedAt;

	public ImportErrorResponse(long rowNumber, String field, String rawValue, String errorCode, String message,
			Instant detectedAt) {
		this.rowNumber = rowNumber;
		this.field = field;
		this.rawValue = rawValue;
		this.errorCode = errorCode;
		this.message = message;
		this.detectedAt = detectedAt;
	}

	public long rowNumber() {
		return rowNumber;
	}

	public long getRowNumber() {
		return rowNumber;
	}

	public String field() {
		return field;
	}

	public String getField() {
		return field;
	}

	public String rawValue() {
		return rawValue;
	}

	public String getRawValue() {
		return rawValue;
	}

	public String errorCode() {
		return errorCode;
	}

	public String getErrorCode() {
		return errorCode;
	}

	public String message() {
		return message;
	}

	public String getMessage() {
		return message;
	}

	public Instant detectedAt() {
		return detectedAt;
	}

	public Instant getDetectedAt() {
		return detectedAt;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		ImportErrorResponse other = (ImportErrorResponse) o;
		return this.rowNumber == other.rowNumber && Objects.equals(this.field, other.field)
				&& Objects.equals(this.rawValue, other.rawValue) && Objects.equals(this.errorCode, other.errorCode)
				&& Objects.equals(this.message, other.message) && Objects.equals(this.detectedAt, other.detectedAt);
	}

	@Override
	public int hashCode() {
		return Objects.hash(rowNumber, field, rawValue, errorCode, message, detectedAt);
	}

	@Override
	public String toString() {
		return "ImportErrorResponse[" + "rowNumber=" + rowNumber + ", " + "field=" + field + ", " + "rawValue="
				+ rawValue + ", " + "errorCode=" + errorCode + ", " + "message=" + message + ", " + "detectedAt="
				+ detectedAt + "]";
	}
}
