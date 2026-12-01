package simplepayrollsystem.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static simplepayrollsystem.TestData.hours;
import static simplepayrollsystem.TestData.money;
import static simplepayrollsystem.TestData.salaried;

import org.junit.Test;
import simplepayrollsystem.payroll.PayRules;

/** Salaried pay: the fixed monthly salary, never any overtime. */
public class SalariedEmployeeTest {

    private final PayRules rules = new PayRules();

    @Test
    public void earnsTheSalaryWithNoOvertime() {
        Earnings e = salaried("EMP-0002", "28000.00").calculateEarnings(null, rules);
        assertEquals(money("28000.00"), e.getOrdinaryPay());
        assertEquals(money("0.00"), e.getOvertimePay());
    }

    @Test
    public void hoursWorkedMakeNoDifference() {
        SalariedEmployee e = salaried("EMP-0002", "28000.00");
        assertEquals(e.calculateEarnings(null, rules).getGross(),
                e.calculateEarnings(hours("EMP-0002", "300"), rules).getGross());
    }

    @Test(expected = IllegalArgumentException.class)
    public void salaryMustBePositive() {
        salaried("EMP-0017", "-5000.00");
    }

    @Test
    public void doesNotNeedATimesheet() {
        SalariedEmployee e = salaried("EMP-0002", "28000.00");
        assertFalse(e.needsTimesheet());
        assertEquals("SALARIED", e.getType());
    }
}
