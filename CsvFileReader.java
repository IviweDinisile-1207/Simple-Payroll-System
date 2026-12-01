package simplepayrollsystem.input;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import simplepayrollsystem.output.PayrollLogger;

/**
 * Reads any CSV file, one row at a time, and turns each good row into a T.
 * Generic: the same reader loads employees and timesheets; the CsvRowParser
 * it is given decides what a row becomes.
 *
 * For every line it:
 *   1. skips the header (line 1) and blank lines
 *   2. splits on commas with split(",", -1)  ← -1 keeps empty columns at the end
 *   3. trims every value (" EMP-0021 " becomes "EMP-0021", see DECISIONS.md)
 *   4. checks the column count, then asks the parser to build the object
 *   5. optionally rejects a duplicate of an earlier row
 *
 * A bad row is logged with its line number and skipped; it never stops the
 * rest of the file from loading.
 *
 * Limitation: values may not contain commas (no quoted fields). See data/README.md.
 */
public class CsvFileReader<T> {

    private final PayrollLogger logger;

    public CsvFileReader(PayrollLogger logger) {
        this.logger = Objects.requireNonNull(logger, "logger must not be null");
    }

    /** Reads every good row; duplicates are allowed. */
    public List<T> read(Path path, CsvRowParser<T> parser) throws IOException {
        return read(path, parser, null);
    }

    /**
     * Reads every good row, rejecting any row whose key matches an earlier one.
     *
     * @param uniqueKey what makes a row unique, e.g. the employee ID; the
     *                  first row with a key is kept. null means no check.
     * @return the good rows, in file order
     * @throws IOException if the file cannot be read at all (missing, locked)
     */
    public List<T> read(Path path, CsvRowParser<T> parser, Function<T, String> uniqueKey) throws IOException {
        Objects.requireNonNull(path, "path must not be null");
        Objects.requireNonNull(parser, "parser must not be null");

        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        String file = path.getFileName().toString();
        List<T> rows = new ArrayList<>();
        Map<String, Integer> firstSeenOn = new HashMap<>(); // key → line number

        if (lines.isEmpty()) {
            logger.warn(file + " is empty");
            return rows;
        }
        checkHeader(lines.get(0), parser, file);

        for (int i = 1; i < lines.size(); i++) {
            int lineNumber = i + 1; // people count lines from 1, and line 1 is the header
            String line = lines.get(i);
            if (line.isBlank()) {
                continue;
            }

            String[] fields = line.split(",", -1);
            for (int k = 0; k < fields.length; k++) {
                fields[k] = fields[k].trim();
            }
            if (fields.length != parser.expectedColumns()) {
                logger.reject(file, lineNumber, "expected " + parser.expectedColumns()
                        + " columns but found " + fields.length);
                continue;
            }

            T row;
            try {
                row = parser.parse(fields);
            } catch (ValidationException e) {
                logger.reject(file, lineNumber, e.getMessage());
                continue;
            }

            if (uniqueKey != null) {
                String key = uniqueKey.apply(row);
                Integer earlier = firstSeenOn.putIfAbsent(key, lineNumber);
                if (earlier != null) {
                    logger.reject(file, lineNumber, "duplicate of line " + earlier + " (" + key
                            + "); the first one is kept");
                    continue;
                }
            }
            rows.add(row);
        }
        logger.info(file + ": " + rows.size() + " rows loaded");
        return rows;
    }

    /**
     * Line 1 should be the header. A wrong column count there usually means
     * the wrong file was chosen, which is worth a warning before every row fails.
     */
    private void checkHeader(String header, CsvRowParser<T> parser, String file) {
        String clean = header.startsWith("﻿") ? header.substring(1) : header; // Excel's byte-order mark
        int columns = clean.split(",", -1).length;
        if (columns != parser.expectedColumns()) {
            logger.warn(file + " header has " + columns + " columns, expected "
                    + parser.expectedColumns() + "; is this the right file?");
        }
    }
}
