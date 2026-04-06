package com.seek.trafficanalyser.v1;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Formats analysed traffic data into the final console report.
 */
public class TrafficReporter {

    /**
     * Builds the textual traffic analysis report.
     *
     * The returned report includes the total number of cars, daily totals, the top
     * half-hour periods, and the quietest valid 1.5-hour window. Individual traffic
     * records are rendered in the same format as the input file.
     *
     * @param totalCars total number of cars seen across all records
     * @param carsPerDay total cars grouped by date
     * @param topPeriods top traffic periods ordered for display
     * @param quietestWindow quietest valid contiguous 1.5-hour window, if available
     * @return formatted report text ready for console output
     */
    public static String report(int totalCars, Map<LocalDate, Integer> carsPerDay, List<Record> topPeriods, Optional<List<Record>> quietestWindow){

        StringBuilder sb = new StringBuilder();

        sb.append("Total cars: ").append(totalCars).append("\n\n");

        sb.append("Cars per day:\n");
        carsPerDay.forEach((date, count) ->
                sb.append("  ").append(date).append(" ").append(count).append("\n"));

        sb.append("\nTop 3 half-hour periods:\n");
        topPeriods.forEach(record -> sb.append("  ").append(record).append("\n"));

        sb.append("\nQuietest 1.5-hour window:\n");
        quietestWindow.ifPresentOrElse(
                window -> {
                    int total = window.stream().mapToInt(Record::count).sum();
                    window.forEach(r -> sb.append("  ").append(r).append("\n"));
                    sb.append("  (total: ").append(total).append(")\n");
                },
                () -> sb.append("No contiguous 1.5-hour window found.\n")
        );

        return sb.toString();
    }
}
