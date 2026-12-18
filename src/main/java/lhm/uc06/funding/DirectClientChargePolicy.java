package lhm.uc06.funding;
import java.math.BigDecimal;
import lhm.uc06.domain.TreatmentServiceItem;

public final class DirectClientChargePolicy implements FundingChargePolicy {
    @Override public BigDecimal adjust(BigDecimal base, TreatmentServiceItem item) {
        FundingChargePolicy.requireEligible(base, item);
        return base;
    }
}
