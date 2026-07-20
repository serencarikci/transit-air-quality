package dev.transitairquality.stream.function;

import dev.transitairquality.stream.model.Measurement;
import org.apache.flink.api.common.functions.MapFunction;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Converts each measurement's raw value/unit into the canonical unit for its metric (see
 * {@link UnitConversions}) and rounds to a fixed scale so downstream aggregation compares
 * like-for-like values regardless of which unit the source sensor reported.
 */
public class NormalizeMeasurementFunction implements MapFunction<Measurement, Measurement> {

    private static final int SCALE = 4;

    @Override
    public Measurement map(Measurement value) {
        BigDecimal converted = UnitConversions.convert(value.metric(), value.rawUnit(), value.rawValue());
        String canonicalUnit = UnitConversions.canonicalUnit(value.metric(), value.rawUnit());
        BigDecimal scaled = converted != null ? converted.setScale(SCALE, RoundingMode.HALF_UP) : null;
        return value.withNormalized(scaled, canonicalUnit);
    }
}
