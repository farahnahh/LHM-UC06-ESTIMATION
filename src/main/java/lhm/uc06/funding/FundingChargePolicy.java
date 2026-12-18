package lhm.uc06.funding;
import java.math.BigDecimal;
import lhm.uc06.domain.TreatmentServiceItem;

/** Bridge implementor; also realises the funding component contract. */
public interface FundingChargePolicy extends IFundingChargeAdjustment {
    @Override BigDecimal adjust(BigDecimal base, TreatmentServiceItem item);

    static void requireEligible(BigDecimal base, TreatmentServiceItem item) {
        if (base == null || base.signum() < 0 || item == null || !item.isChargeable())
            throw new IllegalArgumentException("Ineligible adjustment input");
    }
}
