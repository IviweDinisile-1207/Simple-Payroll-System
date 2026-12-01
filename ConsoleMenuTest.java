package simplepayrollsystem.ui;

import static org.junit.Assert.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import simplepayrollsystem.output.PayrollLogger;
import simplepayrollsystem.payroll.PayRules;
import simplepayrollsystem.payroll.PayrollService;

/**
 * Drives the text menu with typed answers, one per line, and reads what it
 * printed. Possible because ConsoleMenu takes its input and output streams as
 * parameters instead of using System.in and System.out directly.
 *
 * The window (PayrollFrame) is tested by hand; see docs/TESTING.md.
 */
public class ConsoleMenuTest {

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    private PayrollService service;

    @Before
    public void setUp() throws IOException {
        Path out = tmp.newFolder("output").toPath();
        service = new PayrollService(new PayRules(), new PayrollLogger(out.resolve("payroll.log")), out, 4);
    }

    /** Types each line into the menu and returns everything it printed. */
    private String type(String... lines) {
        String input = String.join("\n", lines) + "\n";
        ByteArrayOutputStream printed = new ByteArrayOutputStream();
        new ConsoleMenu(service, new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(printed, true, StandardCharsets.UTF_8)).start();
        return printed.toString(StandardCharsets.UTF_8);
    }

    @Test
    public void aWholePayRunFromTheMenu() {
        String out = type(
                "1", "data/valid/employees.csv",
                "2", "data/valid/timesheets.csv", "2026-09",
                "3",
                "4", "emp-0006",
                "0");
        assertTrue(out.contains("12 employees loaded"));
        assertTrue(out.contains("7 timesheets loaded for 2026-09"));
        assertTrue(out.contains("Total net pay: R 211,253.89"));
        assertTrue(out.contains("NET PAY        R      11,499.68")); // lower-case ID still found
        assertTrue(out.contains("Goodbye."));
    }

    @Test
    public void loadingBadDataSaysHowManyRowsWereRejected() {
        String out = type("1", "data/edge-cases/employees.csv", "0");
        assertTrue(out.contains("5 employees loaded; 10 rows rejected, 0 warnings"));
    }

    @Test
    public void aBadMonthIsAskedForAgain() {
        String out = type("2", "data/valid/timesheets.csv", "2026-9", "2026-09", "0");
        assertTrue(out.contains("month '2026-9' must look like 2026-09"));
        assertTrue(out.contains("7 timesheets loaded for 2026-09"));
    }

    @Test
    public void runningWithNoEmployeesExplainsWhatToDo() {
        assertTrue(type("3", "0").contains("Load employees first"));
    }

    @Test
    public void aMissingFileIsReportedNotACrash() {
        assertTrue(type("1", "data/nope.csv", "0").contains("Could not read or write a file"));
    }

    @Test
    public void anUnknownChoiceIsExplained() {
        assertTrue(type("42", "0").contains("Please choose a number from the menu."));
    }

    @Test
    public void runningOutOfInputEndsTheMenuCleanly() {
        assertTrue(type("1").contains("Goodbye.")); // input ends mid-question
    }
}
