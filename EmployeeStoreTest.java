package simplepayrollsystem.output;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static simplepayrollsystem.TestData.hourly;
import static simplepayrollsystem.TestData.money;
import static simplepayrollsystem.TestData.salaried;

import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import simplepayrollsystem.model.Employee;
import simplepayrollsystem.model.HourlyEmployee;
import simplepayrollsystem.model.SalariedEmployee;

/** Saving the staff list and loading it back (object serialization). */
public class EmployeeStoreTest {

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    private final EmployeeStore store = new EmployeeStore();

    private Path file(String name) {
        return tmp.getRoot().toPath().resolve(name);
    }

    @Test
    public void staffComeBackInOrderAsTheRightSubclass() throws IOException {
        Path file = file("staff.ser");
        store.save(List.of(hourly("EMP-0001", "80.00"), salaried("EMP-0002", "28000.00")), file);

        List<Employee> back = store.load(file);
        assertEquals(2, back.size());
        assertTrue(back.get(0) instanceof HourlyEmployee);
        assertEquals(money("80.00"), ((HourlyEmployee) back.get(0)).getHourlyRate());
        assertTrue(back.get(1) instanceof SalariedEmployee);
        assertEquals(money("28000.00"), ((SalariedEmployee) back.get(1)).getMonthlySalary());
    }

    @Test(expected = IOException.class)
    public void aDamagedFileIsAnIOException() throws IOException {
        Path file = file("junk.ser");
        Files.writeString(file, "not a staff file");
        store.load(file);
    }

    @Test(expected = InvalidObjectException.class)
    public void aFileHoldingSomethingElseIsRefused() throws IOException {
        Path file = file("strings.ser");
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(file))) {
            out.writeObject(new ArrayList<>(List.of("not", "employees")));
        }
        store.load(file);
    }

    @Test(expected = IOException.class)
    public void aMissingFileIsAnIOException() throws IOException {
        store.load(file("missing.ser"));
    }
}
