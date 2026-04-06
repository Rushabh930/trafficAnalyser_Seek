package com.seek.trafficanalyser.v1;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TrafficParserTest {

    private static final List<String> SAMPLE_LINES = List.of(
            "2021-12-01T05:00:00 5",
            "2021-12-01T05:30:00 12",
            "2021-12-05T09:30:00 18"
    );

    @Test
    void parsesTimestampAndCount() {
        List<Record> records = TrafficParser.parse(SAMPLE_LINES);

        assertEquals(LocalDateTime.of(2021, 12, 1, 5, 0, 0), records.get(0).timestamp());
        assertEquals(5, records.get(0).count());
    }

    @Test
    void preservesOrderOfRecords() {
        List<Record> records = TrafficParser.parse(SAMPLE_LINES);

        assertEquals(3, records.size());
        assertEquals(12, records.get(1).count());
        assertEquals(18, records.get(2).count());
    }

    @Test
    void ignoresBlankLines() {
        List<String> withBlanks = List.of(
                "",
                "2021-12-01T05:00:00 5",
                "   ",
                "2021-12-01T05:30:00 12"
        );
        assertEquals(2, TrafficParser.parse(withBlanks).size());
    }

    @Test
    void parsesZeroCount() {
        List<Record> records = TrafficParser.parse(List.of("2021-12-01T23:30:00 0"));
        assertEquals(0, records.get(0).count());
    }

    @Test
    void parsesLineWithMultipleSpaces() {
        List<Record> records = TrafficParser.parse(List.of("2021-12-01T05:00:00   5"));

        assertEquals(LocalDateTime.of(2021, 12, 1, 5, 0, 0), records.get(0).timestamp());
        assertEquals(5, records.get(0).count());
    }

    @Test
    void parsesLineWithTabSeparator() {
        List<Record> records = TrafficParser.parse(List.of("2021-12-01T05:00:00\t5"));

        assertEquals(LocalDateTime.of(2021, 12, 1, 5, 0, 0), records.get(0).timestamp());
        assertEquals(5, records.get(0).count());
    }

    @Test
    void throwsOnMalformedLine() {
        assertThrows(IllegalArgumentException.class,
                () -> TrafficParser.parse(List.of("not-a-valid-line")));
    }

    @Test
    void throwsWhenLineHasTooManyFields() {
        assertThrows(IllegalArgumentException.class,
                () -> TrafficParser.parse(List.of("2021-12-01T05:00:00 5 extra")));
    }

    @Test
    void returnsEmptyListForEmptyInput() {
        assertEquals(0, TrafficParser.parse(List.of()).size());
    }
}
