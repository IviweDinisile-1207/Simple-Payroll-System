package simplepayrollsystem.payroll;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static simplepayrollsystem.TestData.EDGE;
import static simplepayrollsystem.TestData.SEP;
import static simplepayrollsystem.TestData.VALID;
import static simplepayrollsystem.TestData.money;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import simplepayrollsystem.model.Payslip;
import simplepayrollsystem.output.PayrollLogger;

/**
 * Whole pay runs on the real sample files, end to end. Output goes to a
 * temporary folder that JUnit deletes afterwards, so the tests leave no files.
 */
public class PayrollServiceTest {

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    private Path out;

    @Before
    public void setUp() throws IOException {
        out = tmp.newFolder("output").toPath();
    }

    private PayrollService service(int threads) {
        return new PayrollService(new PayRules(), new PayrollLogger(out.resolve("payroll.log")), out, threads);
    }

    private PayrollService loaded(Path dataDir, int threads) throws IOException {
        PayrollService s = service(threads);
        s.loadEmployees(dataDir.resolve("employees.csv"));
        s.loadTimesheets(dataDir.resolve("timesheets.csv"), SEP);
        return s;
    }

    private static List<String> ids(PayrollResult r) {
        return r.getPayslips().stream().map(Payslip::getEmployeeId).collect(Collectors.toList());
    }

    @Test
    public void validRunPaysEveryoneWithTheExpectedTotals() throws IOException {
        PayrollResult r = loaded(VALID, 4).runPayroll(SEP);
        assertEquals(12, r.getPayslipCount());
        assertEquals(0, r.getRejectedRows());
        assertEquals(0, r.getWarnings());
        assertEquals(money("259973.13"), r.totalGross());
        assertEquals(money("211253.89"), r.totalNet());
    }

    @Test
    public void validRunSavesTwelvePayslipsAndTheReport() throws IOException {
        loaded(VALID, 4).runPayroll(SEP);
        try (Stream<Path> files = Files.list(out.resolve("payslips").resolve("2026-09"))) {
            assertEquals(12, files.count());
        }
        String report = Files.readString(out.resolve("reports").resolve("summary_2026-09.txt"));
        assertTrue(report.contains("211,253.89"));
    }

    @Test
    public void edgeCaseRunPaysExactlyTheFourPredictedEmployees() throws IOException {
        PayrollResult r = loaded(EDGE, 4).runPayroll(SEP);
        assertEquals(List.of("EMP-0001", "EMP-0002", "EMP-0003", "EMP-0021"), ids(r));
    }

    @Test
    public void edgeCaseRunCountsEveryProblem() throws IOException {
        PayrollResult r = loaded(EDGE, 4).runPayroll(SEP);
        // 10 bad employee rows + 5 bad timesheet rows + EMP-0099 unknown + EMP-0023 unpaid
        assertEquals(17, r.getRejectedRows());
        // August row set aside + salaried EMP-0002's timesheet + EMP-0003's 0 hours
        assertEquals(3, r.getWarnings());
    }

    @Test
    public void edgeCaseLogExplainsWhyEmp0023WasNotPaid() throws IOException {
        loaded(EDGE, 4).runPayroll(SEP);
        String log = Files.readString(out.resolve("payroll.log"));
        assertTrue(log.contains("EMP-0023 (Lindiwe Cele) not paid: hourly, but no 2026-09 timesheet"));
        assertTrue(log.contains("timesheet for EMP-0099 ignored: no such employee"));
    }

    @Test
    public void runningTwiceGivesTheSameResultWithoutDoubleCounting() throws IOException {
        PayrollService s = loaded(EDGE, 4);
        PayrollResult first = s.runPayroll(SEP);
        PayrollResult second = s.runPayroll(SEP);
        assertEquals(ids(first), ids(second));
        assertEquals(first.getRejectedRows(), second.getRejectedRows());
        assertEquals(first.getWarnings(), second.getWarnings());
    }

    @Test
    public void oneThreadAndEightThreadsProduceIdenticalPayslips() throws IOException {
        PayrollResult single = loaded(VALID, 1).runPayroll(SEP);
        PayrollResult parallel = loaded(VALID, 8).runPayroll(SEP);
        for (int i = 0; i < single.getPayslipCount(); i++) {
            assertEquals(single.getPayslips().get(i).toText(), parallel.getPayslips().get(i).toText());
        }
    }

    @Test
    public void findPayslipUsesTheLastRun() throws IOException {
        PayrollService s = loaded(VALID, 4);
        assertTrue("nothing before a run", s.findPayslip("EMP-0006").isEmpty());
        s.runPayroll(SEP);
        assertEquals(money("11499.68"), s.findPayslip("EMP-0006").get().getNet());
        assertTrue(s.findPayslip("EMP-0099").isEmpty());
    }

    @Test(expected = IllegalStateException.class)
    public void refusesToRunAMonthWhoseTimesheetsAreNotLoaded() throws IOException {
        loaded(VALID, 4).runPayroll(YearMonth.of(2026, 10));
    }

    @Test
    public void noEmployeesMeansNoPayslipsAndNoCrash() throws IOException {
        assertEquals(0, service(4).runPayroll(SEP).getPayslipCount());
    }

    @Test
    public void savedStaffListPaysTheSameAfterLoadingIt() throws IOException {
        PayrollService first = loaded(VALID, 4);
        BigDecimal expected = first.runPayroll(SEP).totalNet();
        Path staff = out.resolve("staff.ser");
        first.saveStaff(staff);

        PayrollService second = service(4);
        assertEquals(12, second.loadStaff(staff));
        second.loadTimesheets(VALID.resolve("timesheets.csv"), SEP);
        assertEquals(expected, second.runPayroll(SEP).totalNet());
    }
}
