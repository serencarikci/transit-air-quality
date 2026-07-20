package dev.transitairquality.events.payload.v1;

import java.time.Instant;

public record DatasetImportStatusChangedV1(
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
        String checksumSha256
) {
}
