package simplepayrollsystem.model;

import static org.junit.Assert.assertEquals;
import static simplepayrollsystem.TestData.SEP;
import static simplepayrollsystem.TestData.hours;

import java.math.BigDecimal;
import org.junit.Test;

public class TimesheetTest {

    @Test
    public void itsIdIsTheEmployeesId() {
        assertEquals("EMP-0001", hours("EMP-0001", "210").getId());
    }

    @Test
    public void zeroHoursIsAllowed() {
        assertEquals(0, hours("EMP-0003", "0").getHoursWorked().signum());
    }

    @Test(expected = IllegalArgumentException.class)
    public void negativeHoursAreRefused() {
        new Timesheet("EMP-0022", SEP, new BigDecimal("-8"));
    }
}
