package dev.transitairquality.stream.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.time.Duration;
import java.util.Map;
import java.util.Properties;

/**
 * Immutable job configuration for the stream-processing-job.
 *
 * <p>Resolution order (highest priority first):
 * <ol>
 *   <li>{@code --key=value} command-line arguments</li>
 *   <li>environment variables ({@code dot.case} keys become {@code UPPER_SNAKE_CASE})</li>
 *   <li>{@code application.properties} on the classpath</li>
 *   <li>hard-coded fallback baked into this class</li>
 * </ol>
 *
 * <p>All tunables referenced by business logic (window sizes, score weights, thresholds) live
 * here so that {@code function.*} classes never hard-code magic numbers.
 */
public final class JobConfig implements Serializable {

    private final Map<String, String> values;

    private JobConfig(Map<String, String> values) {
        this.values = Map.copyOf(values);
    }

    public static JobConfig load(String[] args) {
        Properties defaults = new Properties();
        try (InputStream in = JobConfig.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (in != null) {
                defaults.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load application.properties", e);
        }

        Map<String, String> resolved = new java.util.LinkedHashMap<>();
        for (String key : defaults.stringPropertyNames()) {
            resolved.put(key, defaults.getProperty(key));
        }

        for (String key : java.util.List.copyOf(resolved.keySet())) {
            String envKey = toEnvKey(key);
            String envValue = System.getenv(envKey);
            if (envValue != null && !envValue.isBlank()) {
                resolved.put(key, envValue);
            }
        }

        Map<String, String> cliOverrides = parseArgs(args);
        resolved.putAll(cliOverrides);

        return new JobConfig(resolved);
    }

    /** Convenience factory for tests: defaults overlaid with explicit overrides. */
    public static JobConfig withOverrides(Map<String, String> overrides) {
        JobConfig base = load(new String[0]);
        Map<String, String> merged = new java.util.LinkedHashMap<>(base.values);
        merged.putAll(overrides);
        return new JobConfig(merged);
    }

    private static Map<String, String> parseArgs(String[] args) {
        Map<String, String> map = new java.util.LinkedHashMap<>();
        for (String arg : args) {
            String cleaned = arg.startsWith("--") ? arg.substring(2) : arg;
            int idx = cleaned.indexOf('=');
            if (idx > 0) {
                map.put(cleaned.substring(0, idx), cleaned.substring(idx + 1));
            }
        }
        return map;
    }

    private static String toEnvKey(String dotCaseKey) {
        return dotCaseKey.toUpperCase(java.util.Locale.ROOT).replace('.', '_').replace('-', '_');
    }

    private String get(String key) {
        String value = values.get(key);
        if (value == null) {
            throw new IllegalStateException("Missing required config key: " + key);
        }
        return value;
    }

    private long getLong(String key) {
        return Long.parseLong(get(key).trim());
    }

    private double getDouble(String key) {
        return Double.parseDouble(get(key).trim());
    }

    private boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key).trim());
    }

    // ---- Kafka ----------------------------------------------------------------

    public String kafkaBootstrapServers() {
        return get("kafka.bootstrap.servers");
    }

    public String kafkaConsumerGroupId() {
        return get("kafka.consumer.group.id");
    }

    public String telemetryRawTopic() {
        return get("kafka.telemetry.raw.topic");
    }

    public String telemetryValidatedTopic() {
        return get("kafka.telemetry.validated.topic");
    }

    public String telemetryInvalidTopic() {
        return get("kafka.telemetry.invalid.topic");
    }

    public String telemetryLateTopic() {
        return get("kafka.telemetry.late.topic");
    }

    public String passengerRawTopic() {
        return get("kafka.passenger.raw.topic");
    }

    public String passengerValidatedTopic() {
        return get("kafka.passenger.validated.topic");
    }

    public String airQualityAggregateTopic() {
        return get("kafka.air.quality.aggregate.topic");
    }

    public String occupancyAggregateTopic() {
        return get("kafka.occupancy.aggregate.topic");
    }

    public String dataQualityIssueTopic() {
        return get("kafka.data.quality.issue.topic");
    }

    public String alertCreatedTopic() {
        return get("kafka.alert.created.topic");
    }

    // ---- Event-time / watermarks ------------------------------------------------

    public long referenceSamplingIntervalSeconds() {
        return getLong("reference.sampling.interval.seconds");
    }

    public Duration allowedOutOfOrderness() {
        return Duration.ofSeconds(getLong("allowed.out.of.orderness.seconds"));
    }

    public Duration sensorSilenceThreshold() {
        return Duration.ofSeconds(getLong("sensor.silence.threshold.seconds"));
    }

    // ---- Windows -----------------------------------------------------------------

    public Duration oneMinuteWindow() {
        return Duration.ofSeconds(getLong("window.one.minute.seconds"));
    }

    public Duration fiveMinuteWindow() {
        return Duration.ofSeconds(getLong("window.five.minute.seconds"));
    }

    public Duration slidingWindowStep() {
        return Duration.ofSeconds(getLong("window.sliding.step.seconds"));
    }

    // ---- Occupancy -----------------------------------------------------------------

    public double occupancyAlertThreshold() {
        return getDouble("occupancy.alert.threshold");
    }

    // ---- Sensor health weights -----------------------------------------------------

    public double sensorHealthWeightCompleteness() {
        return getDouble("sensor.health.weight.completeness");
    }

    public double sensorHealthWeightFreshness() {
        return getDouble("sensor.health.weight.freshness");
    }

    public double sensorHealthWeightStability() {
        return getDouble("sensor.health.weight.stability");
    }

    // ---- Air quality risk weights ----------------------------------------------------

    public double airQualityRiskWeightCo2() {
        return getDouble("air.quality.risk.weight.co2");
    }

    public double airQualityRiskWeightParticulate() {
        return getDouble("air.quality.risk.weight.particulate");
    }

    public double airQualityRiskWeightVoc() {
        return getDouble("air.quality.risk.weight.voc");
    }

    public double airQualityRiskThresholdWarning() {
        return getDouble("air.quality.risk.threshold.warning");
    }

    public double airQualityRiskThresholdCritical() {
        return getDouble("air.quality.risk.threshold.critical");
    }

    // ---- Checkpointing / restart -----------------------------------------------------

    public long checkpointIntervalMs() {
        return getLong("checkpoint.interval.ms");
    }

    public long checkpointMinPauseMs() {
        return getLong("checkpoint.min.pause.ms");
    }

    public long checkpointTimeoutMs() {
        return getLong("checkpoint.timeout.ms");
    }

    public int restartAttempts() {
        return (int) getLong("restart.attempts");
    }

    public Duration restartDelay() {
        return Duration.ofSeconds(getLong("restart.delay.seconds"));
    }

    public int jobParallelism() {
        return (int) getLong("job.parallelism");
    }

    // ---- JDBC ------------------------------------------------------------------------

    public boolean jdbcEnabled() {
        return getBoolean("jdbc.enabled");
    }

    public String jdbcUrl() {
        return get("jdbc.url");
    }

    public String jdbcUsername() {
        return get("jdbc.username");
    }

    public String jdbcPassword() {
        return values.getOrDefault("jdbc.password", "");
    }

    public int jdbcBatchSize() {
        return (int) getLong("jdbc.batch.size");
    }

    public long jdbcBatchIntervalMs() {
        return getLong("jdbc.batch.interval.ms");
    }
}
