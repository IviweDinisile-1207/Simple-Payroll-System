package simplepayrollsystem.input;

import java.math.BigDecimal;
import java.time.YearMonth;
import simplepayrollsystem.model.Timesheet;

/**
 * Turns a row of timesheets.csv into a Timesheet:
 *
 *   employeeId,month,hoursWorked
 *   EMP-0001,2026-09,210
 *
 * Only checks the row on its own. Whether the employee exists, is hourly, and
 * whether the month is the one being paid are PayrollService's questions,
 * because only it knows the employees and the pay month.
 */
public class TimesheetRowParser implements CsvRowParser<Timesheet> {

    private static final int ID = 0, MONTH = 1, HOURS = 2;

    @Override
    public Timesheet parse(String[] f) throws ValidationException {
        String id = Validator.requireId(f[ID]);
        YearMonth month = Validator.requireMonth(f[MONTH]);
        BigDecimal hours = Validator.requireHours(f[HOURS], month);
        return new Timesheet(id, month, hours);
    }

    @Override
    public int expectedColumns() {
        return 3;
    }
}
