package dev.transitairquality.ingestion.adapter.in.web.dto;

import dev.transitairquality.domain.model.DatasetImport;
import dev.transitairquality.domain.model.DatasetImportError;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ImportMapper {
	@Mapping(target = "durationSeconds", expression = "java(domain.getDuration() == null ? null : Long.valueOf(domain.getDuration().getSeconds()))")
	ImportResponse toResponse(DatasetImport domain);

	ImportErrorResponse toErrorResponse(DatasetImportError error);
}
