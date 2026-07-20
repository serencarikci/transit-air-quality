package dev.transitairquality.ingestion.application.port.in;

import java.util.Map;
import java.util.UUID;

public interface IngestPayloadUseCase {
    UUID ingestIndoor(Map<String, Object> payload, String correlationId);
    UUID ingestOutdoor(Map<String, Object> payload, String correlationId);
}
