package simplepayrollsystem.output;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class PayrollLoggerTest {

    /** e.g. "2026-09-26 21:27:43 [REJECT] employees.csv line 5: ..." */
    private static final Pattern LINE = Pattern.compile("^\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2} \\[(INFO|WARN|REJECT|ERROR)\\] .+$");

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    private Path logFile;
    private PayrollLogger logger;

    @Before
    public void setUp() {
        logFile = tmp.getRoot().toPath().resolve("logs").resolve("payroll.log"); // folder does not exist yet
        logger = new PayrollLogger(logFile);
    }

    @Test
    public void writesTimestampedLinesAndCreatesTheFolder() throws IOException {
        logger.reject("employees.csv", 5, "hourlyRate 'abc' is not a number");
        List<String> lines = Files.readAllLines(logFile);
        assertEquals(1, lines.size());
        assertTrue(lines.get(0), LINE.matcher(lines.get(0)).matches());
        assertTrue(lines.get(0).endsWith("[REJECT] employees.csv line 5: hourlyRate 'abc' is not a number"));
    }

    @Test
    public void countsRejectsAndWarnings() {
        logger.info("started");
        logger.warn("0 hours");
        logger.reject("t.csv", 2, "bad");
        logger.error("not paid");
        assertEquals(2, logger.getRejects()); // reject + error
        assertEquals(1, logger.getWarnings());
        logger.resetCounts();
        assertEquals(0, logger.getRejects());
        assertEquals(0, logger.getWarnings());
    }

    @Test
    public void manyThreadsWritingAtOnceNeverMixUpLinesOrCounts() throws Exception {
        int threads = 8, each = 500;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        for (int t = 0; t < threads; t++) {
            int id = t;
            pool.submit(() -> {
                for (int i = 0; i < each; i++) {
                    if (i % 2 == 0) {
                        logger.reject("employees.csv", i, "thread " + id + " row " + i);
                    } else {
                        logger.warn("thread " + id + " warning " + i);
                    }
                }
            });
        }
        pool.shutdown();
        assertTrue(pool.awaitTermination(1, TimeUnit.MINUTES));

        List<String> lines = Files.readAllLines(logFile);
        assertEquals(threads * each, lines.size());
        for (String line : lines) {
            assertTrue("mixed-up line: " + line, LINE.matcher(line).matches());
        }
        assertEquals(threads * each / 2, logger.getRejects());
        assertEquals(threads * each / 2, logger.getWarnings());
    }

    @Test
    public void aLogThatCannotBeWrittenDoesNotStopTheProgram() throws IOException {
        Path aFile = tmp.newFile("not-a-folder").toPath();
        PayrollLogger broken = new PayrollLogger(aFile.resolve("payroll.log")); // parent is a file

        PrintStream realErr = System.err;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setErr(new PrintStream(captured, true, StandardCharsets.UTF_8));
        try {
            broken.warn("goes nowhere"); // must not throw
        } finally {
            System.setErr(realErr);
        }
        assertTrue(captured.toString(StandardCharsets.UTF_8).contains("could not write"));
        assertEquals(1, broken.getWarnings());
    }
}
