package com.seek.trafficanalyser.v1;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a single traffic count record with its timestamp and car count.
 */
public record Record(LocalDateTime timestamp, int count) {
    private static final DateTimeFormatter INPUT_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    /**
     * Returns this record in the same format as the input file.
     */
    @Override
    public String toString() {
        return timestamp.format(INPUT_FORMAT) + " " + count;
    }
}
