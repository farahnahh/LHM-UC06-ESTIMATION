package lhm.uc06.domain;

import java.math.BigDecimal;
import java.util.Objects;

/** Input-boundary value, not an additional persistent domain entity. */
public record ItemSpec(String itemId, String description, ItemKind kind, String typeCode,
                       BigDecimal quotedBase, BigDecimal unitPrice, BigDecimal quantity,
                       boolean providerRequired, BigDecimal providerAddition,
                       Applicability applicability) {
    public enum Applicability { RESOLVED, UNSPECIFIED, UNRESOLVED, AMBIGUOUS }
    public ItemSpec {
        Objects.requireNonNull(itemId); Objects.requireNonNull(description);
        Objects.requireNonNull(kind); Objects.requireNonNull(applicability);
    }
    public ItemSpec(String id, String description, ItemKind kind, String typeCode,
                    BigDecimal quote, BigDecimal unitPrice, BigDecimal quantity,
                    boolean providerRequired, BigDecimal providerAddition) {
        this(id, description, kind, typeCode, quote, unitPrice, quantity,
                providerRequired, providerAddition, Applicability.UNSPECIFIED);
    }
}
