package simplepayrollsystem.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static simplepayrollsystem.TestData.hourly;
import static simplepayrollsystem.TestData.hours;
import static simplepayrollsystem.TestData.money;

import org.junit.Test;
import simplepayrollsystem.payroll.PayRules;

/**
 * Hourly pay: the first 195 hours at the normal rate, every hour after that
 * at 1.5 × the rate. assertEquals on BigDecimal also checks the scale, so these
 * tests prove every amount is rounded to exactly two decimals.
 */
public class HourlyEmployeeTest {

    private final PayRules rules = new PayRules();

    @Test
    public void underOrdinaryHoursHasNoOvertime() {
        Earnings e = hourly("EMP-0003", "95.50").calculateEarnings(hours("EMP-0003", "160"), rules);
        assertEquals(money("15280.00"), e.getOrdinaryPay());
        assertEquals(money("0.00"), e.getOvertimePay());
    }

    @Test
    public void exactly195HoursIsAllOrdinary() {
        Earnings e = hourly("EMP-0004", "120.00").calculateEarnings(hours("EMP-0004", "195"), rules);
        assertEquals(money("23400.00"), e.getOrdinaryPay());
        assertEquals(money("0.00"), e.getOvertimePay());
    }

    @Test
    public void hour196IsOvertimeAndRoundsHalfUp() {
        // 1 h × 72.25 × 1.5 = 108.375, which must round up to 108.38
        Earnings e = hourly("EMP-0006", "72.25").calculateEarnings(hours("EMP-0006", "196"), rules);
        assertEquals(money("14088.75"), e.getOrdinaryPay());
        assertEquals(money("108.38"), e.getOvertimePay());
        assertEquals(money("14197.13"), e.getGross());
    }

    @Test
    public void overtimeIsPaidAtOneAndAHalfTimesTheRate() {
        Earnings e = hourly("EMP-0001", "80.00").calculateEarnings(hours("EMP-0001", "210"), rules);
        assertEquals(money("15600.00"), e.getOrdinaryPay());
        assertEquals(money("1800.00"), e.getOvertimePay()); // 15 h × 80 × 1.5
    }

    @Test
    public void decimalHoursArePaidExactly() {
        Earnings e = hourly("EMP-0010", "68.40").calculateEarnings(hours("EMP-0010", "172.5"), rules);
        assertEquals(money("11799.00"), e.getGross());
    }

    @Test
    public void zeroHoursEarnsNothing() {
        Earnings e = hourly("EMP-0003", "95.50").calculateEarnings(hours("EMP-0003", "0"), rules);
        assertEquals(money("0.00"), e.getGross());
    }

    @Test(expected = IllegalArgumentException.class)
    public void cannotBePaidWithoutATimesheet() {
        hourly("EMP-0023", "82.00").calculateEarnings(null, rules);
    }

    @Test(expected = IllegalArgumentException.class)
    public void cannotBePaidFromSomeoneElsesTimesheet() {
        hourly("EMP-0001", "80.00").calculateEarnings(hours("EMP-0002", "160"), rules);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rateMustBePositive() {
        hourly("EMP-0022", "0.00");
    }

    @Test(expected = IllegalArgumentException.class)
    public void nameMustNotBeBlank() {
        new HourlyEmployee("EMP-0015", " ", "Stores", money("70.00"));
    }

    @Test
    public void needsATimesheetAndReportsItsType() {
        HourlyEmployee e = hourly("EMP-0001", "80.00");
        assertTrue(e.needsTimesheet());
        assertEquals("HOURLY", e.getType());
    }
}
