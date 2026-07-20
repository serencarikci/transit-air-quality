package dev.transitairquality.ingestion.application.service.csv;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TelemetryCsvParserTest {

    @Test
    void parsesValidRows() throws Exception {
        String csv = """
                vehicle_no,plate,bus_id,template_id,inventory_id,sensor_id,metric,value,ts,created_at
                27006,PLATE1,27006,T1,I1,scd30-01,CO2,900,1660831980,1660831981
                """;
        List<TelemetryCsvParser.ParsedRow> rows = new ArrayList<>();
        TelemetryCsvParser.parse(new ByteArrayInputStream(csv.getBytes(StandardCharsets.UTF_8)),
                ',', "salt", "sample.csv", true, rows::add, e -> {});
        assertThat(rows).hasSize(1);
        assertThat(rows.getFirst().vehicleId()).isEqualTo("27006");
        assertThat(rows.getFirst().anonymizedPlate()).startsWith("anon_");
    }

    @Test
    void rejectsMissingHeaders() {
        String csv = "a,b\n1,2\n";
        assertThatThrownBy(() -> TelemetryCsvParser.parse(
                new ByteArrayInputStream(csv.getBytes(StandardCharsets.UTF_8)),
                ',', "salt", "x.csv", true, r -> {}, e -> {}))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Missing CSV headers");
    }

    @Test
    void continueOnErrorCollectsRowErrors() throws Exception {
        String csv = """
                vehicle_no,plate,bus_id,template_id,inventory_id,sensor_id,metric,value,ts,created_at
                27006,PLATE1,27006,T1,I1,scd30-01,CO2,900,1660831980,1660831981
                27006,PLATE1,27006,T1,I1,,CO2,900,1660831980,1660831981
                """;
        AtomicInteger ok = new AtomicInteger();
        AtomicInteger bad = new AtomicInteger();
        TelemetryCsvParser.parse(new ByteArrayInputStream(csv.getBytes(StandardCharsets.UTF_8)),
                ',', "salt", "sample.csv", false, r -> ok.incrementAndGet(), e -> bad.incrementAndGet());
        assertThat(ok.get()).isEqualTo(1);
        assertThat(bad.get()).isEqualTo(1);
    }
}
