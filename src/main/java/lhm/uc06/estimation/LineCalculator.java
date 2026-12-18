package lhm.uc06.estimation;
import lhm.uc06.charge.IChargeEstimation;

/** Package-private seam: production delegates; tests may simulate AF4. */
@FunctionalInterface
interface LineCalculator {
    EstimateLine calculate(IChargeEstimation charge);
}
