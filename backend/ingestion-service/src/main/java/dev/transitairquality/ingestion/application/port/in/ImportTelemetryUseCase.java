package dev.transitairquality.ingestion.application.port.in;

import dev.transitairquality.domain.model.DatasetImport;

import java.io.InputStream;

public interface ImportTelemetryUseCase {
    DatasetImport importTelemetry(String filename, String contentType, long sizeBytes, InputStream content,
                                  String uploadedBy, boolean failFast, char delimiter);
}
