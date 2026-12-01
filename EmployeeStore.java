package simplepayrollsystem.output;

import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import simplepayrollsystem.model.Employee;

/**
 * Saves the staff list to a binary file and loads it back (object
 * serialization), so employees do not have to be re-imported from CSV every
 * month. Works because Employee and both subclasses implement Serializable;
 * the file remembers which subclass each employee was.
 *
 * Only load files this program saved: deserializing a file from an unknown
 * source is a known security risk in Java.
 */
public class EmployeeStore {

    /**
     * @throws IOException if the file cannot be written
     */
    public void save(List<Employee> staff, Path path) throws IOException {
        Objects.requireNonNull(staff, "staff must not be null");
        Objects.requireNonNull(path, "path must not be null");
        Path parent = path.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        // try-with-resources closes the stream even if writing fails
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(path))) {
            out.writeObject(new ArrayList<>(staff)); // ArrayList is Serializable; some List types are not
        }
    }

    /**
     * @return the employees in the order they were saved
     * @throws IOException if the file is missing, damaged, or not a staff list
     */
    public List<Employee> load(Path path) throws IOException {
        Objects.requireNonNull(path, "path must not be null");
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(path))) {
            Object data = in.readObject();
            if (!(data instanceof List<?> list)) {
                throw new InvalidObjectException(path + " does not contain a staff list");
            }
            // Check every element instead of trusting an unchecked cast
            List<Employee> staff = new ArrayList<>(list.size());
            for (Object item : list) {
                if (!(item instanceof Employee employee)) {
                    throw new InvalidObjectException(path + " contains something that is not an Employee");
                }
                staff.add(employee);
            }
            return staff;
        } catch (ClassNotFoundException e) {
            throw new IOException(path + " was saved by a different version of the program", e);
        }
    }
}
