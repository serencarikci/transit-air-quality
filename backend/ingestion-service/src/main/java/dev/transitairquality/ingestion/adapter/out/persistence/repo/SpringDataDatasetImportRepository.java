package dev.transitairquality.ingestion.adapter.out.persistence.repo;

import dev.transitairquality.ingestion.adapter.out.persistence.entity.DatasetImportEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataDatasetImportRepository extends JpaRepository<DatasetImportEntity, UUID> {
    Optional<DatasetImportEntity> findByImportId(String importId);
    Optional<DatasetImportEntity> findByChecksumSha256AndImportType(String checksum, String importType);
    List<DatasetImportEntity> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
