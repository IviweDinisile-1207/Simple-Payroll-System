package simplepayrollsystem.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static simplepayrollsystem.TestData.SEP;
import static simplepayrollsystem.TestData.hourly;
import static simplepayrollsystem.TestData.hours;
import static simplepayrollsystem.TestData.money;
import static simplepayrollsystem.TestData.salaried;

import java.util.ArrayList;
import java.util.List;
import org.junit.Test;

public class PayslipTest {

    private static Payslip slip(String id, String gross, String uif, String tax) {
        return new Payslip(salaried(id, gross), null, SEP,
                new Earnings(money(gross), money("0.00")), money(uif), money(tax));
    }

    @Test
    public void netIsGrossMinusUifMinusTax() {
        Payslip p = slip("EMP-0002", "28000.00", "177.12", "5040.00");
        assertEquals(money("22782.88"), p.getNet());
    }

    @Test
    public void grossIsOrdinaryPlusOvertime() {
        Payslip p = new Payslip(hourly("EMP-0001", "80.00"), hours("EMP-0001", "210"), SEP,
                new Earnings(money("15600.00"), money("1800.00")), money("174.00"), money("3132.00"));
        assertEquals(money("17400.00"), p.getGross());
        assertEquals(money("210"), p.getHoursWorked());
    }

    @Test
    public void salariedPayslipShowsNoHours() {
        Payslip p = slip("EMP-0002", "28000.00", "177.12", "5040.00");
        assertNull(p.getHoursWorked());
        assertFalse(p.toText().contains("Hours worked"));
    }

    @Test
    public void textLayoutLinesUpTheAmounts() {
        String text = slip("EMP-0002", "28000.00", "177.12", "5040.00").toText();
        assertTrue(text.startsWith("PAYSLIP  2026-09"));
        assertTrue(text.contains("GROSS PAY      R      28,000.00"));
        assertTrue(text.contains("UIF            R        -177.12"));
        assertTrue(text.contains("NET PAY        R      22,782.88"));
    }

    @Test
    public void byNetPutsTheHighestFirstAndBreaksTiesById() {
        List<Payslip> list = new ArrayList<>(List.of(
                slip("EMP-0005", "15500.00", "155.00", "2790.00"),
                slip("EMP-0009", "42000.00", "177.12", "7560.00"),
                slip("EMP-0008", "42000.00", "177.12", "7560.00")));
        list.sort(Payslip.BY_NET);
        assertEquals("EMP-0008", list.get(0).getEmployeeId()); // tie: lower ID first
        assertEquals("EMP-0009", list.get(1).getEmployeeId());
        assertEquals("EMP-0005", list.get(2).getEmployeeId());
    }
}
