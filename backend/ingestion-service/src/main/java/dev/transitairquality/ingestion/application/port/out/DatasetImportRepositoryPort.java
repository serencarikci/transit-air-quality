package dev.transitairquality.ingestion.application.port.out;

import dev.transitairquality.domain.model.DatasetImport;
import dev.transitairquality.domain.model.DatasetImportError;

import java.util.List;
import java.util.Optional;

public interface DatasetImportRepositoryPort {
    DatasetImport save(DatasetImport datasetImport);
    Optional<DatasetImport> findByImportId(String importId);
    Optional<DatasetImport> findByChecksumAndType(String checksum, String importType);
    List<DatasetImport> findAll(int page, int size);
    void saveError(DatasetImportError error);
    List<DatasetImportError> findErrors(String importId, int page, int size);
}
