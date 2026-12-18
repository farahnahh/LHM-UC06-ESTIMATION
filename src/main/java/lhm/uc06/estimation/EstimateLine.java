package lhm.uc06.estimation;
import java.math.BigDecimal;
import java.util.Objects;
import lhm.uc06.domain.TreatmentServiceItem;

public final class EstimateLine {
    private final TreatmentServiceItem sourceItem;
    private final String description;
    private final BigDecimal base, adjustedBase, providerAddition;
    private CostEstimate owner; // [0..1]; initially a pending, unowned line.

    public EstimateLine(TreatmentServiceItem sourceItem, BigDecimal base,
                        BigDecimal adjustedBase, BigDecimal providerAddition) {
        this.sourceItem = Objects.requireNonNull(sourceItem);
        description = sourceItem.description();
        this.base = nonNegative(base);
        this.adjustedBase = nonNegative(adjustedBase);
        this.providerAddition = nonNegative(providerAddition);
    }
    private static BigDecimal nonNegative(BigDecimal number) {
        if (number == null || number.signum() < 0)
            throw new IllegalArgumentException("Invalid line monetary amount");
        return number;
    }
    public TreatmentServiceItem sourceItem() { return sourceItem; }
    public String description() { return description; }
    public BigDecimal base() { return base; }
    public BigDecimal adjustedBase() { return adjustedBase; }
    public BigDecimal providerAddition() { return providerAddition; }
    public BigDecimal amount() { return adjustedBase.add(providerAddition); }
    public CostEstimate owner() { return owner; }

    // Only result assembly can bind owner; deliberately no public setter.
    void attachTo(CostEstimate result) {
        if (owner != null) throw new IllegalStateException("Line already owned");
        owner = Objects.requireNonNull(result);
    }
}
