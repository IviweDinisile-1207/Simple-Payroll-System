package simplepayrollsystem;

import java.nio.file.Path;
import java.nio.file.Paths;
import simplepayrollsystem.output.PayrollLogger;
import simplepayrollsystem.payroll.PayRules;
import simplepayrollsystem.payroll.PayrollService;
import simplepayrollsystem.ui.ConsoleMenu;

/**
 * Starts the program (the "Main" class in the UML diagram). Builds the one
 * PayrollService, then opens the text menu (NetBeans' Run button).
 *
 * This is the console prototype for Check-In 2. The window (PayrollFrame on
 * the UML diagram) comes at a later check-in and will use the same service.
 *
 * Paths are relative to the project folder, which is where NetBeans runs from:
 * input from data/, results (payslips, report, log) into output/.
 */
public class SimplePayrollSystem {

    public static void main(String[] args) {
        Path outputDir = Paths.get("output");
        PayrollLogger logger = new PayrollLogger(outputDir.resolve("payroll.log"));
        PayrollService service = new PayrollService(new PayRules(), logger, outputDir);

        new ConsoleMenu(service).start();
    }
}
