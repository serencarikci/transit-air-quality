package dev.transitairquality.analytics.domain.model;

import java.util.Objects;
import java.time.Instant;
import java.util.UUID;

public class DataQualityIssueView {
	private final UUID id;
	private final String issueCode;
	private final String severity;
	private final String entityType;
	private final String entityId;
	private final String field;
	private final String observedValue;
	private final String expectedRule;
	private final String message;
	private final Instant eventTime;
	private final Instant detectedAt;
	private final String sourceFile;

	public DataQualityIssueView(UUID id, String issueCode, String severity, String entityType, String entityId,
			String field, String observedValue, String expectedRule, String message, Instant eventTime,
			Instant detectedAt, String sourceFile) {
		this.id = id;
		this.issueCode = issueCode;
		this.severity = severity;
		this.entityType = entityType;
		this.entityId = entityId;
		this.field = field;
		this.observedValue = observedValue;
		this.expectedRule = expectedRule;
		this.message = message;
		this.eventTime = eventTime;
		this.detectedAt = detectedAt;
		this.sourceFile = sourceFile;
	}

	public UUID getId() {
		return id;
	}

	public UUID id() {
		return id;
	}

	public String getIssueCode() {
		return issueCode;
	}

	public String issueCode() {
		return issueCode;
	}

	public String getSeverity() {
		return severity;
	}

	public String severity() {
		return severity;
	}

	public String getEntityType() {
		return entityType;
	}

	public String entityType() {
		return entityType;
	}

	public String getEntityId() {
		return entityId;
	}

	public String entityId() {
		return entityId;
	}

	public String getField() {
		return field;
	}

	public String field() {
		return field;
	}

	public String getObservedValue() {
		return observedValue;
	}

	public String observedValue() {
		return observedValue;
	}

	public String getExpectedRule() {
		return expectedRule;
	}

	public String expectedRule() {
		return expectedRule;
	}

	public String getMessage() {
		return message;
	}

	public String message() {
		return message;
	}

	public Instant getEventTime() {
		return eventTime;
	}

	public Instant eventTime() {
		return eventTime;
	}

	public Instant getDetectedAt() {
		return detectedAt;
	}

	public Instant detectedAt() {
		return detectedAt;
	}

	public String getSourceFile() {
		return sourceFile;
	}

	public String sourceFile() {
		return sourceFile;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		DataQualityIssueView other = (DataQualityIssueView) o;
		return Objects.equals(this.id, other.id) && Objects.equals(this.issueCode, other.issueCode)
				&& Objects.equals(this.severity, other.severity) && Objects.equals(this.entityType, other.entityType)
				&& Objects.equals(this.entityId, other.entityId) && Objects.equals(this.field, other.field)
				&& Objects.equals(this.observedValue, other.observedValue)
				&& Objects.equals(this.expectedRule, other.expectedRule) && Objects.equals(this.message, other.message)
				&& Objects.equals(this.eventTime, other.eventTime) && Objects.equals(this.detectedAt, other.detectedAt)
				&& Objects.equals(this.sourceFile, other.sourceFile);
	}

	@Override
	public int hashCode() {
		return Objects.hash(id, issueCode, severity, entityType, entityId, field, observedValue, expectedRule, message,
				eventTime, detectedAt, sourceFile);
	}

	@Override
	public String toString() {
		return "DataQualityIssueView[id=" + id + ", issueCode=" + issueCode + ", severity=" + severity + ", entityType="
				+ entityType + ", entityId=" + entityId + ", field=" + field + ", observedValue=" + observedValue
				+ ", expectedRule=" + expectedRule + ", message=" + message + ", eventTime=" + eventTime
				+ ", detectedAt=" + detectedAt + ", sourceFile=" + sourceFile + "]";
	}
}
