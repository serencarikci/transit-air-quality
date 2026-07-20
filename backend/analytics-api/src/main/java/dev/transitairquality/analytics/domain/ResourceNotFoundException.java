package dev.transitairquality.analytics.domain;

public class ResourceNotFoundException extends AnalyticsApiException {

    public ResourceNotFoundException(String resourceType, String identifier) {
        super(
                "https://transitairquality.dev/problems/not-found",
                resourceType + " '" + identifier + "' was not found",
                404);
    }
}
