package lhm.uc06.app;
import java.math.BigDecimal;
import java.util.List;
import lhm.uc06.domain.*;
import lhm.uc06.estimation.TreatmentCostEstimationSystem;

/** Synthetic demonstration data, NOT real patient data or tariffs. */
public final class SeedData {
    private SeedData() {}
    public static BigDecimal decimal(String value) {
        return value == null ? null : new BigDecimal(value);
    }
    public static List<ItemSpec> plan() {
        return List.of(
            new ItemSpec("S1", "Consultation", ItemKind.SERVICE, "CONSULT", decimal("100.00"), null, null, false, null),
            new ItemSpec("M1", "Medication", ItemKind.MEDICATION, "MED_A", null, decimal("2.50"), decimal("3"), false, null),
            new ItemSpec("R1", "Supplied restart fee", ItemKind.RESTART_FEE, "RESTART", decimal("15.00"), null, null, false, decimal("0")),
            new ItemSpec("S2", "External treatment", ItemKind.SERVICE, "EXTERNAL", decimal("80.00"), null, null, true, decimal("20.00")),
            new ItemSpec("N1", "Clinical report", ItemKind.NON_CHARGEABLE, null, null, null, null, false, null));
    }
    public static InsurancePolicy policy() {
        return new InsurancePolicy("P-01", "Demo insurer", List.of(
            new InsurancePolicy.Term(ItemKind.SERVICE, "CONSULT", decimal("10.00")),
            new InsurancePolicy.Term(ItemKind.MEDICATION, "MED_A", decimal("-2.50")),
            new InsurancePolicy.Term(ItemKind.RESTART_FEE, "RESTART", decimal("0.00")),
            new InsurancePolicy.Term(ItemKind.SERVICE, "EXTERNAL", decimal("5.00"))));
    }
    public static TreatmentCourse course(String id, FundingMode funding, InsurancePolicy policy, List<ItemSpec> items) {
        return new TreatmentCourse(id, new Client("C1", "Demo client"),
            new Practitioner("PR1", "Demo practitioner"), funding, policy, items);
    }
    public static TreatmentCostEstimationSystem system() {
        return new TreatmentCostEstimationSystem(List.of(
            course("D1", FundingMode.DIRECT, null, plan()),
            course("I1", FundingMode.INSURANCE, policy(), plan()),
            course("V1", FundingMode.DIRECT, null, List.of(
                new ItemSpec("BAD", "Missing quotation", ItemKind.SERVICE, "CONSULT",
                        null, null, null, false, null)))));
    }
}
