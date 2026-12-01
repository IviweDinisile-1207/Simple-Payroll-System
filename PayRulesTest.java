package simplepayrollsystem.payroll;

import static org.junit.Assert.assertEquals;
import static simplepayrollsystem.TestData.money;

import org.junit.Test;

public class PayRulesTest {

    private final PayRules rules = new PayRules();

    @Test
    public void uifIsOnePercentBelowTheCeiling() {
        assertEquals(money("174.00"), rules.calculateUif(money("17400.00")));
    }

    @Test
    public void uifAtExactlyTheCeiling() {
        assertEquals(money("177.12"), rules.calculateUif(money("17712.00")));
    }

    @Test
    public void uifIsCappedAboveTheCeiling() {
        assertEquals(money("177.12"), rules.calculateUif(money("28000.00"))); // not 280.00
    }

    @Test
    public void taxIsAFlatEighteenPercent() {
        assertEquals(money("3132.00"), rules.calculateTax(money("17400.00")));
    }

    @Test
    public void zeroGrossMeansZeroDeductions() {
        assertEquals(money("0.00"), rules.calculateUif(money("0.00")));
        assertEquals(money("0.00"), rules.calculateTax(money("0.00")));
    }

    @Test
    public void roundingIsHalfUpToCents() {
        assertEquals(money("108.38"), PayRules.round(money("108.375")));
        assertEquals(money("108.37"), PayRules.round(money("108.374")));
        assertEquals(money("0.01"), PayRules.round(money("0.005")));
    }

    @Test
    public void aDifferentTaxRateCanBeChosen() {
        PayRules quarter = new PayRules(money("195"), money("1.5"), money("0.01"), money("17712"), money("0.25"));
        assertEquals(money("7000.00"), quarter.calculateTax(money("28000.00")));
    }
}
