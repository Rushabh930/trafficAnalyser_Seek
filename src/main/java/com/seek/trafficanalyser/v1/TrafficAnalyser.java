package com.seek.trafficanalyser.v1;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class TrafficAnalyser {

    public static int totalCars(List<Record> records) {
        return records.stream().mapToInt(Record::count).sum();
    }

    public static Map<LocalDate, Integer> carsPerDay(List<Record> records) {
        return records.stream().collect(
                Collectors.groupingBy(
                        r -> r.timestamp().toLocalDate(),
                        LinkedHashMap::new,
                        Collectors.summingInt(Record::count)
                )
        );
    }

    public static List<Record> topPeriods(List<Record> records, int limit) {
        return records.stream()
                .sorted(Comparator.comparingInt(Record::count).reversed()
                        .thenComparing(Record::timestamp))
                .limit(limit)
                .toList();
    }

    /**
     * Returns the quietest 1.5-hour window from the supplied traffic records.
     *
     * A valid window is defined as exactly three contiguous records where each
     * timestamp is 30 minutes after the previous one. If multiple valid windows
     * exist, the one with the lowest total car count is returned.
     *
     * Returns {@link Optional#empty()} when fewer than three records are provided
     * or when no contiguous half-hour window can be formed from the input.
     *
     * @param records traffic records in input order
     * @return the quietest contiguous 3-record window, or empty if none exists
     */
    public static Optional<List<Record>> quietest1Point5HourWindow(List<Record> records) {
        if (records.size() < 3) {
            return Optional.empty();
        }

        int bestStart = -1;
        int bestSum = Integer.MAX_VALUE;

        for (int i = 0; i <= records.size() - 3; i++) {
            Record first = records.get(i);
            Record second = records.get(i + 1);
            Record third = records.get(i + 2);

            boolean isContiguous = second.timestamp().equals(first.timestamp().plusMinutes(30)) &&
                    third.timestamp().equals(second.timestamp().plusMinutes(30));

            if (!isContiguous) {
                continue;
            }

            int sum = first.count() + second.count() + third.count();
            if (sum < bestSum) {
                bestSum = sum;
                bestStart = i;
            }
        }
        if (bestStart == -1) {
            return Optional.empty();
        }

        return Optional.of(records.subList(bestStart, bestStart + 3));

    }
}
