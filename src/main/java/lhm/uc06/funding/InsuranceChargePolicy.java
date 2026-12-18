package lhm.uc06.funding;
import java.math.BigDecimal;
import java.util.Objects;
import lhm.uc06.domain.InsurancePolicy;
import lhm.uc06.domain.TreatmentServiceItem;

public final class InsuranceChargePolicy implements FundingChargePolicy {
    private final InsurancePolicy policy;
    public InsuranceChargePolicy(InsurancePolicy policy) { this.policy = Objects.requireNonNull(policy); }
    public InsurancePolicy policy() { return policy; }
    @Override public BigDecimal adjust(BigDecimal base, TreatmentServiceItem item) {
        FundingChargePolicy.requireEligible(base, item);
        BigDecimal delta = policy.adjustmentFor(item);
        if (delta == null) throw new IllegalArgumentException("MISSING_OR_UNRESOLVED_TERM");
        BigDecimal adjusted = base.add(delta);
        if (adjusted.signum() < 0) throw new IllegalArgumentException("NEGATIVE_ADJUSTED_BASE");
        return adjusted;
    }
}
