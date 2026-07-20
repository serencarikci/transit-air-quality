package dev.transitairquality.ingestion.adapter.in.web;

import dev.transitairquality.ingestion.domain.ImportException;
import javax.servlet.http.HttpServletRequest;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class ProblemDetailsAdvice {

	@ExceptionHandler(ImportException.class)
	ResponseEntity<Map<String, Object>> handleImport(ImportException ex, HttpServletRequest request) {
		HttpStatus status = HttpStatus.valueOf(ex.getStatus());
		Map<String, Object> body = problem(ex.getProblemType(), status.getReasonPhrase(), status.value(),
				ex.getMessage(), request.getRequestURI());
		return ResponseEntity.status(status).body(body);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex,
			HttpServletRequest request) {
		Map<String, Object> body = problem("https://transitairquality.dev/problems/validation-error", "Bad Request",
				HttpStatus.BAD_REQUEST.value(), "Validation failed", request.getRequestURI());
		List<Map<String, String>> fieldErrors = ex.getBindingResult().getFieldErrors().stream().map(this::toFieldError)
				.collect(Collectors.toList());
		body.put("fieldErrors", fieldErrors);
		return ResponseEntity.badRequest().body(body);
	}

	@ExceptionHandler(IllegalArgumentException.class)
	ResponseEntity<Map<String, Object>> handleIllegal(IllegalArgumentException ex, HttpServletRequest request) {
		Map<String, Object> body = problem("https://transitairquality.dev/problems/bad-request", "Bad Request",
				HttpStatus.BAD_REQUEST.value(), ex.getMessage(), request.getRequestURI());
		return ResponseEntity.badRequest().body(body);
	}

	private Map<String, String> toFieldError(FieldError error) {
		Map<String, String> map = new HashMap<String, String>();
		map.put("field", error.getField());
		map.put("message", error.getDefaultMessage() == null ? "invalid" : error.getDefaultMessage());
		return map;
	}

	private static Map<String, Object> problem(String type, String title, int status, String detail, String instance) {
		Map<String, Object> body = new LinkedHashMap<String, Object>();
		body.put("type", type);
		body.put("title", title);
		body.put("status", status);
		body.put("detail", detail);
		body.put("instance", instance);
		body.put("traceId", MDC.get("traceId"));
		return body;
	}
}
