package simplepayrollsystem.input;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/**
 * The rules every CSV value must follow. Each method either returns the value
 * converted to the right type, or throws a ValidationException that says, in
 * plain words, what is wrong and what the value was.
 *
 * Values arrive already trimmed by CsvFileReader.
 */
public final class Validator {

    /** "EMP-" followed by exactly four digits, e.g. EMP-0042. */
    private static final Pattern ID_PATTERN = Pattern.compile("^EMP-\\d{4}$");

    /**
     * Plain decimal numbers only: "80", "80.5", "-5000.00". Checked before
     * BigDecimal sees the text, because BigDecimal also accepts forms such as
     * "1E3" that no one types into a payroll file.
     */
    private static final Pattern NUMBER_PATTERN = Pattern.compile("^-?\\d+(\\.\\d+)?$");

    /** "yyyy-MM", e.g. 2026-09. */
    private static final Pattern MONTH_PATTERN = Pattern.compile("^\\d{4}-\\d{2}$");

    private Validator() {
        // static methods only; never instantiated
    }

    public static String requireId(String s) throws ValidationException {
        if (s.isEmpty()) {
            throw new ValidationException("employeeId is empty");
        }
        if (!ID_PATTERN.matcher(s).matches()) {
            throw new ValidationException("employeeId '" + s + "' must look like EMP-0042");
        }
        return s;
    }

    public static String requireText(String s, String field) throws ValidationException {
        if (s.isEmpty()) {
            throw new ValidationException(field + " is empty");
        }
        return s;
    }

    /** A column that must be left blank, e.g. monthlySalary for an hourly employee. */
    public static void requireEmpty(String s, String field, String because) throws ValidationException {
        if (!s.isEmpty()) {
            throw new ValidationException(field + " must be empty " + because + ", but was '" + s + "'");
        }
    }

    /** A rand amount above zero with at most two decimal places. */
    public static BigDecimal requirePositiveMoney(String s, String field) throws ValidationException {
        BigDecimal amount = requireNumber(s, field);
        if (amount.signum() <= 0) {
            throw new ValidationException(field + " must be more than 0, but was " + s);
        }
        if (amount.scale() > 2) {
            throw new ValidationException(field + " '" + s + "' has more than 2 decimal places");
        }
        return amount;
    }

    /**
     * Hours worked in a month: 0 or more (0 is allowed, see DECISIONS.md),
     * and no more than the month physically has (days × 24).
     */
    public static BigDecimal requireHours(String s, YearMonth month) throws ValidationException {
        BigDecimal hours = requireNumber(s, "hoursWorked");
        if (hours.signum() < 0) {
            throw new ValidationException("hoursWorked must not be negative, but was " + s);
        }
        if (hours.scale() > 2) {
            throw new ValidationException("hoursWorked '" + s + "' has more than 2 decimal places");
        }
        int maxHours = month.lengthOfMonth() * 24;
        if (hours.compareTo(BigDecimal.valueOf(maxHours)) > 0) {
            throw new ValidationException("hoursWorked " + s + " is more than " + month
                    + " has (" + maxHours + " h)");
        }
        return hours;
    }

    public static YearMonth requireMonth(String s) throws ValidationException {
        if (!MONTH_PATTERN.matcher(s).matches()) {
            throw new ValidationException("month '" + s + "' must look like 2026-09");
        }
        try {
            return YearMonth.parse(s); // also rejects month 13 and the like
        } catch (DateTimeParseException e) {
            throw new ValidationException("month '" + s + "' is not a real month");
        }
    }

    private static BigDecimal requireNumber(String s, String field) throws ValidationException {
        if (s.isEmpty()) {
            throw new ValidationException(field + " is empty");
        }
        if (!NUMBER_PATTERN.matcher(s).matches()) {
            throw new ValidationException(field + " '" + s + "' is not a number");
        }
        return new BigDecimal(s); // safe: the pattern guarantees a plain decimal
    }
}
