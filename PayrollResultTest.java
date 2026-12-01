package simplepayrollsystem.payroll;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static simplepayrollsystem.TestData.SEP;
import static simplepayrollsystem.TestData.money;
import static simplepayrollsystem.TestData.salaried;

import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import simplepayrollsystem.model.Payslip;

public class PayrollResultTest {

    private final PayCalculator calculator = new PayCalculator();
    private final PayRules rules = new PayRules();

    private List<Payslip> threeSlips() {
        List<Payslip> slips = new ArrayList<>();
        slips.add(calculator.createPayslip(salaried("EMP-0002", "28000.00"), null, SEP, rules)); // net 22782.88
        slips.add(calculator.createPayslip(salaried("EMP-0005", "15500.00"), null, SEP, rules)); // net 12555.00
        slips.add(calculator.createPayslip(salaried("EMP-0008", "42000.00"), null, SEP, rules)); // net 34262.88
        return slips;
    }

    @Test
    public void totalsAddUpEveryPayslip() {
        PayrollResult r = new PayrollResult(SEP, threeSlips(), 0, 0);
        assertEquals(money("85500.00"), r.totalGross());
        assertEquals(money("509.24"), r.totalUif());
        assertEquals(money("15390.00"), r.totalTax());
        assertEquals(money("69600.76"), r.totalNet());
        assertEquals(r.totalGross(), r.totalUif().add(r.totalTax()).add(r.totalNet()));
    }

    @Test
    public void highestAndLowestNet() {
        PayrollResult r = new PayrollResult(SEP, threeSlips(), 0, 0);
        assertEquals("EMP-0008", r.highestNet().get().getEmployeeId());
        assertEquals("EMP-0005", r.lowestNet().get().getEmployeeId());
    }

    @Test
    public void anEmptyRunHasZeroTotalsAndNoHighest() {
        PayrollResult r = new PayrollResult(SEP, List.of(), 0, 0);
        assertEquals(money("0.00"), r.totalNet());
        assertTrue(r.highestNet().isEmpty());
        assertTrue(r.lowestNet().isEmpty());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void payslipListIsReadOnly() {
        new PayrollResult(SEP, threeSlips(), 0, 0).getPayslips().clear();
    }

    @Test
    public void changingTheOriginalListDoesNotChangeTheResult() {
        List<Payslip> slips = threeSlips();
        PayrollResult r = new PayrollResult(SEP, slips, 0, 0);
        slips.clear();
        assertEquals(3, r.getPayslipCount());
    }

    @Test(expected = IllegalArgumentException.class)
    public void countsCannotBeNegative() {
        new PayrollResult(SEP, List.of(), -1, 0);
    }
}
