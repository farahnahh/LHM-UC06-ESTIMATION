package lhm.uc06.domain;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class TreatmentServiceItem {
    private final TreatmentCourse course;
    private final String itemId, description, typeCode;
    private final ItemKind kind;
    private final BigDecimal quotedBase, unitPrice, quantity, providerAddition;
    private final boolean providerRequired;

    // Only the domain's course assembly creates items; no rebinding operation.
    TreatmentServiceItem(TreatmentCourse course, ItemSpec spec) {
        this.course = Objects.requireNonNull(course);
        itemId = spec.itemId(); description = spec.description(); kind = spec.kind();
        typeCode = spec.typeCode(); quotedBase = spec.quotedBase(); unitPrice = spec.unitPrice();
        quantity = spec.quantity(); providerRequired = spec.providerRequired();
        providerAddition = spec.providerAddition();
    }
    public TreatmentCourse course() { return course; }
    public String itemId() { return itemId; }
    public String description() { return description; }
    public ItemKind kind() { return kind; }
    public String typeCode() { return typeCode; }
    public BigDecimal quotedBase() { return quotedBase; }
    public BigDecimal unitPrice() { return unitPrice; }
    public BigDecimal quantity() { return quantity; }
    public boolean providerRequired() { return providerRequired; }
    public BigDecimal providerAddition() { return providerAddition; }

    public boolean isChargeable() { return kind != ItemKind.NON_CHARGEABLE; }
    private static boolean nonNegative(BigDecimal value) {
        return value != null && value.signum() >= 0;
    }
    private static boolean positive(BigDecimal value) {
        return value != null && value.signum() > 0;
    }
    public boolean baseInputsValid() {
        return switch (kind) {
            case SERVICE, RESTART_FEE -> nonNegative(quotedBase);
            case MEDICATION -> nonNegative(unitPrice) && positive(quantity);
            case NON_CHARGEABLE -> true;
        };
    }
    public boolean providerInputsValid() {
        return providerRequired
                ? isChargeable() && nonNegative(providerAddition)
                : providerAddition == null || providerAddition.signum() == 0;
    }
    /** OCL BR06_07_14: deterministic, independent diagnostics. */
    public List<String> validateInputs() {
        List<String> errors = new ArrayList<>();
        if ((kind == ItemKind.SERVICE || kind == ItemKind.RESTART_FEE) && !nonNegative(quotedBase))
            errors.add("INVALID_QUOTE");
        if (kind == ItemKind.MEDICATION) {
            if (!nonNegative(unitPrice)) errors.add("INVALID_UNIT_PRICE");
            if (!positive(quantity)) errors.add("INVALID_QUANTITY");
        }
        if (!providerInputsValid()) errors.add("INVALID_PROVIDER_ADDITION");
        return List.copyOf(errors);
    }
}
