package dev.transitairquality.ingestion.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "transitairquality.import")
public record ImportProperties(
        long maxFileSizeBytes,
        int batchSize,
        char delimiter,
        boolean continueOnErrorDefault,
        String anonymizationSalt
) {
    public ImportProperties {
        if (maxFileSizeBytes <= 0) {
            maxFileSizeBytes = 50L * 1024 * 1024;
        }
        if (batchSize <= 0) {
            batchSize = 500;
        }
        if (delimiter == 0) {
            delimiter = ',';
        }
        if (anonymizationSalt == null || anonymizationSalt.isBlank()) {
            anonymizationSalt = "local-dev-salt-change-me";
        }
    }
}
