package lhm.uc06.domain;

import java.util.*;

public final class TreatmentCourse {
    private final String courseId;
    private final FundingMode fundingMode;
    private final Client client;
    private final Practitioner contact;
    private final InsurancePolicy policy;
    private final List<TreatmentServiceItem> plannedItems;

    public TreatmentCourse(String courseId, Client client, Practitioner contact,
                           FundingMode fundingMode, InsurancePolicy policy, List<ItemSpec> inputs) {
        this.courseId = Objects.requireNonNull(courseId);
        this.client = Objects.requireNonNull(client);
        this.contact = Objects.requireNonNull(contact);
        this.fundingMode = Objects.requireNonNull(fundingMode);
        this.policy = policy; // Funding consistency is a validation rule, not a construction invariant.
        List<ItemSpec> snapshot = List.copyOf(inputs);
        Set<String> ids = new HashSet<>();
        for (ItemSpec spec : snapshot) {
            if (!ids.add(spec.itemId())) throw new IllegalArgumentException("Duplicate item ID");
            if (fundingMode == FundingMode.INSURANCE && spec.kind() != ItemKind.NON_CHARGEABLE
                    && (spec.applicability() == ItemSpec.Applicability.UNRESOLVED
                    || spec.applicability() == ItemSpec.Applicability.AMBIGUOUS))
                throw new IllegalArgumentException("Unresolved or ambiguous supplied applicability");
        }
        List<TreatmentServiceItem> items = new ArrayList<>();
        for (ItemSpec spec : snapshot) items.add(new TreatmentServiceItem(this, spec));
        plannedItems = List.copyOf(items);
    }
    public String courseId() { return courseId; }
    public Client client() { return client; }
    public Practitioner contact() { return contact; }
    public FundingMode fundingMode() { return fundingMode; }
    public InsurancePolicy applicablePolicy() { return policy; }
    public List<TreatmentServiceItem> plannedItems() { return plannedItems; }
}
