package com.seek.trafficanalyser.v1;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TrafficReporterTest {

    @Test
    void reportIncludesAllSectionsAndQuietWindowTotal() {
        Map<LocalDate, Integer> dailyCarTotals = new LinkedHashMap<>();
        dailyCarTotals.put(LocalDate.parse("2021-12-01"), 17);

        List<Record> topPeriods = List.of(
                record("2021-12-01T07:00:00", 9),
                record("2021-12-01T06:30:00", 5),
                record("2021-12-01T06:00:00", 3)
        );

        Optional<List<Record>> quietestWindow = Optional.of(List.of(
                record("2021-12-01T05:00:00", 1),
                record("2021-12-01T05:30:00", 2),
                record("2021-12-01T06:00:00", 3)
        ));

        String report = TrafficReporter.report(17, dailyCarTotals, topPeriods, quietestWindow);

        assertEquals("""
                Total cars: 17

                Cars per day:
                  2021-12-01 17

                Top 3 half-hour periods:
                  2021-12-01T07:00:00 9
                  2021-12-01T06:30:00 5
                  2021-12-01T06:00:00 3

                Quietest 1.5-hour window:
                  2021-12-01T05:00:00 1
                  2021-12-01T05:30:00 2
                  2021-12-01T06:00:00 3
                  (total: 6)
                """, report);
    }

    @Test
    void reportShowsFallbackMessageWhenQuietWindowIsUnavailable() {
        String report = TrafficReporter.report(
                0,
                Map.of(),
                List.of(),
                Optional.empty()
        );

        assertTrue(report.contains("No contiguous 1.5-hour window found."));
    }

    private static Record record(String timestamp, int count) {
        return new Record(LocalDateTime.parse(timestamp), count);
    }
}
