package lhm.uc06.domain;

import java.math.BigDecimal;
import java.util.*;

public final class InsurancePolicy {
    /** Raw supplied term; list form preserves duplicate keys until validated. */
    public record Term(ItemKind kind, String typeCode, BigDecimal delta) {
        public Term {
            Objects.requireNonNull(kind); Objects.requireNonNull(typeCode);
            Objects.requireNonNull(delta);
        }
    }
    private final String policyId, insurerName;
    private final Map<ItemKind, Map<String, BigDecimal>> suppliedAdjustments;

    public InsurancePolicy(String policyId, String insurerName, List<Term> rawTerms) {
        this.policyId = Objects.requireNonNull(policyId);
        this.insurerName = Objects.requireNonNull(insurerName);
        Map<ItemKind, Map<String, BigDecimal>> work = new EnumMap<>(ItemKind.class);
        for (Term term : List.copyOf(rawTerms)) {
            Map<String, BigDecimal> byType = work.computeIfAbsent(term.kind(), ignored -> new HashMap<>());
            if (byType.containsKey(term.typeCode()))
                throw new IllegalArgumentException("Duplicate raw insurance term key");
            byType.put(term.typeCode(), term.delta());
        }
        Map<ItemKind, Map<String, BigDecimal>> frozen = new EnumMap<>(ItemKind.class);
        work.forEach((kind, values) -> frozen.put(kind, Map.copyOf(values)));
        suppliedAdjustments = Map.copyOf(frozen);
    }
    public String policyId() { return policyId; }
    public String insurerName() { return insurerName; }
    public Map<ItemKind, Map<String, BigDecimal>> suppliedAdjustments() { return suppliedAdjustments; }
    /** Read-only OCL tuple projection; no second store. */
    public Set<Term> terms() {
        Set<Term> result = new HashSet<>();
        suppliedAdjustments.forEach((kind, byType) ->
                byType.forEach((code, delta) -> result.add(new Term(kind, code, delta))));
        return Set.copyOf(result);
    }
    public BigDecimal adjustmentFor(TreatmentServiceItem item) {
        if (item == null || item.typeCode() == null) return null;
        Map<String, BigDecimal> byType = suppliedAdjustments.get(item.kind());
        return byType == null ? null : byType.get(item.typeCode());
    }
}
