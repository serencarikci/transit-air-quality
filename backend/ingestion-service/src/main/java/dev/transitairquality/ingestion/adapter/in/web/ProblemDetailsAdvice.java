package dev.transitairquality.ingestion.adapter.in.web;

import dev.transitairquality.ingestion.domain.ImportException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class ProblemDetailsAdvice {

    @ExceptionHandler(ImportException.class)
    ResponseEntity<ProblemDetail> handleImport(ImportException ex, HttpServletRequest request) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.valueOf(ex.getStatus()), ex.getMessage());
        pd.setType(URI.create(ex.getProblemType()));
        pd.setTitle(HttpStatus.valueOf(ex.getStatus()).getReasonPhrase());
        pd.setInstance(URI.create(request.getRequestURI()));
        pd.setProperty("traceId", MDC.get("traceId"));
        return ResponseEntity.status(ex.getStatus()).body(pd);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ProblemDetail> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Validation failed");
        pd.setType(URI.create("https://transitairquality.dev/problems/validation-error"));
        pd.setInstance(URI.create(request.getRequestURI()));
        List<Map<String, String>> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
                .map(this::toFieldError)
                .toList();
        pd.setProperty("fieldErrors", fieldErrors);
        pd.setProperty("traceId", MDC.get("traceId"));
        return ResponseEntity.badRequest().body(pd);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<ProblemDetail> handleIllegal(IllegalArgumentException ex, HttpServletRequest request) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        pd.setType(URI.create("https://transitairquality.dev/problems/bad-request"));
        pd.setInstance(URI.create(request.getRequestURI()));
        pd.setProperty("traceId", MDC.get("traceId"));
        return ResponseEntity.badRequest().body(pd);
    }

    private Map<String, String> toFieldError(FieldError error) {
        return Map.of(
                "field", error.getField(),
                "message", error.getDefaultMessage() == null ? "invalid" : error.getDefaultMessage()
        );
    }
}
