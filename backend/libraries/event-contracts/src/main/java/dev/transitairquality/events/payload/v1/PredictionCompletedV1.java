package dev.transitairquality.events.payload.v1;

import java.math.BigDecimal;
import java.time.Instant;

public record PredictionCompletedV1(
        String predictionId,
        String predictionType,
        String modelId,
        String vehicleId,
        BigDecimal predictedValue,
        String predictedLabel,
        Instant completedAt
) {
}
