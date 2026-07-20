package dev.transitairquality.events.payload.v1;

import java.time.Instant;
import java.util.Map;

public record PredictionRequestedV1(
        String predictionId,
        String predictionType,
        String vehicleId,
        String modelId,
        Instant requestedAt,
        Map<String, Object> features
) {
}
