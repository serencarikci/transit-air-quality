package dev.transitairquality.ingestion.adapter.in.web;

import dev.transitairquality.ingestion.adapter.in.web.dto.ImportErrorResponse;
import dev.transitairquality.ingestion.adapter.in.web.dto.ImportMapper;
import dev.transitairquality.ingestion.adapter.in.web.dto.ImportResponse;
import dev.transitairquality.ingestion.application.port.in.ImportOccupancyUseCase;
import dev.transitairquality.ingestion.application.port.in.ImportTelemetryUseCase;
import dev.transitairquality.ingestion.application.port.in.QueryImportsUseCase;
import dev.transitairquality.ingestion.domain.ImportException;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class ImportController {

    private final ImportTelemetryUseCase telemetryUseCase;
    private final ImportOccupancyUseCase occupancyUseCase;
    private final QueryImportsUseCase queryImportsUseCase;
    private final ImportMapper mapper;

    public ImportController(ImportTelemetryUseCase telemetryUseCase,
                            ImportOccupancyUseCase occupancyUseCase,
                            QueryImportsUseCase queryImportsUseCase,
                            ImportMapper mapper) {
        this.telemetryUseCase = telemetryUseCase;
        this.occupancyUseCase = occupancyUseCase;
        this.queryImportsUseCase = queryImportsUseCase;
        this.mapper = mapper;
    }

    @PostMapping(value = "/imports/telemetry", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ImportResponse> importTelemetry(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "failFast", defaultValue = "false") boolean failFast,
            @RequestParam(value = "delimiter", required = false) Character delimiter,
            @RequestParam(value = "uploadedBy", defaultValue = "anonymous") String uploadedBy) throws IOException {
        return ResponseEntity.accepted().body(mapper.toResponse(
                telemetryUseCase.importTelemetry(file.getOriginalFilename(), file.getContentType(), file.getSize(),
                        file.getInputStream(), uploadedBy, failFast, delimiter == null ? 0 : delimiter)));
    }

    @PostMapping(value = "/imports/occupancy", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ImportResponse> importOccupancy(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "failFast", defaultValue = "false") boolean failFast,
            @RequestParam(value = "delimiter", required = false) Character delimiter,
            @RequestParam(value = "uploadedBy", defaultValue = "anonymous") String uploadedBy) throws IOException {
        return ResponseEntity.accepted().body(mapper.toResponse(
                occupancyUseCase.importOccupancy(file.getOriginalFilename(), file.getContentType(), file.getSize(),
                        file.getInputStream(), uploadedBy, failFast, delimiter == null ? 0 : delimiter)));
    }

    @GetMapping("/imports")
    public List<ImportResponse> list(@RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "20") int size) {
        return queryImportsUseCase.list(page, size).stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/imports/{importId}")
    public ImportResponse get(@PathVariable String importId) {
        return queryImportsUseCase.findByImportId(importId)
                .map(mapper::toResponse)
                .orElseThrow(() -> new ImportException("https://transitairquality.dev/problems/import-not-found",
                        "Import not found: " + importId, 404));
    }

    @GetMapping("/imports/{importId}/errors")
    public List<ImportErrorResponse> errors(@PathVariable String importId,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "50") int size) {
        return queryImportsUseCase.errors(importId, page, size).stream().map(mapper::toErrorResponse).toList();
    }
}
