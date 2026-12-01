package simplepayrollsystem.input;

/**
 * Thrown when a CSV row breaks a rule. The message is written for a person to
 * read in payroll.log, e.g. "hourlyRate 'abc' is not a number".
 *
 * A checked exception on purpose: the compiler forces every caller of a parser
 * to decide what happens to a bad row, so one can never crash the program by
 * accident.
 */
public class ValidationException extends Exception {

    private static final long serialVersionUID = 1L;

    public ValidationException(String reason) {
        super(reason);
    }
}
