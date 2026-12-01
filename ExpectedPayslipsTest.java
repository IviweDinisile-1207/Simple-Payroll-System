package simplepayrollsystem.payroll;

import static org.junit.Assert.assertEquals;
import static simplepayrollsystem.TestData.SEP;
import static simplepayrollsystem.TestData.hourly;
import static simplepayrollsystem.TestData.hours;
import static simplepayrollsystem.TestData.money;
import static simplepayrollsystem.TestData.salaried;

import java.util.Arrays;
import java.util.Collection;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;
import simplepayrollsystem.model.Employee;
import simplepayrollsystem.model.Payslip;
import simplepayrollsystem.model.Timesheet;

/**
 * The "Expected results" table in data/README.md, row by row. A parameterized
 * test: JUnit runs the one test method once for every row below, so each
 * employee shows up as its own pass or fail.
 *
 * These numbers were worked out independently of the Java code (in a separate
 * script), so a match means the program agrees with a second calculation.
 */
@RunWith(Parameterized.class)
public class ExpectedPayslipsTest {

    @Parameters(name = "{0} {1}")
    public static Collection<Object[]> rows() {
        return Arrays.asList(new Object[][]{
            // id,        type,   rate or salary, hours,   ordinary,   overtime,  gross,      uif,     tax,       net
            {"EMP-0001", "HOURLY",   "80.00",   "210",   "15600.00", "1800.00", "17400.00", "174.00", "3132.00", "14094.00"},
            {"EMP-0002", "SALARIED", "28000.00", null,   "28000.00", "0.00",    "28000.00", "177.12", "5040.00", "22782.88"},
            {"EMP-0003", "HOURLY",   "95.50",   "160",   "15280.00", "0.00",    "15280.00", "152.80", "2750.40", "12376.80"},
            {"EMP-0004", "HOURLY",   "120.00",  "195",   "23400.00", "0.00",    "23400.00", "177.12", "4212.00", "19010.88"},
            {"EMP-0005", "SALARIED", "15500.00", null,   "15500.00", "0.00",    "15500.00", "155.00", "2790.00", "12555.00"},
            {"EMP-0006", "HOURLY",   "72.25",   "196",   "14088.75", "108.38",  "14197.13", "141.97", "2555.48", "11499.68"},
            {"EMP-0007", "SALARIED", "17712.00", null,   "17712.00", "0.00",    "17712.00", "177.12", "3188.16", "14346.72"},
            {"EMP-0008", "SALARIED", "42000.00", null,   "42000.00", "0.00",    "42000.00", "177.12", "7560.00", "34262.88"},
            {"EMP-0009", "HOURLY",   "110.00",  "230",   "21450.00", "5775.00", "27225.00", "177.12", "4900.50", "22147.38"},
            {"EMP-0010", "HOURLY",   "68.40",   "172.5", "11799.00", "0.00",    "11799.00", "117.99", "2123.82", "9557.19"},
            {"EMP-0011", "SALARIED", "35500.00", null,   "35500.00", "0.00",    "35500.00", "177.12", "6390.00", "28932.88"},
            {"EMP-0012", "HOURLY",   "65.00",   "184",   "11960.00", "0.00",    "11960.00", "119.60", "2152.80", "9687.60"},
        });
    }

    private final String id, type, pay, hoursWorked, ordinary, overtime, gross, uif, tax, net;

    public ExpectedPayslipsTest(String id, String type, String pay, String hoursWorked, String ordinary,
                                String overtime, String gross, String uif, String tax, String net) {
        this.id = id;
        this.type = type;
        this.pay = pay;
        this.hoursWorked = hoursWorked;
        this.ordinary = ordinary;
        this.overtime = overtime;
        this.gross = gross;
        this.uif = uif;
        this.tax = tax;
        this.net = net;
    }

    @Test
    public void payslipMatchesTheWorkedExample() {
        Employee e = type.equals("HOURLY") ? hourly(id, pay) : salaried(id, pay);
        Timesheet t = hoursWorked == null ? null : hours(id, hoursWorked);

        Payslip p = new PayCalculator().createPayslip(e, t, SEP, new PayRules());

        assertEquals("ordinary", money(ordinary), p.getOrdinaryPay());
        assertEquals("overtime", money(overtime), p.getOvertimePay());
        assertEquals("gross", money(gross), p.getGross());
        assertEquals("UIF", money(uif), p.getUif());
        assertEquals("tax", money(tax), p.getTax());
        assertEquals("net", money(net), p.getNet());
    }
}
