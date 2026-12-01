package simplepayrollsystem.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Pay before deductions, split into the two lines a payslip shows.
 * Exists because calculateEarnings needs to return two numbers, not one.
 */
public class Earnings {

    private final BigDecimal ordinaryPay;
    private final BigDecimal overtimePay;

    public Earnings(BigDecimal ordinaryPay, BigDecimal overtimePay) {
        this.ordinaryPay = Objects.requireNonNull(ordinaryPay, "ordinaryPay must not be null");
        this.overtimePay = Objects.requireNonNull(overtimePay, "overtimePay must not be null");
    }

    public BigDecimal getOrdinaryPay() {
        return ordinaryPay;
    }

    public BigDecimal getOvertimePay() {
        return overtimePay;
    }

    /** @return ordinary pay + overtime pay */
    public BigDecimal getGross() {
        return ordinaryPay.add(overtimePay);
    }
}
