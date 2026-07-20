package dev.transitairquality.analytics.domain;

public class AnalyticsApiException extends RuntimeException {

	private final String problemType;
	private final int status;

	public AnalyticsApiException(String problemType, String message, int status) {
		super(message);
		this.problemType = problemType;
		this.status = status;
	}

	public String getProblemType() {
		return problemType;
	}

	public int getStatus() {
		return status;
	}
}
