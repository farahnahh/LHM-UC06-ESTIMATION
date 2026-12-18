package lhm.uc06.estimation;
import java.math.BigDecimal;
import java.util.*;
import lhm.uc06.domain.*;
import lhm.uc06.charge.*;
import lhm.uc06.funding.*;

public final class TreatmentCostEstimationSystem implements ICostEstimation {
    private final Set<TreatmentCourse> availableCourses;
    private final Map<String, TreatmentCourse> byId;
    private final LineCalculator lineCalculator;

    public TreatmentCostEstimationSystem(Collection<TreatmentCourse> courses) {
        this(courses, IChargeEstimation::estimateLine);
    }

    TreatmentCostEstimationSystem(Collection<TreatmentCourse> courses, LineCalculator lineCalculator) {
        this.lineCalculator = Objects.requireNonNull(lineCalculator);
        Map<String, TreatmentCourse> index = new HashMap<>();
        Set<TreatmentCourse> members = Collections.newSetFromMap(new IdentityHashMap<>());
        for (TreatmentCourse course : List.copyOf(courses)) {
            if (index.putIfAbsent(course.courseId(), course) != null)
                throw new IllegalArgumentException("Duplicate course ID");
            members.add(course);
        }
        availableCourses = Collections.unmodifiableSet(members);
        byId = Map.copyOf(index); // Key lookup index, not a second mutable source of truth.
    }
    public Set<TreatmentCourse> availableCourses() { return availableCourses; }
    @Override public TreatmentCourse findCourse(String id) { return id == null ? null : byId.get(id); }
    private boolean authorised(TreatmentCourse course) {
        return course != null && availableCourses.contains(course);
    }

    private static boolean fundingContextValid(TreatmentCourse course) {
        return (course.fundingMode() == FundingMode.DIRECT) == (course.applicablePolicy() == null);
    }

    /** OCL BR04: global errors first, then item errors in supplied plan order. */
    @Override public List<String> validate(TreatmentCourse course) {
        if (!authorised(course)) return List.of("Course unavailable");
        List<String> errors = new ArrayList<>();
        boolean validFunding = fundingContextValid(course);
        if (!validFunding) errors.add("FUNDING_CONTEXT");
        if (course.plannedItems().stream().noneMatch(TreatmentServiceItem::isChargeable))
            errors.add("NO_CHARGEABLE_ITEM");
        if (course.plannedItems().stream().filter(i -> i.kind() == ItemKind.RESTART_FEE).count() > 1)
            errors.add("DUPLICATE_RESTART_FEE");
        for (TreatmentServiceItem item : course.plannedItems()) {
            String prefix = item.itemId() + ":";
            for (String error : item.validateInputs()) errors.add(prefix + error);
            if (validFunding && course.fundingMode() == FundingMode.INSURANCE && item.isChargeable()) {
                BigDecimal delta = course.applicablePolicy().adjustmentFor(item);
                if (delta == null) errors.add(prefix + "MISSING_OR_UNRESOLVED_TERM");
                else if (item.baseInputsValid()) {
                    // Eligibility arithmetic only: no estimate line or charge created here.
                    BigDecimal base = item.kind() == ItemKind.MEDICATION
                            ? item.unitPrice().multiply(item.quantity()) : item.quotedBase();
                    if (base.add(delta).signum() < 0) errors.add(prefix + "NEGATIVE_ADJUSTED_BASE");
                }
            }
        }
        return List.copyOf(errors);
    }

    @Override public CostEstimate estimate(TreatmentCourse course) {
        List<String> errors = validate(course);
        if (!errors.isEmpty()) throw new EstimationException(errors);
        List<EstimateLine> pending = new ArrayList<>();
        try {
            FundingChargePolicy funding = course.fundingMode() == FundingMode.DIRECT
                    ? new DirectClientChargePolicy() : new InsuranceChargePolicy(course.applicablePolicy());
            for (TreatmentServiceItem item : course.plannedItems()) {
                if (!item.isChargeable()) continue;
                IChargeEstimation charge = item.kind() == ItemKind.MEDICATION
                        ? new MedicationCharge(item, funding) : new TreatmentServiceCharge(item, funding);
                pending.add(lineCalculator.calculate(charge));
            }
            return CostEstimate.complete(course, pending);
        } catch (RuntimeException failure) {
            throw new EstimationException("Calculation failed; no estimate completed", failure);
        } finally {
            pending.clear(); // Completed result has its own immutable list; failure keeps nothing.
        }
    }
}
