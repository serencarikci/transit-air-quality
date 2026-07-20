package dev.transitairquality.ingestion.adapter.in.web;

import dev.transitairquality.ingestion.application.port.in.IngestPayloadUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/ingestion")
public class PayloadController {

    private final IngestPayloadUseCase useCase;

    public PayloadController(IngestPayloadUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping("/indoor-payload")
    public ResponseEntity<Map<String, String>> indoor(
            @RequestBody Map<String, Object> body,
            @RequestHeader(value = "X-Correlation-Id", required = false) String correlationId) {
        UUID eventId = useCase.ingestIndoor(body, correlationId);
        return ResponseEntity.accepted().body(Map.of("eventId", eventId.toString()));
    }

    @PostMapping("/outdoor-payload")
    public ResponseEntity<Map<String, String>> outdoor(
            @RequestBody Map<String, Object> body,
            @RequestHeader(value = "X-Correlation-Id", required = false) String correlationId) {
        UUID eventId = useCase.ingestOutdoor(body, correlationId);
        return ResponseEntity.accepted().body(Map.of("eventId", eventId.toString()));
    }
}
