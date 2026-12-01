package simplepayrollsystem;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.YearMonth;
import simplepayrollsystem.model.HourlyEmployee;
import simplepayrollsystem.model.SalariedEmployee;
import simplepayrollsystem.model.Timesheet;

/**
 * Small helpers shared by the tests, so each test reads as the rule it checks
 * rather than as object construction.
 *
 * Tests run from the project folder (NetBeans' default), so the sample data is
 * found at data/valid and data/edge-cases.
 */
public final class TestData {

    public static final YearMonth SEP = YearMonth.of(2026, 9);
    public static final Path VALID = Paths.get("data", "valid");
    public static final Path EDGE = Paths.get("data", "edge-cases");

    private TestData() {
    }

    /** Money written as it appears on a payslip, e.g. money("14094.00"). */
    public static BigDecimal money(String amount) {
        return new BigDecimal(amount);
    }

    public static HourlyEmployee hourly(String id, String rate) {
        return new HourlyEmployee(id, "Name " + id, "Stores", money(rate));
    }

    public static SalariedEmployee salaried(String id, String salary) {
        return new SalariedEmployee(id, "Name " + id, "Finance", money(salary));
    }

    /** A September timesheet. */
    public static Timesheet hours(String id, String hoursWorked) {
        return new Timesheet(id, SEP, new BigDecimal(hoursWorked));
    }
}
