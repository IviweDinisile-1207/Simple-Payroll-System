package simplepayrollsystem.model;

import java.io.Serializable;
import java.util.Objects;
import simplepayrollsystem.payroll.PayRules;

/**
 * What every staff member has in common. Abstract because there is no such
 * thing as "just an employee": each one is either hourly or salaried, and each
 * type answers {@link #calculateEarnings} in its own way (polymorphism).
 *
 * Serializable so the staff list can be saved to disk between runs.
 */
public abstract class Employee implements Identifiable, Serializable {

    private static final long serialVersionUID = 1L;

    private final String employeeId;
    private final String name;
    private final String department;

    protected Employee(String employeeId, String name, String department) {
        this.employeeId = requireText(employeeId, "employeeId");
        this.name = requireText(name, "name");
        this.department = requireText(department, "department");
    }

    @Override
    public String getId() {
        return employeeId;
    }

    public String getName() {
        return name;
    }

    public String getDepartment() {
        return department;
    }

    /**
     * Works out this month's ordinary and overtime pay.
     *
     * @param timesheet this employee's hours for the month; salaried staff
     *                  ignore it, so it may be {@code null} for them
     * @param rules     the company pay rules (ordinary hours, overtime rate)
     * @return the earnings before any deductions
     */
    public abstract Earnings calculateEarnings(Timesheet timesheet, PayRules rules);

    /** @return true if this employee cannot be paid without a timesheet */
    public abstract boolean needsTimesheet();

    /** @return "HOURLY" or "SALARIED", as written in employees.csv */
    public abstract String getType();

    @Override
    public String toString() {
        return getType() + " " + employeeId + " (" + name + ", " + department + ")";
    }

    /**
     * Guards the object's own invariants. User-facing checks with friendly
     * messages happen earlier, in the input package; this only catches bugs.
     */
    protected static String requireText(String value, String field) {
        Objects.requireNonNull(value, field + " must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value;
    }
}
