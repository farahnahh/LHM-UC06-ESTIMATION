package lhm.uc06.charge;
import java.math.BigDecimal;
import java.util.Objects;
import lhm.uc06.domain.TreatmentServiceItem;
import lhm.uc06.estimation.EstimateLine;
import lhm.uc06.funding.FundingChargePolicy;

/** Bridge abstraction: charge calculation and funding adjustment vary independently. */
public abstract class TreatmentCharge implements IChargeEstimation {
    private final TreatmentServiceItem item;
    private final FundingChargePolicy fundingPolicy;

    protected TreatmentCharge(TreatmentServiceItem item, FundingChargePolicy fundingPolicy) {
        this.item = Objects.requireNonNull(item);
        this.fundingPolicy = Objects.requireNonNull(fundingPolicy);
    }
    public TreatmentServiceItem item() { return item; }
    public FundingChargePolicy fundingPolicy() { return fundingPolicy; }
    protected abstract BigDecimal baseAmount();

    @Override public final EstimateLine estimateLine() {
        if (!item.isChargeable() || !item.validateInputs().isEmpty())
            throw new IllegalArgumentException("Invalid charge inputs");
        BigDecimal base = baseAmount();
        BigDecimal adjusted = fundingPolicy.adjust(base, item);
        BigDecimal provider = item.providerRequired() ? item.providerAddition() : BigDecimal.ZERO;
        return new EstimateLine(item, base, adjusted, provider);
    }
}
