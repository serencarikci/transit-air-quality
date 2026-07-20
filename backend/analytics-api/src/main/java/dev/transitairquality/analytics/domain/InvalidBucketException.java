package dev.transitairquality.analytics.domain;

public class InvalidBucketException extends AnalyticsApiException {

    public InvalidBucketException(String requestedBucket) {
        super(
                "https://transitairquality.dev/problems/invalid-bucket",
                "Unsupported bucket '" + requestedBucket + "'. Allowed values: 1m, 5m, 1h",
                400);
    }
}
