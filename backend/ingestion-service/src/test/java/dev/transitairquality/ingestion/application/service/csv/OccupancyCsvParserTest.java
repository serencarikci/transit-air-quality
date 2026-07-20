package dev.transitairquality.ingestion.application.service.csv;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OccupancyCsvParserTest {

    private static final String HEADER =
            "DATE TIME,BUS ID,STOP ID,PASSENGER RIDE CNT,MULTIPLIER,BUS CAPACITY,BOARDING CNT AT THIS STOP\n";

    @Test
    void parsesValidRowsAndComputesOccupancyRatio() throws Exception {
        String csv = HEADER + "2022-08-25 08:15:00,27006,ST-SYN-200,40,1.0,80,6\n";
        List<OccupancyCsvParser.ParsedRow> rows = new ArrayList<>();
        OccupancyCsvParser.parse(new ByteArrayInputStream(csv.getBytes(StandardCharsets.UTF_8)),
                ',', true, rows::add, e -> {});
        assertThat(rows).hasSize(1);
        OccupancyCsvParser.ParsedRow row = rows.getFirst();
        assertThat(row.vehicleId()).isEqualTo("27006");
        assertThat(row.stopId()).isEqualTo("ST-SYN-200");
        assertThat(row.occupancyRatio()).isEqualTo(new BigDecimal("0.5000"));
    }

    @Test
    void rejectsMissingHeaders() {
        String csv = "a,b\n1,2\n";
        assertThatThrownBy(() -> OccupancyCsvParser.parse(
                new ByteArrayInputStream(csv.getBytes(StandardCharsets.UTF_8)),
                ',', true, r -> {}, e -> {}))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Missing occupancy headers");
    }

    @Test
    void continueOnErrorCollectsRowErrorsForImpossibleOccupancy() throws Exception {
        String csv = HEADER
                + "2022-08-25 08:15:00,27006,ST-SYN-200,40,1.0,80,6\n"
                + "2022-08-25 08:20:00,27007,ST-SYN-210,999,1.0,80,3\n";
        AtomicInteger ok = new AtomicInteger();
        AtomicInteger bad = new AtomicInteger();
        OccupancyCsvParser.parse(new ByteArrayInputStream(csv.getBytes(StandardCharsets.UTF_8)),
                ',', false, r -> ok.incrementAndGet(), e -> bad.incrementAndGet());
        assertThat(ok.get()).isEqualTo(1);
        assertThat(bad.get()).isEqualTo(1);
    }
}
