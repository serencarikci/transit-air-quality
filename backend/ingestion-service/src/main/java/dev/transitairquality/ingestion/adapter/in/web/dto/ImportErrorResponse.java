package dev.transitairquality.ingestion.adapter.in.web.dto;

import java.time.Instant;

public record ImportErrorResponse(
        long rowNumber,
        String field,
        String rawValue,
        String errorCode,
        String message,
        Instant detectedAt
) {}
