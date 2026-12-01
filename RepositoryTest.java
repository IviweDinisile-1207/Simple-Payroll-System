package simplepayrollsystem.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static simplepayrollsystem.TestData.hourly;
import static simplepayrollsystem.TestData.hours;
import static simplepayrollsystem.TestData.salaried;

import java.util.List;
import java.util.stream.Collectors;
import org.junit.Test;
import simplepayrollsystem.model.Employee;
import simplepayrollsystem.model.Timesheet;

public class RepositoryTest {

    private final Repository<Employee> repo = new Repository<>();

    @Test
    public void addedItemsCanBeFoundById() {
        repo.add(hourly("EMP-0001", "80.00"));
        assertEquals("EMP-0001", repo.findById("EMP-0001").get().getId());
        assertTrue(repo.contains("EMP-0001"));
    }

    @Test
    public void unknownIdIsEmptyNotNull() {
        assertTrue(repo.findById("EMP-0099").isEmpty());
        assertFalse(repo.contains("EMP-0099"));
    }

    @Test
    public void duplicateIdIsRefusedAndTheFirstIsKept() {
        assertTrue(repo.add(hourly("EMP-0001", "80.00")));
        assertFalse(repo.add(hourly("EMP-0001", "85.00")));
        assertEquals(1, repo.size());
        assertEquals("Name EMP-0001", repo.findById("EMP-0001").get().getName());
    }

    @Test
    public void getAllKeepsTheOrderItemsWereAdded() {
        repo.add(salaried("EMP-0009", "30000.00"));
        repo.add(hourly("EMP-0001", "80.00"));
        repo.add(hourly("EMP-0005", "70.00"));
        List<String> ids = repo.getAll().stream().map(Employee::getId).collect(Collectors.toList());
        assertEquals(List.of("EMP-0009", "EMP-0001", "EMP-0005"), ids);
    }

    @Test
    public void getAllReturnsACopy() {
        repo.add(hourly("EMP-0001", "80.00"));
        repo.getAll().clear();
        assertEquals(1, repo.size());
    }

    @Test
    public void clearEmptiesIt() {
        repo.add(hourly("EMP-0001", "80.00"));
        repo.clear();
        assertEquals(0, repo.size());
    }

    @Test
    public void theSameGenericClassHoldsTimesheets() {
        Repository<Timesheet> timesheets = new Repository<>();
        timesheets.add(hours("EMP-0001", "210"));
        assertEquals(210, timesheets.findById("EMP-0001").get().getHoursWorked().intValue());
    }
}
