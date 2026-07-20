package dev.transitairquality.ingestion.adapter.out.persistence.repo;

import dev.transitairquality.ingestion.adapter.out.persistence.entity.DatasetImportErrorEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SpringDataDatasetImportErrorRepository extends JpaRepository<DatasetImportErrorEntity, UUID> {
	List<DatasetImportErrorEntity> findByImportBusinessIdOrderByRowNumberAsc(String importBusinessId,
			Pageable pageable);
}
