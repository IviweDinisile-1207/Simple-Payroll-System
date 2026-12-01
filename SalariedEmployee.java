package simplepayrollsystem.model;

import java.math.BigDecimal;
import java.util.Objects;
import simplepayrollsystem.payroll.PayRules;

/**
 * An employee paid a fixed amount every month. Salaried staff never earn
 * overtime (see docs/DECISIONS.md), so hours worked do not matter.
 */
public class SalariedEmployee extends Employee {

    private static final long serialVersionUID = 1L;

    private final BigDecimal monthlySalary;

    public SalariedEmployee(String employeeId, String name, String department, BigDecimal monthlySalary) {
        super(employeeId, name, department);
        Objects.requireNonNull(monthlySalary, "monthlySalary must not be null");
        if (monthlySalary.signum() <= 0) {
            throw new IllegalArgumentException("monthlySalary must be positive, was " + monthlySalary);
        }
        this.monthlySalary = monthlySalary;
    }

    public BigDecimal getMonthlySalary() {
        return monthlySalary;
    }

    /** The whole salary is ordinary pay. The timesheet is ignored and may be null. */
    @Override
    public Earnings calculateEarnings(Timesheet timesheet, PayRules rules) {
        return new Earnings(PayRules.round(monthlySalary), BigDecimal.ZERO.setScale(2));
    }

    @Override
    public boolean needsTimesheet() {
        return false;
    }

    @Override
    public String getType() {
        return "SALARIED";
    }
}
