package dev.transitairquality.analytics.domain;

/**
 * Raised when the ml-service call fails or the circuit breaker is open. Callers must never
 * receive a fabricated prediction — this exception surfaces a clear 503 instead.
 */
public class MlServiceUnavailableException extends AnalyticsApiException {

    public MlServiceUnavailableException(String message, Throwable cause) {
        super("https://transitairquality.dev/problems/ml-service-unavailable", message, 503);
        if (cause != null) {
            initCause(cause);
        }
    }
}
