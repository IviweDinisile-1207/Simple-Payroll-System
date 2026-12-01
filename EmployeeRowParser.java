package simplepayrollsystem.input;

import java.math.BigDecimal;
import java.util.Locale;
import simplepayrollsystem.model.Employee;
import simplepayrollsystem.model.HourlyEmployee;
import simplepayrollsystem.model.SalariedEmployee;

/**
 * Turns a row of employees.csv into an HourlyEmployee or a SalariedEmployee:
 *
 *   employeeId,name,department,type,hourlyRate,monthlySalary
 *   EMP-0001,Sipho Ndlovu,Warehouse,HOURLY,80.00,
 *   EMP-0002,Thandi Mokoena,Finance,SALARIED,,28000.00
 *
 * Exactly one of hourlyRate and monthlySalary is filled, matching the type.
 */
public class EmployeeRowParser implements CsvRowParser<Employee> {

    private static final int ID = 0, NAME = 1, DEPARTMENT = 2, TYPE = 3, RATE = 4, SALARY = 5;

    @Override
    public Employee parse(String[] f) throws ValidationException {
        String id = Validator.requireId(f[ID]);
        String name = Validator.requireText(f[NAME], "name");
        String department = Validator.requireText(f[DEPARTMENT], "department");
        String type = Validator.requireText(f[TYPE], "type").toUpperCase(Locale.ROOT);

        switch (type) {
            case "HOURLY": {
                BigDecimal rate = Validator.requirePositiveMoney(f[RATE], "hourlyRate");
                Validator.requireEmpty(f[SALARY], "monthlySalary", "for an HOURLY employee");
                return new HourlyEmployee(id, name, department, rate);
            }
            case "SALARIED": {
                BigDecimal salary = Validator.requirePositiveMoney(f[SALARY], "monthlySalary");
                Validator.requireEmpty(f[RATE], "hourlyRate", "for a SALARIED employee");
                return new SalariedEmployee(id, name, department, salary);
            }
            default:
                throw new ValidationException("type '" + f[TYPE] + "' must be HOURLY or SALARIED");
        }
    }

    @Override
    public int expectedColumns() {
        return 6;
    }
}
