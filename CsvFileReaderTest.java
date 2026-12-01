package simplepayrollsystem.input;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static simplepayrollsystem.TestData.EDGE;
import static simplepayrollsystem.TestData.VALID;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import simplepayrollsystem.model.Employee;
import simplepayrollsystem.model.Identifiable;
import simplepayrollsystem.model.Timesheet;
import simplepayrollsystem.output.PayrollLogger;

/** Reading the real sample files, and the file-level cases around them. */
public class CsvFileReaderTest {

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    private PayrollLogger logger;
    private Path logFile;

    @Before
    public void setUp() throws IOException {
        logFile = tmp.getRoot().toPath().resolve("payroll.log");
        logger = new PayrollLogger(logFile);
    }

    private List<Employee> readEmployees(Path file) throws IOException {
        return new CsvFileReader<Employee>(logger).read(file, new EmployeeRowParser(), Employee::getId);
    }

    private List<Timesheet> readTimesheets(Path file) throws IOException {
        return new CsvFileReader<Timesheet>(logger).read(file, new TimesheetRowParser(), t -> t.getId() + " " + t.getMonth());
    }

    private Path write(String name, String content) throws IOException {
        Path file = tmp.getRoot().toPath().resolve(name);
        Files.writeString(file, content, StandardCharsets.UTF_8);
        return file;
    }

    private String log() throws IOException {
        return Files.readString(logFile);
    }

    private static List<String> ids(List<? extends Identifiable> items) {
        return items.stream().map(Identifiable::getId).collect(Collectors.toList());
    }

    @Test
    public void validFilesLoadCompletely() throws IOException {
        assertEquals(12, readEmployees(VALID.resolve("employees.csv")).size());
        assertEquals(7, readTimesheets(VALID.resolve("timesheets.csv")).size());
        assertEquals(0, logger.getRejects());
        assertEquals(0, logger.getWarnings());
    }

    @Test
    public void edgeCaseEmployeesKeepExactlyTheGoodRows() throws IOException {
        List<Employee> staff = readEmployees(EDGE.resolve("employees.csv"));
        assertEquals(List.of("EMP-0001", "EMP-0002", "EMP-0003", "EMP-0021", "EMP-0023"), ids(staff));
        assertEquals(10, logger.getRejects());
    }

    @Test
    public void edgeCaseTimesheetsRejectFiveRows() throws IOException {
        assertEquals(5, readTimesheets(EDGE.resolve("timesheets.csv")).size());
        assertEquals(5, logger.getRejects());
    }

    @Test
    public void everyRejectIsLoggedWithItsLineNumberAndReason() throws IOException {
        readEmployees(EDGE.resolve("employees.csv"));
        String log = log();
        assertTrue(log.contains("[REJECT] employees.csv line 5: hourlyRate 'abc' is not a number"));
        assertTrue(log.contains("[REJECT] employees.csv line 7: duplicate of line 2 (EMP-0001); the first one is kept"));
        assertTrue(log.contains("[REJECT] employees.csv line 14: expected 6 columns but found 5"));
    }

    @Test
    public void valuesAreTrimmed() throws IOException {
        Employee e = readEmployees(EDGE.resolve("employees.csv")).get(3);
        assertEquals("EMP-0021", e.getId());
        assertEquals("Naledi Shabalala", e.getName());
    }

    @Test
    public void timesheetsForDifferentMonthsAreNotDuplicates() throws IOException {
        Path file = write("t.csv", "employeeId,month,hoursWorked\nEMP-0001,2026-08,150\nEMP-0001,2026-09,160\n");
        assertEquals(2, readTimesheets(file).size());
    }

    @Test
    public void blankLinesAreSkippedQuietly() throws IOException {
        Path file = write("t.csv", "employeeId,month,hoursWorked\n\nEMP-0001,2026-09,160\n   \n");
        assertEquals(1, readTimesheets(file).size());
        assertEquals(0, logger.getRejects());
    }

    @Test
    public void fileSavedFromExcelLoadsCleanly() throws IOException {
        // Excel adds an invisible byte-order mark and Windows line endings
        Path file = write("t.csv", "﻿employeeId,month,hoursWorked\r\nEMP-0001,2026-09,210\r\n");
        assertEquals(1, readTimesheets(file).size());
        assertEquals(0, logger.getWarnings());
    }

    @Test
    public void emptyFileGivesAWarningNotACrash() throws IOException {
        assertTrue(readTimesheets(write("t.csv", "")).isEmpty());
        assertEquals(1, logger.getWarnings());
    }

    @Test
    public void choosingTheWrongFileIsFlagged() throws IOException {
        assertTrue(readTimesheets(VALID.resolve("employees.csv")).isEmpty());
        assertEquals(1, logger.getWarnings()); // the header
        assertEquals(12, logger.getRejects()); // every row
        assertTrue(log().contains("is this the right file?"));
    }

    @Test(expected = NoSuchFileException.class)
    public void missingFileIsAnIOException() throws IOException {
        readTimesheets(tmp.getRoot().toPath().resolve("nope.csv"));
    }
}
