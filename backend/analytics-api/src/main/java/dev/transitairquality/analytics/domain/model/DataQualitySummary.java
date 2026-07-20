package dev.transitairquality.analytics.domain.model;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/** Aggregated view for {@code GET /analytics/data-quality}. */
public record DataQualitySummary(
        Instant from,
        Instant to,
        long totalIssues,
        Map<String, Long> issuesByCode,
        Map<String, Long> issuesBySeverity,
        PageResult<DataQualityIssueView> recentIssues) {
}
