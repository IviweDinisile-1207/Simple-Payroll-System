package simplepayrollsystem.payroll;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static simplepayrollsystem.TestData.SEP;
import static simplepayrollsystem.TestData.hourly;
import static simplepayrollsystem.TestData.hours;
import static simplepayrollsystem.TestData.money;
import static simplepayrollsystem.TestData.salaried;

import java.math.BigDecimal;
import java.time.YearMonth;
import org.junit.Test;
import simplepayrollsystem.model.Payslip;
import simplepayrollsystem.model.Timesheet;

/** The rules around the calculation; the numbers themselves are in ExpectedPayslipsTest. */
public class PayCalculatorTest {

    private final PayCalculator calculator = new PayCalculator();
    private final PayRules rules = new PayRules();

    @Test
    public void salariedTimesheetIsDroppedFromThePayslip() {
        Payslip p = calculator.createPayslip(salaried("EMP-0002", "28000.00"), hours("EMP-0002", "180"), SEP, rules);
        assertNull(p.getHoursWorked());
        assertEquals(money("22782.88"), p.getNet());
    }

    @Test(expected = IllegalArgumentException.class)
    public void timesheetForTheWrongMonthIsRefused() {
        Timesheet august = new Timesheet("EMP-0023", YearMonth.of(2026, 8), new BigDecimal("150"));
        calculator.createPayslip(hourly("EMP-0023", "82.00"), august, SEP, rules);
    }

    @Test(expected = IllegalArgumentException.class)
    public void hourlyEmployeeWithoutTimesheetIsRefused() {
        calculator.createPayslip(hourly("EMP-0023", "82.00"), null, SEP, rules);
    }

    @Test
    public void payslipIsForTheRequestedMonth() {
        Payslip p = calculator.createPayslip(salaried("EMP-0002", "28000.00"), null, SEP, rules);
        assertEquals(SEP, p.getMonth());
    }
}
