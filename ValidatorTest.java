package simplepayrollsystem.input;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static simplepayrollsystem.TestData.SEP;
import static simplepayrollsystem.TestData.money;

import java.time.YearMonth;
import org.junit.Test;

public class ValidatorTest {

    /** Runs a check that must fail, and returns its message so the test can read it. */
    private interface Check {
        void run() throws ValidationException;
    }

    private static String reasonFor(Check check) {
        try {
            check.run();
        } catch (ValidationException e) {
            return e.getMessage();
        }
        fail("expected a ValidationException");
        return null;
    }

    // ── employee ID ──

    @Test
    public void acceptsAWellFormedId() throws ValidationException {
        assertEquals("EMP-0042", Validator.requireId("EMP-0042"));
    }

    @Test
    public void refusesBadIds() {
        assertEquals("employeeId 'EMP14' must look like EMP-0042", reasonFor(() -> Validator.requireId("EMP14")));
        assertTrue(reasonFor(() -> Validator.requireId("emp-0042")).contains("must look like"));
        assertTrue(reasonFor(() -> Validator.requireId("EMP-00420")).contains("must look like"));
        assertEquals("employeeId is empty", reasonFor(() -> Validator.requireId("")));
    }

    // ── money ──

    @Test
    public void acceptsPositiveAmounts() throws ValidationException {
        assertEquals(money("80.00"), Validator.requirePositiveMoney("80.00", "hourlyRate"));
        assertEquals(money("80"), Validator.requirePositiveMoney("80", "hourlyRate"));
    }

    @Test
    public void refusesAmountsThatAreNotPositive() {
        assertEquals("hourlyRate must be more than 0, but was 0.00",
                reasonFor(() -> Validator.requirePositiveMoney("0.00", "hourlyRate")));
        assertEquals("monthlySalary must be more than 0, but was -5000.00",
                reasonFor(() -> Validator.requirePositiveMoney("-5000.00", "monthlySalary")));
    }

    @Test
    public void refusesThingsThatAreNotPlainNumbers() {
        assertEquals("hourlyRate 'abc' is not a number", reasonFor(() -> Validator.requirePositiveMoney("abc", "hourlyRate")));
        assertTrue(reasonFor(() -> Validator.requirePositiveMoney("1E3", "x")).contains("is not a number"));
        assertTrue(reasonFor(() -> Validator.requirePositiveMoney("R80", "x")).contains("is not a number"));
        assertTrue(reasonFor(() -> Validator.requirePositiveMoney("80,00", "x")).contains("is not a number"));
    }

    @Test
    public void refusesMoreThanTwoDecimalPlaces() {
        assertTrue(reasonFor(() -> Validator.requirePositiveMoney("50.005", "x")).contains("more than 2 decimal places"));
    }

    // ── hours ──

    @Test
    public void acceptsHoursFromZeroToTheWholeMonth() throws ValidationException {
        assertEquals(0, Validator.requireHours("0", SEP).signum());
        assertEquals(money("172.5"), Validator.requireHours("172.5", SEP));
        assertEquals(720, Validator.requireHours("720", SEP).intValue()); // 30 days × 24
    }

    @Test
    public void refusesImpossibleHours() {
        assertEquals("hoursWorked must not be negative, but was -8", reasonFor(() -> Validator.requireHours("-8", SEP)));
        assertEquals("hoursWorked 800 is more than 2026-09 has (720 h)", reasonFor(() -> Validator.requireHours("800", SEP)));
        assertEquals("hoursWorked 'twelve' is not a number", reasonFor(() -> Validator.requireHours("twelve", SEP)));
    }

    @Test
    public void theLimitFollowsTheLengthOfTheMonth() {
        YearMonth february = YearMonth.of(2026, 2); // 28 days = 672 h
        assertTrue(reasonFor(() -> Validator.requireHours("672.5", february)).contains("(672 h)"));
    }

    // ── month ──

    @Test
    public void acceptsYearDashMonth() throws ValidationException {
        assertEquals(SEP, Validator.requireMonth("2026-09"));
    }

    @Test
    public void refusesOtherMonthFormats() {
        assertEquals("month '09/2026' must look like 2026-09", reasonFor(() -> Validator.requireMonth("09/2026")));
        assertTrue(reasonFor(() -> Validator.requireMonth("2026-9")).contains("must look like"));
        assertEquals("month '2026-13' is not a real month", reasonFor(() -> Validator.requireMonth("2026-13")));
    }

    // ── text ──

    @Test
    public void requireTextAndRequireEmpty() throws ValidationException {
        assertEquals("Sipho", Validator.requireText("Sipho", "name"));
        assertEquals("name is empty", reasonFor(() -> Validator.requireText("", "name")));
        Validator.requireEmpty("", "monthlySalary", "for an HOURLY employee"); // no exception
        assertEquals("hourlyRate must be empty for a SALARIED employee, but was '150.00'",
                reasonFor(() -> Validator.requireEmpty("150.00", "hourlyRate", "for a SALARIED employee")));
    }
}
