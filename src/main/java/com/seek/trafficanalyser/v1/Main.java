package com.seek.trafficanalyser.v1;

import java.nio.file.Path;
import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {
        if (args.length != 1) {
            System.err.println("Please provide <input-file> for traffic analyser records with timestamp and cars count");
            System.exit(1);
        }

        List<Record> records = TrafficParser.parseFile(Path.of(args[0]));

        String report = TrafficReporter.report(
                TrafficAnalyser.totalCars(records),
                TrafficAnalyser.carsPerDay(records),
                TrafficAnalyser.topPeriods(records, 3),
                TrafficAnalyser.quietest1Point5HourWindow(records)
        );

        System.out.print(report);
    }
}
