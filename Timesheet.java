package simplepayrollsystem.model;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Objects;

/**
 * One hourly employee's hours for one month. Its ID is the employee's ID, so
 * the repository can find "the timesheet for EMP-0042" in one lookup.
 */
public class Timesheet implements Identifiable {

    private final String employeeId;
    private final YearMonth month;
    private final BigDecimal hoursWorked;

    public Timesheet(String employeeId, YearMonth month, BigDecimal hoursWorked) {
        this.employeeId = Objects.requireNonNull(employeeId, "employeeId must not be null");
        this.month = Objects.requireNonNull(month, "month must not be null");
        Objects.requireNonNull(hoursWorked, "hoursWorked must not be null");
        if (hoursWorked.signum() < 0) {
            throw new IllegalArgumentException("hoursWorked must not be negative, was " + hoursWorked);
        }
        this.hoursWorked = hoursWorked; // 0 is allowed: a R0.00 payslip (DECISIONS.md)
    }

    @Override
    public String getId() {
        return employeeId;
    }

    public YearMonth getMonth() {
        return month;
    }

    public BigDecimal getHoursWorked() {
        return hoursWorked;
    }

    @Override
    public String toString() {
        return employeeId + " " + month + ": " + hoursWorked.toPlainString() + " h";
    }
}
