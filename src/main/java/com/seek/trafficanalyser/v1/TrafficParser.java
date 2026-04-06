package com.seek.trafficanalyser.v1;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

public class TrafficParser {
    /**
     * Reads traffic records from a file and parses them into {@link Record} objects.
     *
     * @param path path to the input file
     * @return parsed traffic records in file order
     * @throws IOException if the file cannot be read
     */
    public static List<Record> parseFile(Path path) throws IOException {
        return parse(Files.readAllLines(path));
    }

    /**
     * Parses raw traffic record lines into {@link Record} objects.
     * <p>
     * Each non-blank line is expected to follow the format
     * {@code yyyy-MM-dd'T'HH:mm:ss <count>}. Leading and trailing whitespace is
     * ignored, and blank lines are skipped.
     *
     * @param lines raw input lines
     * @return parsed traffic records in the same order as the input
     * @throws IllegalArgumentException                if a line does not contain the expected separator
     * @throws java.time.format.DateTimeParseException if a timestamp is invalid
     * @throws NumberFormatException                   if a count is not a valid integer
     */
    public static List<Record> parse(List<String> lines) {
        return lines.stream()
                .map(String::strip)
                .filter(line -> !line.isEmpty())
                .map(TrafficParser::parseLine)
                .toList();
    }

    private static Record parseLine(String line) {
        String[] parts = line.split("\\s+");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Invalid record: " + line);
        }

        LocalDateTime timestamp = LocalDateTime.parse(parts[0]);
        int count = Integer.parseInt(parts[1]);
        return new Record(timestamp, count);
    }
}
