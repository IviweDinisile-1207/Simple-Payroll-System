package simplepayrollsystem.model;

/**
 * Anything that can be stored and looked up by a unique ID.
 * Lets one generic Repository hold employees and timesheets alike.
 */
public interface Identifiable {

    /** @return the unique key for this object, e.g. "EMP-0042" */
    String getId();
}
