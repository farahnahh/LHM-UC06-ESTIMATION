package lhm.uc06.funding;
import java.math.BigDecimal;
import lhm.uc06.domain.TreatmentServiceItem;

/** Provided component contract in A1 §5.2. */
public interface IFundingChargeAdjustment {
    BigDecimal adjust(BigDecimal base, TreatmentServiceItem item);
}
