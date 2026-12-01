package simplepayrollsystem.output;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import simplepayrollsystem.model.Payslip;
import simplepayrollsystem.payroll.PayrollResult;
import simplepayrollsystem.util.Sorting;

/**
 * The monthly summary: totals, highest and lowest net pay, how many rows were
 * rejected, and every payslip in one table, highest net pay first.
 *
 * toText() builds the report without saving it, so the menu and the window can
 * show it on screen; write() saves the same text to a file.
 */
public class ReportWriter {

    private static final String RULE = "-".repeat(96) + "\n";

    /**
     * @throws IOException if the file cannot be written
     */
    public void write(PayrollResult result, Path path) throws IOException {
        Objects.requireNonNull(path, "path must not be null");
        Path parent = path.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.writeString(path, toText(result), StandardCharsets.UTF_8);
    }

    public String toText(PayrollResult result) {
        Objects.requireNonNull(result, "result must not be null");
        StringBuilder sb = new StringBuilder();
        sb.append("PAYROLL SUMMARY  ").append(result.getMonth()).append("\n");
        sb.append(RULE);
        sb.append(String.format("%-22s %d%n", "Payslips produced:", result.getPayslipCount()));
        sb.append(String.format("%-22s %d%n", "Rows rejected:", result.getRejectedRows()));
        sb.append(String.format("%-22s %d%n", "Warnings:", result.getWarnings()));
        sb.append("(details of rejects and warnings are in payroll.log)\n");
        sb.append(RULE);
        sb.append(total("Total gross pay:", result.totalGross()));
        sb.append(total("Total UIF:", result.totalUif()));
        sb.append(total("Total tax:", result.totalTax()));
        sb.append(total("Total net pay:", result.totalNet()));
        result.highestNet().ifPresent(p -> sb.append(person("Highest net pay:", p)));
        result.lowestNet().ifPresent(p -> sb.append(person("Lowest net pay:", p)));
        sb.append(RULE);

        if (result.getPayslipCount() == 0) {
            sb.append("No payslips were produced this month.\n");
            return sb.toString();
        }

        // Sort a copy: the result's own list is read-only and keeps its order
        List<Payslip> byNet = new ArrayList<>(result.getPayslips());
        Sorting.mergeSort(byNet, Payslip.BY_NET);

        sb.append(String.format("%-9s  %-20s  %-8s  %13s  %8s  %11s  %13s%n",
                "ID", "Name", "Type", "Gross", "UIF", "Tax", "Net"));
        for (Payslip p : byNet) {
            sb.append(String.format(Locale.US, "%-9s  %-20s  %-8s  %,13.2f  %,8.2f  %,11.2f  %,13.2f%n",
                    p.getEmployeeId(), cut(p.getName(), 20), p.getType(),
                    p.getGross(), p.getUif(), p.getTax(), p.getNet()));
        }
        sb.append(RULE);
        return sb.toString();
    }

    private static String total(String label, BigDecimal amount) {
        return String.format(Locale.US, "%-22s R %,14.2f%n", label, amount);
    }

    private static String person(String label, Payslip p) {
        return String.format(Locale.US, "%-22s R %,14.2f   %s %s%n", label, p.getNet(), p.getEmployeeId(), p.getName());
    }

    /** Shortens long names so the table columns stay lined up. */
    private static String cut(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }
}
