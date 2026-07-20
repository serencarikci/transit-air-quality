package dev.transitairquality.stream.function;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

final class UnitConversions implements Serializable {
	private static final long serialVersionUID = 1L;

	private static final MathContext MC = new MathContext(8, RoundingMode.HALF_UP);
	private static final BigDecimal MOLAR_VOLUME_L_PER_MOL = new BigDecimal("24.45");

	private static final Map<String, String> CANONICAL_UNIT;

	private static final Map<String, BigDecimal> MOLAR_MASS;

	static {
		Map<String, String> units = new HashMap<String, String>();
		units.put("CO2", "PPM");
		units.put("CO", "PPM");
		units.put("SO2", "PPM");
		units.put("O3", "PPM");
		units.put("PM25", "UG_M3");
		units.put("PM10", "UG_M3");
		units.put("VOC", "UG_M3");
		units.put("TEMPERATURE", "CELSIUS");
		units.put("HUMIDITY", "PERCENT");
		units.put("PRESSURE", "HPA");
		units.put("IAQ", "INDEX");
		CANONICAL_UNIT = Collections.unmodifiableMap(units);

		Map<String, BigDecimal> mass = new HashMap<String, BigDecimal>();
		mass.put("CO2", new BigDecimal("44.01"));
		mass.put("CO", new BigDecimal("28.01"));
		mass.put("SO2", new BigDecimal("64.07"));
		mass.put("O3", new BigDecimal("48.00"));
		mass.put("VOC", new BigDecimal("78.11"));
		MOLAR_MASS = Collections.unmodifiableMap(mass);
	}

	private UnitConversions() {
	}

	static String canonicalUnit(String metric, String fallbackUnit) {
		if (metric == null) {
			return fallbackUnit;
		}
		String key = metric.toUpperCase(Locale.ROOT);
		return CANONICAL_UNIT.containsKey(key) ? CANONICAL_UNIT.get(key) : fallbackUnit;
	}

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
		return ppm.multiply(molarMass, MC).divide(MOLAR_VOLUME_L_PER_MOL, MC).multiply(BigDecimal.valueOf(1000), MC);
	}

	private static BigDecimal ugM3ToPpm(BigDecimal ugM3, BigDecimal molarMass) {
		return ugM3.divide(BigDecimal.valueOf(1000), MC).multiply(MOLAR_VOLUME_L_PER_MOL, MC).divide(molarMass, MC);
	}
}
