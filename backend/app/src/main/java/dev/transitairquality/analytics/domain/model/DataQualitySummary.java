package dev.transitairquality.analytics.domain.model;

import java.util.Objects;
import java.time.Instant;
import java.util.List;
import java.util.Map;

public class DataQualitySummary {
	private final Instant from;
	private final Instant to;
	private final long totalIssues;
	private final Map<String, Long> issuesByCode;
	private final Map<String, Long> issuesBySeverity;
	private final PageResult<DataQualityIssueView> recentIssues;

	public DataQualitySummary(Instant from, Instant to, long totalIssues, Map<String, Long> issuesByCode,
			Map<String, Long> issuesBySeverity, PageResult<DataQualityIssueView> recentIssues) {
		this.from = from;
		this.to = to;
		this.totalIssues = totalIssues;
		this.issuesByCode = issuesByCode;
		this.issuesBySeverity = issuesBySeverity;
		this.recentIssues = recentIssues;
	}

	public Instant getFrom() {
		return from;
	}

	public Instant from() {
		return from;
	}

	public Instant getTo() {
		return to;
	}

	public Instant to() {
		return to;
	}

	public long getTotalIssues() {
		return totalIssues;
	}

	public long totalIssues() {
		return totalIssues;
	}

	public Map<String, Long> getIssuesByCode() {
		return issuesByCode;
	}

	public Map<String, Long> issuesByCode() {
		return issuesByCode;
	}

	public Map<String, Long> getIssuesBySeverity() {
		return issuesBySeverity;
	}

	public Map<String, Long> issuesBySeverity() {
		return issuesBySeverity;
	}

	public PageResult<DataQualityIssueView> getRecentIssues() {
		return recentIssues;
	}

	public PageResult<DataQualityIssueView> recentIssues() {
		return recentIssues;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		DataQualitySummary other = (DataQualitySummary) o;
		return Objects.equals(this.from, other.from) && Objects.equals(this.to, other.to)
				&& Objects.equals(this.totalIssues, other.totalIssues)
				&& Objects.equals(this.issuesByCode, other.issuesByCode)
				&& Objects.equals(this.issuesBySeverity, other.issuesBySeverity)
				&& Objects.equals(this.recentIssues, other.recentIssues);
	}

	@Override
	public int hashCode() {
		return Objects.hash(from, to, totalIssues, issuesByCode, issuesBySeverity, recentIssues);
	}

	@Override
	public String toString() {
		return "DataQualitySummary[from=" + from + ", to=" + to + ", totalIssues=" + totalIssues + ", issuesByCode="
				+ issuesByCode + ", issuesBySeverity=" + issuesBySeverity + ", recentIssues=" + recentIssues + "]";
	}
}
