package dev.transitairquality.ingestion.application.port.in;

import dev.transitairquality.domain.model.DatasetImport;
import dev.transitairquality.domain.model.DatasetImportError;

import java.util.List;
import java.util.Optional;

public interface QueryImportsUseCase {
    List<DatasetImport> list(int page, int size);
    Optional<DatasetImport> findByImportId(String importId);
    List<DatasetImportError> errors(String importId, int page, int size);
}
