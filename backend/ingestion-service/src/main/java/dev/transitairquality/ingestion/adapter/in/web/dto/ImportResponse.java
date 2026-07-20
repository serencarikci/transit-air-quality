package dev.transitairquality.ingestion.adapter.in.web.dto;

import java.time.Instant;

public record ImportResponse(
        String importId,
        String importType,
        String status,
        long totalRows,
        long processedRows,
        long validRows,
        long invalidRows,
        long duplicateRows,
        Instant startedAt,
        Instant completedAt,
        Long durationSeconds,
        String sourceFile,
        String checksumSha256
) {}
