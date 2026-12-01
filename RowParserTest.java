package simplepayrollsystem.input;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static simplepayrollsystem.TestData.SEP;
import static simplepayrollsystem.TestData.money;

import org.junit.Test;
import simplepayrollsystem.model.Employee;
import simplepayrollsystem.model.HourlyEmployee;
import simplepayrollsystem.model.SalariedEmployee;
import simplepayrollsystem.model.Timesheet;

/** Both row parsers. Rows are given already split and trimmed, as CsvFileReader passes them. */
public class RowParserTest {

    private final EmployeeRowParser employees = new EmployeeRowParser();
    private final TimesheetRowParser timesheets = new TimesheetRowParser();

    private static String[] row(String csv) {
        return csv.split(",", -1);
    }

    private String employeeReason(String csv) {
        try {
            employees.parse(row(csv));
        } catch (ValidationException e) {
            return e.getMessage();
        }
        fail("expected the row to be rejected: " + csv);
        return null;
    }

    @Test
    public void hourlyRowBecomesAnHourlyEmployee() throws ValidationException {
        Employee e = employees.parse(row("EMP-0001,Sipho Ndlovu,Warehouse,HOURLY,80.00,"));
        assertTrue(e instanceof HourlyEmployee);
        assertEquals(money("80.00"), ((HourlyEmployee) e).getHourlyRate());
        assertEquals("Sipho Ndlovu", e.getName());
    }

    @Test
    public void salariedRowBecomesASalariedEmployee() throws ValidationException {
        Employee e = employees.parse(row("EMP-0002,Thandi Mokoena,Finance,SALARIED,,28000.00"));
        assertTrue(e instanceof SalariedEmployee);
        assertEquals(money("28000.00"), ((SalariedEmployee) e).getMonthlySalary());
    }

    @Test
    public void typeIsNotCaseSensitive() throws ValidationException {
        assertTrue(employees.parse(row("EMP-0030,A,B,hourly,50.00,")) instanceof HourlyEmployee);
    }

    @Test
    public void rowsThatBreakTheRulesAreRejectedWithAReason() {
        assertEquals("type 'CONTRACT' must be HOURLY or SALARIED", employeeReason("EMP-0016,Themba Nkosi,Stores,CONTRACT,90.00,"));
        assertEquals("name is empty", employeeReason("EMP-0015,,Stores,HOURLY,70.00,"));
        assertEquals("hourlyRate is empty", employeeReason("EMP-0018,Riaan Pretorius,Warehouse,HOURLY,,18000.00"));
        assertEquals("hourlyRate must be empty for a SALARIED employee, but was '150.00'",
                employeeReason("EMP-0019,Palesa Mofokeng,IT,SALARIED,150.00,30000.00"));
    }

    @Test
    public void timesheetRowBecomesATimesheet() throws ValidationException {
        Timesheet t = timesheets.parse(row("EMP-0001,2026-09,210"));
        assertEquals("EMP-0001", t.getId());
        assertEquals(SEP, t.getMonth());
        assertEquals(money("210"), t.getHoursWorked());
    }

    @Test(expected = ValidationException.class)
    public void timesheetWithImpossibleHoursIsRejected() throws ValidationException {
        timesheets.parse(row("EMP-0023,2026-09,800"));
    }

    @Test
    public void columnCountsMatchTheFiles() {
        assertEquals(6, employees.expectedColumns());
        assertEquals(3, timesheets.expectedColumns());
    }
}
