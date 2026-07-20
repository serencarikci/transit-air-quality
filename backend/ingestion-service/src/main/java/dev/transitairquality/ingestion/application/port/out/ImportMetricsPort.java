package dev.transitairquality.ingestion.application.port.out;

public interface ImportMetricsPort {
    void recordRows(String importType, long rows);
    void recordErrors(String importType, long errors);
    void recordDuration(String importType, double seconds);
}
