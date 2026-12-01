package simplepayrollsystem.output;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * Appends timestamped lines to payroll.log, e.g.
 *
 *   2026-09-26 20:41:03 [REJECT] employees.csv line 5: hourlyRate 'abc' is not a number
 *
 * Every write method is synchronized. Payslips are built on several threads at
 * once; without the lock, two threads could write at the same moment and their
 * lines would be mixed together, and the counters could miss an increment.
 *
 * A logger that cannot write must never stop the payroll, so a failed write is
 * reported on System.err instead of being thrown.
 */
public class PayrollLogger {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final Path logFile;
    private int rejects;
    private int warnings;

    public PayrollLogger(Path logFile) {
        this.logFile = Objects.requireNonNull(logFile, "logFile must not be null");
    }

    public Path getLogFile() {
        return logFile;
    }

    /** Something normal worth recording, e.g. "wrote 12 payslips". */
    public synchronized void info(String message) {
        write("INFO", message);
    }

    /** Something unusual that did not stop a payslip, e.g. 0 hours worked. */
    public synchronized void warn(String message) {
        warnings++;
        write("WARN", message);
    }

    /** A CSV row that was skipped, with the reason. */
    public synchronized void reject(String file, int line, String reason) {
        rejects++;
        write("REJECT", file + " line " + line + ": " + reason);
    }

    /** A problem that stopped one employee's payslip, e.g. no timesheet. */
    public synchronized void error(String message) {
        rejects++;
        write("ERROR", message);
    }

    public synchronized int getRejects() {
        return rejects;
    }

    public synchronized int getWarnings() {
        return warnings;
    }

    /** Zeroes the counters at the start of a new load or pay run. The file itself is kept. */
    public synchronized void resetCounts() {
        rejects = 0;
        warnings = 0;
    }

    /** Only ever called from inside a synchronized method, so one line is written at a time. */
    private void write(String level, String message) {
        String line = LocalDateTime.now().format(TIME) + " [" + level + "] " + message + System.lineSeparator();
        try {
            Path parent = logFile.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(logFile, line, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.err.println("could not write to " + logFile + ": " + e.getMessage() + " | " + line.strip());
        }
    }
}
