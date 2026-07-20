package dev.transitairquality.analytics.domain;

public class MlServiceUnavailableException extends AnalyticsApiException {

	public MlServiceUnavailableException(String message, Throwable cause) {
		super("https://transitairquality.dev/problems/ml-service-unavailable", message, 503);
		if (cause != null) {
			initCause(cause);
		}
	}
}
