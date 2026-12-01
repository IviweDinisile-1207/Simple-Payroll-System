package simplepayrollsystem.model;

import java.math.BigDecimal;
import java.util.Objects;
import simplepayrollsystem.payroll.PayRules;

/**
 * An employee paid for the hours they work. Hours up to the monthly ordinary
 * limit are paid at the normal rate; every hour beyond it is overtime.
 */
public class HourlyEmployee extends Employee {

    private static final long serialVersionUID = 1L;

    private final BigDecimal hourlyRate;

    public HourlyEmployee(String employeeId, String name, String department, BigDecimal hourlyRate) {
        super(employeeId, name, department);
        Objects.requireNonNull(hourlyRate, "hourlyRate must not be null");
        if (hourlyRate.signum() <= 0) {
            throw new IllegalArgumentException("hourlyRate must be positive, was " + hourlyRate);
        }
        this.hourlyRate = hourlyRate;
    }

    public BigDecimal getHourlyRate() {
        return hourlyRate;
    }

    /**
     * ordinary pay = min(hours, ordinaryHours) × rate
     * overtime pay = max(hours − ordinaryHours, 0) × rate × overtimeMultiplier
     * Each amount is rounded to cents because each appears on the payslip.
     */
    @Override
    public Earnings calculateEarnings(Timesheet timesheet, PayRules rules) {
        Objects.requireNonNull(rules, "rules must not be null");
        if (timesheet == null) {
            throw new IllegalArgumentException("hourly employee " + getId() + " has no timesheet");
        }
        if (!timesheet.getId().equals(getId())) {
            throw new IllegalArgumentException("timesheet for " + timesheet.getId()
                    + " given to employee " + getId());
        }

        BigDecimal hours = timesheet.getHoursWorked();
        BigDecimal ordinaryHours = hours.min(rules.getOrdinaryHours());
        BigDecimal overtimeHours = hours.subtract(ordinaryHours); // never negative

        BigDecimal ordinaryPay = PayRules.round(ordinaryHours.multiply(hourlyRate));
        BigDecimal overtimePay = PayRules.round(
                overtimeHours.multiply(hourlyRate).multiply(rules.getOvertimeMultiplier()));

        return new Earnings(ordinaryPay, overtimePay);
    }

    @Override
    public boolean needsTimesheet() {
        return true;
    }

    @Override
    public String getType() {
        return "HOURLY";
    }
}
