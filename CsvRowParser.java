package simplepayrollsystem.input;

/**
 * Knows how to turn one CSV row into one object. CsvFileReader does the file
 * work that is the same for every CSV (lines, splitting, trimming, logging);
 * a parser supplies only the part that differs.
 *
 * @param <T> what a row becomes, e.g. Employee or Timesheet
 */
public interface CsvRowParser<T> {

    /**
     * @param fields the row's values, already split on commas and trimmed;
     *               always exactly expectedColumns() long
     * @return the object the row describes
     * @throws ValidationException if any value breaks a rule
     */
    T parse(String[] fields) throws ValidationException;

    /** @return how many columns every row of this file must have */
    int expectedColumns();
}
