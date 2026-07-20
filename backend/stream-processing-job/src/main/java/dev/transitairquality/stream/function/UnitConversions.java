package dev.transitairquality.stream.function;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.Map;

/**
 * Canonical unit and gas-law based ppm&lt;-&gt;ug/m3 conversion table, keyed by metric.
 *
 * <p>Particulate metrics (PM2.5/PM10) are mass-based and have no molar conversion; their
 * canonical unit is always {@code UG_M3}. Gas metrics convert via the ideal gas approximation
 * at standard conditions (25&deg;C, 1 atm): {@code mg/m3 = ppm * molarMass / 24.45}.
 */
final class UnitConversions implements Serializable {

    private static final MathContext MC = new MathContext(8, RoundingMode.HALF_UP);
    private static final BigDecimal MOLAR_VOLUME_L_PER_MOL = new BigDecimal("24.45");

    /** Canonical unit that aggregation and downstream consumers should always see. */
    private static final Map<String, String> CANONICAL_UNIT = Map.ofEntries(
            Map.entry("CO2", "PPM"),
            Map.entry("CO", "PPM"),
            Map.entry("SO2", "PPM"),
            Map.entry("O3", "PPM"),
            Map.entry("PM25", "UG_M3"),
            Map.entry("PM10", "UG_M3"),
            Map.entry("VOC", "UG_M3"),
            Map.entry("TEMPERATURE", "CELSIUS"),
            Map.entry("HUMIDITY", "PERCENT"),
            Map.entry("PRESSURE", "HPA"),
            Map.entry("IAQ", "INDEX")
    );

    /** Molar mass in g/mol, only needed for gas metrics that may arrive as a mass concentration. */
    private static final Map<String, BigDecimal> MOLAR_MASS = Map.of(
            "CO2", new BigDecimal("44.01"),
            "CO", new BigDecimal("28.01"),
            "SO2", new BigDecimal("64.07"),
            "O3", new BigDecimal("48.00"),
            "VOC", new BigDecimal("78.11")
    );

    private UnitConversions() {
    }

    static String canonicalUnit(String metric, String fallbackUnit) {
        if (metric == null) {
            return fallbackUnit;
        }
        return CANONICAL_UNIT.getOrDefault(metric.toUpperCase(Locale.ROOT), fallbackUnit);
    }

    /**
     * Converts {@code value} in {@code fromUnit} to the canonical unit for {@code metric}.
     * Returns the input unchanged when no conversion rule applies (already canonical, or
     * unit/metric unrecognized).
     */
    static BigDecimal convert(String metric, String fromUnit, BigDecimal value) {
        if (metric == null || fromUnit == null || value == null) {
            return value;
        }
        String metricKey = metric.toUpperCase(Locale.ROOT);
        String from = fromUnit.toUpperCase(Locale.ROOT);
        String canonical = CANONICAL_UNIT.get(metricKey);
        if (canonical == null || canonical.equals(from)) {
            return value;
        }

        BigDecimal molarMass = MOLAR_MASS.get(metricKey);
        if (molarMass == null) {
            return value;
        }

        if ("PPM".equals(from) && "UG_M3".equals(canonical)) {
            return ppmToUgM3(value, molarMass);
        }
        if ("UG_M3".equals(from) && "PPM".equals(canonical)) {
            return ugM3ToPpm(value, molarMass);
        }
        return value;
    }

    private static BigDecimal ppmToUgM3(BigDecimal ppm, BigDecimal molarMass) {
        return ppm.multiply(molarMass, MC)
                .divide(MOLAR_VOLUME_L_PER_MOL, MC)
                .multiply(BigDecimal.valueOf(1000), MC);
    }

    private static BigDecimal ugM3ToPpm(BigDecimal ugM3, BigDecimal molarMass) {
        return ugM3.divide(BigDecimal.valueOf(1000), MC)
                .multiply(MOLAR_VOLUME_L_PER_MOL, MC)
                .divide(molarMass, MC);
    }
}
