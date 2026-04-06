## Traffic Analyser

This is a small Java command-line program that reads traffic count records from a file and prints a simple report.

Each input line is expected to be in this format:

```text
yyyy-MM-ddTHH:mm:ss <count>
```

Example:

```text
2021-12-01T05:00:00 5
2021-12-01T05:30:00 12
2021-12-01T06:00:00 14
```

The program reports:

- total number of cars seen
- cars seen per day
- top 3 half-hour periods with the highest counts
- quietest 1.5-hour window, based on 3 contiguous half-hour records

## Run

Make sure Java 17 is installed.

Run the application with:

```bash
./mvnw -q -DskipTests compile
java -cp target/classes com.seek.trafficanalyser.v1.Main src/main/resources/sampleRecords.txt
```

Or pass your own file path instead of `src/main/resources/sampleRecords.txt`.

## Test

Run the test suite with:

```bash
./mvnw test
```

## Notes

- Blank lines in the input are ignored.
- The quietest 1.5-hour window is only calculated from records that are truly 30 minutes apart.
- Output timestamps are printed in the same style as the input file.
