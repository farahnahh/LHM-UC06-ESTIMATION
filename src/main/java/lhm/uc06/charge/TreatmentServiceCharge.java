package lhm.uc06.charge;
import java.math.BigDecimal;
import lhm.uc06.domain.*;
import lhm.uc06.funding.FundingChargePolicy;

public final class TreatmentServiceCharge extends TreatmentCharge {
    public TreatmentServiceCharge(TreatmentServiceItem item, FundingChargePolicy fundingPolicy) {
        super(item, fundingPolicy);
        if (item.kind() != ItemKind.SERVICE && item.kind() != ItemKind.RESTART_FEE)
            throw new IllegalArgumentException("Requires service or restart item");
    }
    @Override protected BigDecimal baseAmount() {
        if (!item().baseInputsValid()) throw new IllegalArgumentException("INVALID_QUOTE");
        return item().quotedBase();
    }
}
