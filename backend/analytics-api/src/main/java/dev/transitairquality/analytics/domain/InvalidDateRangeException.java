package dev.transitairquality.analytics.domain;

public class InvalidDateRangeException extends AnalyticsApiException {

    public InvalidDateRangeException(String message) {
        super("https://transitairquality.dev/problems/invalid-date-range", message, 400);
    }
}
