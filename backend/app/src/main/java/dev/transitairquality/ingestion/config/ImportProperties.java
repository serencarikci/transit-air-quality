package dev.transitairquality.ingestion.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "transitairquality.import")
public class ImportProperties {

	private long maxFileSizeBytes = 50L * 1024 * 1024;
	private int batchSize = 500;
	private char delimiter = ',';
	private boolean continueOnErrorDefault = true;
	private String anonymizationSalt = "local-demo-salt";

	public long getMaxFileSizeBytes() {
		return maxFileSizeBytes;
	}

	public void setMaxFileSizeBytes(long maxFileSizeBytes) {
		this.maxFileSizeBytes = maxFileSizeBytes;
	}

	public long maxFileSizeBytes() {
		return maxFileSizeBytes;
	}

	public int getBatchSize() {
		return batchSize;
	}

	public void setBatchSize(int batchSize) {
		this.batchSize = batchSize;
	}

	public int batchSize() {
		return batchSize;
	}

	public char getDelimiter() {
		return delimiter;
	}

	public void setDelimiter(char delimiter) {
		this.delimiter = delimiter;
	}

	public char delimiter() {
		return delimiter;
	}

	public boolean isContinueOnErrorDefault() {
		return continueOnErrorDefault;
	}

	public void setContinueOnErrorDefault(boolean continueOnErrorDefault) {
		this.continueOnErrorDefault = continueOnErrorDefault;
	}

	public boolean continueOnErrorDefault() {
		return continueOnErrorDefault;
	}

	public String getAnonymizationSalt() {
		return anonymizationSalt;
	}

	public void setAnonymizationSalt(String anonymizationSalt) {
		this.anonymizationSalt = anonymizationSalt;
	}

	public String anonymizationSalt() {
		return anonymizationSalt;
	}
}
