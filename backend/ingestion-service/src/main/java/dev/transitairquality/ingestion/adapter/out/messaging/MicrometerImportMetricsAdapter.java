package dev.transitairquality.ingestion.adapter.out.messaging;

import dev.transitairquality.ingestion.application.port.out.ImportMetricsPort;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class MicrometerImportMetricsAdapter implements ImportMetricsPort {

    private final MeterRegistry registry;

    public MicrometerImportMetricsAdapter(MeterRegistry registry) {
        this.registry = registry;
    }

    @Override
    public void recordRows(String importType, long rows) {
        Counter.builder("dataset_import_rows_total").tag("type", importType).register(registry).increment(rows);
    }

    @Override
    public void recordErrors(String importType, long errors) {
        Counter.builder("dataset_import_errors_total").tag("type", importType).register(registry).increment(errors);
    }

    @Override
    public void recordDuration(String importType, double seconds) {
        Timer.builder("dataset_import_duration_seconds").tag("type", importType).register(registry)
                .record((long) (seconds * 1000), TimeUnit.MILLISECONDS);
    }
}
