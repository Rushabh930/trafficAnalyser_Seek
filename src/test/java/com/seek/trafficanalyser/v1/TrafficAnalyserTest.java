package com.seek.trafficanalyser.v1;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TrafficAnalyserTest {

    // Full sample from the challenge spec
    private static final List<String> SAMPLE_LINES = List.of(
            "2021-12-01T05:00:00 5",
            "2021-12-01T05:30:00 12",
            "2021-12-01T06:00:00 14",
            "2021-12-01T06:30:00 15",
            "2021-12-01T07:00:00 25",
            "2021-12-01T07:30:00 46",
            "2021-12-01T08:00:00 42",
            "2021-12-01T15:00:00 9",
            "2021-12-01T15:30:00 11",
            "2021-12-01T23:30:00 0",
            "2021-12-05T09:30:00 18",
            "2021-12-05T10:30:00 15",
            "2021-12-05T11:30:00 7",
            "2021-12-05T12:30:00 6",
            "2021-12-05T13:30:00 9",
            "2021-12-05T14:30:00 11",
            "2021-12-05T15:30:00 15",
            "2021-12-08T18:00:00 33",
            "2021-12-08T19:00:00 28",
            "2021-12-08T20:00:00 25",
            "2021-12-08T21:00:00 21",
            "2021-12-08T22:00:00 16",
            "2021-12-08T23:00:00 11",
            "2021-12-09T00:00:00 4"
    );

    private List<Record> sampleRecords() {
        return TrafficParser.parse(SAMPLE_LINES);
    }

    // --- totalCars ---

    @Test
    void totalCarsMatchesExpectedSum() {
        assertEquals(398, TrafficAnalyser.totalCars(sampleRecords()));
    }

    @Test
    void totalCarsIsZeroForEmptyInput() {
        assertEquals(0, TrafficAnalyser.totalCars(List.of()));
    }

    @Test
    void totalCarsHandlesSingleRecord() {
        var records = TrafficParser.parse(List.of("2021-12-01T05:00:00 42"));
        assertEquals(42, TrafficAnalyser.totalCars(records));
    }

    // --- carsPerDay ---

    @Test
    void carsPerDayGroupsByDate() {
        Map<LocalDate, Integer> carsPerDay = TrafficAnalyser.carsPerDay(sampleRecords());

        assertEquals(4, carsPerDay.size());
        assertEquals(179, carsPerDay.get(LocalDate.of(2021, 12, 1)));
        assertEquals(81,  carsPerDay.get(LocalDate.of(2021, 12, 5)));
        assertEquals(134, carsPerDay.get(LocalDate.of(2021, 12, 8))); // midnight record is Dec 9
        assertEquals(4,   carsPerDay.get(LocalDate.of(2021, 12, 9)));
    }

    @Test
    void carsPerDayPreservesChronologicalOrder() {
        List<LocalDate> dates = List.copyOf(TrafficAnalyser.carsPerDay(sampleRecords()).keySet());

        for (int i = 0; i < dates.size() - 1; i++) {
            assertTrue(dates.get(i).isBefore(dates.get(i + 1)),
                    "Dates should be in ascending order");
        }
    }

    @Test
    void carsPerDayHandlesSingleDay() {
        var records = TrafficParser.parse(List.of(
                "2021-12-01T08:00:00 10",
                "2021-12-01T08:30:00 20"
        ));
        Map<LocalDate, Integer> carsPerDay = TrafficAnalyser.carsPerDay(records);
        assertEquals(1, carsPerDay.size());
        assertEquals(30, carsPerDay.get(LocalDate.of(2021, 12, 1)));
    }

    // --- topPeriods ---

    @Test
    void topPeriodsReturnsHighestCountsDescending() {
        List<Record> topPeriods = TrafficAnalyser.topPeriods(sampleRecords(), 3);

        assertEquals(3, topPeriods.size());
        assertEquals(46, topPeriods.get(0).count());
        assertEquals(42, topPeriods.get(1).count());
        assertEquals(33, topPeriods.get(2).count());
    }

    @Test
    void topPeriodsReturnsCorrectTimestamps() {
        List<Record> topPeriods = TrafficAnalyser.topPeriods(sampleRecords(), 3);

        assertEquals(LocalDateTime.of(2021, 12, 1, 7, 30, 0), topPeriods.get(0).timestamp());
        assertEquals(LocalDateTime.of(2021, 12, 1, 8, 0, 0),  topPeriods.get(1).timestamp());
        assertEquals(LocalDateTime.of(2021, 12, 8, 18, 0, 0), topPeriods.get(2).timestamp());
    }

    @Test
    void topPeriodsReturnsAllWhenFewerThanN() {
        var records = TrafficParser.parse(List.of("2021-12-01T05:00:00 5"));
        assertEquals(1, TrafficAnalyser.topPeriods(records, 3).size());
    }

    @Test
    void topPeriodsReturnsEmptyForEmptyInput() {
        assertEquals(0, TrafficAnalyser.topPeriods(List.of(), 3).size());
    }

    // --- quietest1Point5HourWindow ---

    @Test
    void quietestWindowContainsExactlyThreeRecords() {
        assertEquals(3, TrafficAnalyser.quietest1Point5HourWindow(sampleRecords()).orElseThrow().size());
    }

    @Test
    void quietestWindowHasLowestCombinedCount() {
        List<Record> records = sampleRecords();
        Optional<List<Record>> window = TrafficAnalyser.quietest1Point5HourWindow(records);
        assertTrue(window.isPresent());

        int windowTotal = window.get().stream().mapToInt(Record::count).sum();

        for (int i = 0; i <= records.size() - 3; i++) {
            Record first = records.get(i);
            Record second = records.get(i + 1);
            Record third = records.get(i + 2);

            boolean isContiguous = second.timestamp().equals(first.timestamp().plusMinutes(30)) &&
                    third.timestamp().equals(second.timestamp().plusMinutes(30));

            if (!isContiguous) {
                continue;
            }

            int candidate = first.count() + second.count() + third.count();
            assertTrue(windowTotal <= candidate,
                    "Found a lower contiguous window (total=" + candidate + ") at index " + i);
        }
    }

    @Test
    void quietestWindowStartsAtExpectedRecord() {
        // 05:00 / 05:30 / 06:00 on Dec 1 — sum 5+12+14 = 31, the lowest contiguous window
        Optional<List<Record>> window = TrafficAnalyser.quietest1Point5HourWindow(sampleRecords());
        assertTrue(window.isPresent());
        assertEquals(
                LocalDateTime.of(2021, 12, 1, 5, 0, 0),
                window.get().get(0).timestamp()
        );
    }

    @Test
    void quietestWindowReturnsEmptyForFewerThanThreeRecords() {
        var twoRecords = TrafficParser.parse(List.of(
                "2021-12-01T05:00:00 5",
                "2021-12-01T05:30:00 12"
        ));
        assertTrue(TrafficAnalyser.quietest1Point5HourWindow(twoRecords).isEmpty());
    }

    @Test
    void quietestWindowWorksWithExactlyThreeRecords() {
        var records = TrafficParser.parse(List.of(
                "2021-12-01T05:00:00 5",
                "2021-12-01T05:30:00 12",
                "2021-12-01T06:00:00 7"
        ));
        Optional<List<Record>> window = TrafficAnalyser.quietest1Point5HourWindow(records);
        assertTrue(window.isPresent());
        assertEquals(3, window.get().size());
    }
}
