package lhm.uc06.charge;
import java.math.BigDecimal;
import lhm.uc06.domain.*;
import lhm.uc06.funding.FundingChargePolicy;

public final class MedicationCharge extends TreatmentCharge {
    public MedicationCharge(TreatmentServiceItem item, FundingChargePolicy fundingPolicy) {
        super(item, fundingPolicy);
        if (item.kind() != ItemKind.MEDICATION) throw new IllegalArgumentException("Requires medication item");
    }
    @Override protected BigDecimal baseAmount() {
        if (!item().baseInputsValid()) throw new IllegalArgumentException("Invalid medication base");
        return item().unitPrice().multiply(item().quantity());
    }
}
