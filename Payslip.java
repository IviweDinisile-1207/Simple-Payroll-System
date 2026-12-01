package simplepayrollsystem.model;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.Locale;
import java.util.Objects;

/**
 * The finished result for one employee for one month. Immutable: it is built
 * once by PayCalculator and never changed, so it has no setters.
 *
 * Gross and net are worked out here rather than passed in, so a payslip can
 * never contain lines that fail to add up.
 */
public class Payslip {

    /** Highest net pay first; ties broken by ID so the order is always the same. */
    public static final Comparator<Payslip> BY_NET =
            Comparator.comparing(Payslip::getNet).reversed().thenComparing(Payslip::getEmployeeId);

    /** Alphabetical by employee ID; the order binary search needs. */
    public static final Comparator<Payslip> BY_ID = Comparator.comparing(Payslip::getEmployeeId);

    private final String employeeId;
    private final String name;
    private final String type;
    private final YearMonth month;
    private final BigDecimal hoursWorked; // null for salaried staff
    private final BigDecimal ordinaryPay;
    private final BigDecimal overtimePay;
    private final BigDecimal gross;
    private final BigDecimal uif;
    private final BigDecimal tax;
    private final BigDecimal net;

    /**
     * @param timesheet may be null (salaried staff)
     * @param uif       already rounded to cents
     * @param tax       already rounded to cents
     */
    public Payslip(Employee employee, Timesheet timesheet, YearMonth month,
                   Earnings earnings, BigDecimal uif, BigDecimal tax) {
        Objects.requireNonNull(employee, "employee must not be null");
        Objects.requireNonNull(earnings, "earnings must not be null");
        this.employeeId = employee.getId();
        this.name = employee.getName();
        this.type = employee.getType();
        this.month = Objects.requireNonNull(month, "month must not be null");
        this.hoursWorked = timesheet == null ? null : timesheet.getHoursWorked();
        this.ordinaryPay = earnings.getOrdinaryPay();
        this.overtimePay = earnings.getOvertimePay();
        this.gross = earnings.getGross();
        this.uif = Objects.requireNonNull(uif, "uif must not be null");
        this.tax = Objects.requireNonNull(tax, "tax must not be null");
        this.net = gross.subtract(uif).subtract(tax);
    }

    public String getEmployeeId() { return employeeId; }
    public String getName() { return name; }
    public String getType() { return type; }
    public YearMonth getMonth() { return month; }
    public BigDecimal getHoursWorked() { return hoursWorked; }
    public BigDecimal getOrdinaryPay() { return ordinaryPay; }
    public BigDecimal getOvertimePay() { return overtimePay; }
    public BigDecimal getGross() { return gross; }
    public BigDecimal getUif() { return uif; }
    public BigDecimal getTax() { return tax; }
    public BigDecimal getNet() { return net; }

    /** @return the payslip laid out as plain text, ready to print or save */
    public String toText() {
        String rule = "-".repeat(44) + "\n";
        StringBuilder sb = new StringBuilder();
        sb.append("PAYSLIP  ").append(month).append("\n");
        sb.append(rule);
        sb.append(String.format("%-14s %s%n", "Employee:", employeeId));
        sb.append(String.format("%-14s %s%n", "Name:", name));
        sb.append(String.format("%-14s %s%n", "Type:", type));
        if (hoursWorked != null) {
            sb.append(String.format("%-14s %s%n", "Hours worked:", hoursWorked.toPlainString()));
        }
        sb.append(rule);
        sb.append(line("Ordinary pay", ordinaryPay));
        sb.append(line("Overtime pay", overtimePay));
        sb.append(line("GROSS PAY", gross));
        sb.append(line("UIF", uif.negate()));
        sb.append(line("Tax", tax.negate()));
        sb.append(rule);
        sb.append(line("NET PAY", net));
        return sb.toString();
    }

    private static String line(String label, BigDecimal amount) {
        // Locale.US gives "17,400.00" on every machine, whatever its regional settings
        return String.format(Locale.US, "%-14s R %,14.2f%n", label, amount);
    }

    @Override
    public String toString() {
        return employeeId + " " + month + " net R" + net.toPlainString();
    }
}
