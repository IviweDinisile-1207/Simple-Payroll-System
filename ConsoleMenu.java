package simplepayrollsystem.ui;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.YearMonth;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.Scanner;
import simplepayrollsystem.input.ValidationException;
import simplepayrollsystem.input.Validator;
import simplepayrollsystem.model.Employee;
import simplepayrollsystem.model.HourlyEmployee;
import simplepayrollsystem.model.Payslip;
import simplepayrollsystem.model.SalariedEmployee;
import simplepayrollsystem.output.PayrollLogger;
import simplepayrollsystem.payroll.PayrollResult;
import simplepayrollsystem.payroll.PayrollService;

/**
 * The text menu (CLI). It only asks questions and prints answers; every piece
 * of real work is a call to PayrollService, as the later window will do too.
 *
 * Every prompt shows a default in [brackets]; pressing Enter accepts it.
 * The input and output streams are passed in, so the menu can be tested by
 * feeding it text instead of a keyboard.
 */
public class ConsoleMenu {

    private final PayrollService service;
    private final Scanner in;
    private final PrintStream out;

    private YearMonth month = YearMonth.now();
    private String employeesFile = "data/valid/employees.csv";
    private String timesheetsFile = "data/valid/timesheets.csv";
    private String staffFile = "output/staff.ser";

    public ConsoleMenu(PayrollService service) {
        this(service, System.in, System.out);
    }

    public ConsoleMenu(PayrollService service, InputStream in, PrintStream out) {
        this.service = Objects.requireNonNull(service, "service must not be null");
        this.in = new Scanner(in);
        this.out = Objects.requireNonNull(out, "out must not be null");
    }

    /** Shows the menu until the user exits. */
    public void start() {
        out.println("SIMPLE PAYROLL SYSTEM");
        try {
            boolean running = true;
            while (running) {
                showMenu();
                String choice = ask("Choose", "");
                out.println();
                running = handle(choice);
            }
        } catch (NoSuchElementException endOfInput) {
            out.println("\n(input closed)");
        }
        out.println("Goodbye.");
    }

    private void showMenu() {
        out.println();
        out.println("=".repeat(56));
        out.println(status());
        out.println("=".repeat(56));
        out.println(" 1. Load employees (CSV)       6. List employees");
        out.println(" 2. Load timesheets (CSV)      7. Save staff list");
        out.println(" 3. Run payroll                8. Load staff list");
        out.println(" 4. View one payslip           9. Open the window (GUI)");
        out.println(" 5. View summary report        0. Exit");
    }

    private String status() {
        String ts = service.getTimesheetMonth()
                .map(m -> service.getTimesheetCount() + " timesheets for " + m)
                .orElse("no timesheets");
        String run = service.getLastResult()
                .map(r -> "last run " + r.getMonth() + ": " + r.getPayslipCount() + " payslips")
                .orElse("no pay run yet");
        return " " + service.getEmployees().size() + " employees | " + ts + " | " + run;
    }

    /** @return false when the menu should stop */
    private boolean handle(String choice) {
        try {
            switch (choice) {
                case "1": loadEmployees(); break;
                case "2": loadTimesheets(); break;
                case "3": runPayroll(); break;
                case "4": viewPayslip(); break;
                case "5": out.println(service.getReportText().stripTrailing()); break;
                case "6": listEmployees(); break;
                case "7": saveStaff(); break;
                case "8": loadStaff(); break;
                case "9": return openWindow();
                case "0": return false;
                default: out.println("Please choose a number from the menu.");
            }
        } catch (IOException e) {
            out.println("Could not read or write a file: " + e.getMessage());
        } catch (IllegalStateException e) {
            out.println(e.getMessage());
        }
        return true;
    }

    private void loadEmployees() throws IOException {
        employeesFile = ask("Employees file", employeesFile);
        Counts before = counts();
        int n = service.loadEmployees(Paths.get(employeesFile));
        out.println(n + " employees loaded" + problems(before));
    }

    private void loadTimesheets() throws IOException {
        timesheetsFile = ask("Timesheets file", timesheetsFile);
        month = askMonth();
        Counts before = counts();
        int n = service.loadTimesheets(Paths.get(timesheetsFile), month);
        out.println(n + " timesheets loaded for " + month + problems(before));
    }

    private void runPayroll() throws IOException {
        if (service.getEmployees().isEmpty()) {
            out.println("Load employees first (option 1 or 8).");
            return;
        }
        month = service.getTimesheetMonth().orElse(month);
        out.println("Running payroll for " + month + "...");
        PayrollResult r = service.runPayroll(month);
        out.println(r.getPayslipCount() + " payslips written to "
                + service.getOutputDir().resolve("payslips").resolve(month.toString()));
        out.printf(Locale.US, "Total net pay: R %,.2f%n", r.totalNet());
        if (r.getRejectedRows() + r.getWarnings() > 0) {
            out.println(r.getRejectedRows() + " rows rejected, " + r.getWarnings()
                    + " warnings; see " + service.getLogger().getLogFile());
        }
    }

    private void viewPayslip() {
        if (service.getLastResult().isEmpty()) {
            out.println("Run the payroll first (option 3).");
            return;
        }
        String id = ask("Employee ID", "").toUpperCase(Locale.ROOT);
        Optional<Payslip> p = service.findPayslip(id);
        out.print(p.map(Payslip::toText).orElse("No payslip for '" + id + "' in the last run.\n"));
    }

    private void listEmployees() {
        List<Employee> staff = service.getEmployees();
        if (staff.isEmpty()) {
            out.println("No employees loaded.");
            return;
        }
        for (Employee e : staff) {
            String pay = e instanceof HourlyEmployee h ? String.format(Locale.US, "R %,10.2f / hour", h.getHourlyRate())
                    : e instanceof SalariedEmployee s ? String.format(Locale.US, "R %,10.2f / month", s.getMonthlySalary())
                    : "";
            out.printf("%-9s  %-20s  %-12s  %-8s  %s%n", e.getId(), e.getName(), e.getDepartment(), e.getType(), pay);
        }
    }

    private void saveStaff() throws IOException {
        staffFile = ask("Save to", staffFile);
        service.saveStaff(Paths.get(staffFile));
        out.println(service.getEmployees().size() + " employees saved to " + staffFile);
    }

    private void loadStaff() throws IOException {
        staffFile = ask("Load from", staffFile);
        out.println(service.loadStaff(Paths.get(staffFile)) + " employees loaded from " + staffFile);
    }

    /** The window is not part of the console prototype yet, so the menu keeps running. */
    private boolean openWindow() {
        out.println("The window (GUI) will be added at a later check-in. This prototype is console only.");
        return true;
    }

    // ───────────────────────────── helpers ─────────────────────────────

    /** Asks a question; an empty answer means the default. */
    private String ask(String question, String defaultValue) {
        out.print(defaultValue.isEmpty() ? question + ": " : question + " [" + defaultValue + "]: ");
        out.flush();
        String answer = in.nextLine().trim();
        return answer.isEmpty() ? defaultValue : answer;
    }

    /** Keeps asking until the answer is a real month. */
    private YearMonth askMonth() {
        while (true) {
            try {
                return Validator.requireMonth(ask("Pay month (yyyy-MM)", month.toString()));
            } catch (ValidationException e) {
                out.println(e.getMessage());
            }
        }
    }

    private record Counts(int rejects, int warnings) {}

    private Counts counts() {
        PayrollLogger log = service.getLogger();
        return new Counts(log.getRejects(), log.getWarnings());
    }

    /** e.g. "; 10 rows rejected, 1 warning (see output/payroll.log)" or "" if none. */
    private String problems(Counts before) {
        Counts now = counts();
        int rejects = now.rejects() - before.rejects(), warnings = now.warnings() - before.warnings();
        if (rejects == 0 && warnings == 0) {
            return "";
        }
        Path log = service.getLogger().getLogFile();
        return "; " + rejects + (rejects == 1 ? " row" : " rows") + " rejected, "
                + warnings + (warnings == 1 ? " warning" : " warnings") + " (see " + log + ")";
    }
}
