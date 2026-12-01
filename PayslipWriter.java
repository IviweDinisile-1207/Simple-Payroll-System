package simplepayrollsystem.output;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import simplepayrollsystem.model.Payslip;

/**
 * Saves each payslip as its own text file, e.g. payslips/payslip_EMP-0001_2026-09.txt.
 * Every payslip gets a different file name, so several threads can write at
 * the same time without getting in each other's way.
 */
public class PayslipWriter {

    /**
     * @param payslip the payslip to save
     * @param outDir  the folder to save into; created if it does not exist
     * @return the path of the file that was written
     * @throws IOException if the folder or file cannot be written
     */
    public Path write(Payslip payslip, Path outDir) throws IOException {
        Objects.requireNonNull(payslip, "payslip must not be null");
        Objects.requireNonNull(outDir, "outDir must not be null");
        Files.createDirectories(outDir);
        Path file = outDir.resolve(fileName(payslip));
        Files.writeString(file, payslip.toText(), StandardCharsets.UTF_8); // replaces an older copy
        return file;
    }

    /** @return e.g. "payslip_EMP-0001_2026-09.txt" */
    public static String fileName(Payslip payslip) {
        return "payslip_" + payslip.getEmployeeId() + "_" + payslip.getMonth() + ".txt";
    }
}
