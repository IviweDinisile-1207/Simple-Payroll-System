package simplepayrollsystem.output;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static simplepayrollsystem.TestData.SEP;
import static simplepayrollsystem.TestData.hourly;
import static simplepayrollsystem.TestData.hours;
import static simplepayrollsystem.TestData.salaried;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import simplepayrollsystem.model.Payslip;
import simplepayrollsystem.payroll.PayCalculator;
import simplepayrollsystem.payroll.PayRules;
import simplepayrollsystem.payroll.PayrollResult;

/** PayslipWriter and ReportWriter. */
public class WritersTest {

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    private final PayCalculator calculator = new PayCalculator();
    private final PayRules rules = new PayRules();

    private List<Payslip> slips() {
        return List.of(
                calculator.createPayslip(hourly("EMP-0001", "80.00"), hours("EMP-0001", "210"), SEP, rules), // 14094.00
                calculator.createPayslip(salaried("EMP-0008", "42000.00"), null, SEP, rules),               // 34262.88
                calculator.createPayslip(salaried("EMP-0005", "15500.00"), null, SEP, rules));              // 12555.00
    }

    @Test
    public void payslipIsSavedUnderItsIdAndMonth() throws IOException {
        Path dir = tmp.getRoot().toPath().resolve("payslips");
        Path file = new PayslipWriter().write(slips().get(0), dir);
        assertEquals("payslip_EMP-0001_2026-09.txt", file.getFileName().toString());
        assertEquals(slips().get(0).toText(), Files.readString(file));
    }

    @Test
    public void savingAgainReplacesTheFile() throws IOException {
        Path dir = tmp.getRoot().toPath().resolve("payslips");
        PayslipWriter writer = new PayslipWriter();
        writer.write(slips().get(0), dir);
        writer.write(slips().get(0), dir);
        try (Stream<Path> files = Files.list(dir)) {
            assertEquals(1, files.count());
        }
    }

    @Test
    public void reportListsTotalsAndThePayslipsHighestNetFirst() {
        String report = new ReportWriter().toText(new PayrollResult(SEP, slips(), 3, 1));
        assertTrue(report.startsWith("PAYROLL SUMMARY  2026-09"));
        assertTrue(report.contains("Rows rejected:         3"));
        assertTrue(report.contains("Total net pay:         R      60,911.88"));
        assertTrue(report.contains("Highest net pay:       R      34,262.88   EMP-0008"));
        List<String> rows = report.lines().filter(l -> l.startsWith("EMP-")).collect(Collectors.toList());
        assertEquals(3, rows.size());
        assertTrue(rows.get(0).startsWith("EMP-0008"));
        assertTrue(rows.get(1).startsWith("EMP-0001"));
        assertTrue(rows.get(2).startsWith("EMP-0005"));
    }

    @Test
    public void reportOfAnEmptyMonthSaysSo() {
        String report = new ReportWriter().toText(new PayrollResult(SEP, List.of(), 0, 0));
        assertTrue(report.contains("No payslips were produced this month."));
    }

    @Test
    public void savedReportIsTheSameTextAsOnScreen() throws IOException {
        PayrollResult result = new PayrollResult(SEP, slips(), 0, 0);
        Path file = tmp.getRoot().toPath().resolve("reports").resolve("summary.txt");
        ReportWriter writer = new ReportWriter();
        writer.write(result, file);
        assertEquals(writer.toText(result), Files.readString(file));
    }
}
