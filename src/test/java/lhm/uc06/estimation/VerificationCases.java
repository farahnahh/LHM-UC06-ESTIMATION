package lhm.uc06.estimation;

import java.io.*;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import lhm.uc06.app.*;
import lhm.uc06.charge.*;
import lhm.uc06.domain.*;
import lhm.uc06.funding.*;
import static lhm.uc06.app.SeedData.decimal;
import static lhm.uc06.domain.ItemKind.*;

/** Independent case assertions usable by both the JUnit adapter and dependency-free runner. */
final class VerificationCases {
    private VerificationCases() {}
    static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
    static void equal(Object expected, Object actual) {
        check(Objects.equals(expected, actual), "Expected " + expected + ", actual " + actual);
    }
    static void money(String expected, BigDecimal actual) {
        check(actual != null && decimal(expected).compareTo(actual) == 0,
                "Expected decimal " + expected + ", actual " + actual);
    }
    static <T extends Throwable> T rejected(Class<T> type, Runnable action) {
        try { action.run(); }
        catch (Throwable t) {
            if (type.isInstance(t)) return type.cast(t);
            throw new AssertionError("Wrong exception: " + t, t);
        }
        throw new AssertionError("Expected rejection " + type.getSimpleName());
    }
    static TreatmentCourse direct(ItemSpec... items) {
        return SeedData.course("D", FundingMode.DIRECT, null, List.of(items));
    }
    static TreatmentCourse insured(InsurancePolicy p, ItemSpec... items) {
        return SeedData.course("I", FundingMode.INSURANCE, p, List.of(items));
    }
    static TreatmentCostEstimationSystem system(TreatmentCourse c) {
        return new TreatmentCostEstimationSystem(List.of(c));
    }
    static ItemSpec service(String id, String code, String quote) {
        return item(id, SERVICE, code, quote, null, null, false, null);
    }
    static ItemSpec med(String id, String code, String unit, String qty) {
        return item(id, MEDICATION, code, null, unit, qty, false, null);
    }
    static ItemSpec item(String id, ItemKind kind, String code, String quote, String unit,
                         String qty, boolean required, String addition) {
        return new ItemSpec(id, "Description " + id, kind, code, decimal(quote), decimal(unit),
                decimal(qty), required, decimal(addition));
    }
    static InsurancePolicy policy(InsurancePolicy.Term... terms) {
        return new InsurancePolicy("P", "Synthetic insurer", List.of(terms));
    }
    static InsurancePolicy.Term term(ItemKind kind, String key, String delta) {
        return new InsurancePolicy.Term(kind, key, decimal(delta));
    }

    // Snapshot includes all source state named by BR20; no production expected-value helpers used.
    static List<Object> snapshot(TreatmentCourse c) {
        List<Object> state = new ArrayList<>();
        Collections.addAll(state, c, c.courseId(), c.fundingMode(), c.client(), c.client().clientId(),
                c.client().name(), c.contact(), c.contact().practitionerId(), c.contact().name(),
                c.applicablePolicy(), c.plannedItems());
        if (c.applicablePolicy() != null) {
            var p = c.applicablePolicy();
            Collections.addAll(state, p.policyId(), p.insurerName(), p.terms());
        }
        for (var i : c.plannedItems())
            Collections.addAll(state, i, i.course(), i.itemId(), i.description(), i.kind(),
                    i.typeCode(), i.quotedBase(), i.unitPrice(), i.quantity(), i.providerRequired(), i.providerAddition());
        return state;
    }
    static String console(String input, ICostEstimation system) {
        StringWriter buffer = new StringWriter();
        try { ConsoleApp.run(new StringReader(input), new PrintWriter(buffer), system); }
        catch (IOException e) { throw new AssertionError(e); }
        return buffer.toString();
    }
    static void noCalculation(TreatmentCourse course, List<String> diagnostics) {
        AtomicInteger calls = new AtomicInteger();
        var system = new TreatmentCostEstimationSystem(List.of(course), charge -> {
            calls.incrementAndGet(); return charge.estimateLine();
        });
        var before = snapshot(course);
        equal(diagnostics, system.validate(course));
        equal(diagnostics, rejected(EstimationException.class, () -> system.estimate(course)).diagnostics());
        equal(0, calls.get()); equal(before, snapshot(course));
    }
    static void tc01() {
        var s = SeedData.system();
        var c = s.availableCourses().stream().filter(x -> x.courseId().equals("D1")).findFirst().orElseThrow();
        var before = snapshot(c);
        check(s.findCourse("D1") == c, "Lookup preserves identity");
        equal(before, snapshot(c));
    }
    static void tc02() {
        var course = SeedData.course("D1", FundingMode.DIRECT, null, SeedData.plan());
        var lookalike = SeedData.course("D1", FundingMode.DIRECT, null, SeedData.plan());
        AtomicInteger calls = new AtomicInteger();
        var s = new TreatmentCostEstimationSystem(List.of(course), charge -> {
            calls.incrementAndGet(); return charge.estimateLine();
        });
        equal(null, s.findCourse("UNKNOWN")); equal(null, s.findCourse(null));
        equal(List.of("Course unavailable"), s.validate(lookalike));
        equal(List.of("Course unavailable"), s.validate(null));
        equal(List.of("Course unavailable"), rejected(EstimationException.class, () -> s.estimate(lookalike)).diagnostics());
        rejected(EstimationException.class, () -> s.estimate(null));
        equal(0, calls.get());
        String out = console("UNKNOWN\nQ\n", s);
        check(out.contains("Course unavailable.") && !out.contains("Demo client")
                && !out.contains("COMPLETED ESTIMATE"), "Unknown lookup leaks details");
        String retry = console("UNKNOWN\nD1\nY\n", s);
        check(retry.contains("Course unavailable.") && retry.contains("TOTAL: GBP 222.50"), "Retry failed");
    }
    static void tc03() {
        var c = direct(service("S", "A", "10"));
        AtomicInteger calls = new AtomicInteger();
        AtomicInteger validationCalls = new AtomicInteger();
        AtomicInteger estimateCalls = new AtomicInteger();
        var s = new TreatmentCostEstimationSystem(List.of(c), charge -> { calls.incrementAndGet(); return charge.estimateLine(); });
        ICostEstimation observed = new ICostEstimation() {
            @Override public TreatmentCourse findCourse(String id) { return s.findCourse(id); }
            @Override public List<String> validate(TreatmentCourse course) {
                validationCalls.incrementAndGet(); return s.validate(course);
            }
            @Override public CostEstimate estimate(TreatmentCourse course) {
                estimateCalls.incrementAndGet(); return s.estimate(course);
            }
        };
        for (String input : List.of("Q\n", "D\nN\n", "D\n", "UNKNOWN\nQ\n", "")) {
            String out = console(input, observed);
            check(out.contains("Cancelled; no estimate.") && !out.contains("COMPLETED ESTIMATE"), "Cancellation did not stop");
        }
        equal(0, calls.get()); equal(0, validationCalls.get()); equal(0, estimateCalls.get());
    }
    static void tc04() {
        var c = direct(service("S", "A", "100"), med("M", "B", "2.50", "3"),
                item("R", RESTART_FEE, "R", "15", null, null, false, null));
        var direct = new DirectClientChargePolicy();
        var s = new TreatmentServiceCharge(c.plannedItems().get(0), direct).estimateLine();
        var m = new MedicationCharge(c.plannedItems().get(1), direct).estimateLine();
        var r = new TreatmentServiceCharge(c.plannedItems().get(2), direct).estimateLine();
        money("100", s.base()); money("7.50", m.base()); money("15", r.base());
        equal(null, s.owner()); equal(null, m.owner()); equal(null, r.owner());
        rejected(IllegalArgumentException.class, () -> new MedicationCharge(c.plannedItems().get(0), direct));
        rejected(IllegalArgumentException.class, () -> new TreatmentServiceCharge(c.plannedItems().get(1), direct));
    }
    static void tc05() {
        for (String quote : Arrays.asList(null, "-1")) {
            var c = direct(service("S", "A", quote));
            equal(List.of("INVALID_QUOTE"), c.plannedItems().getFirst().validateInputs());
            noCalculation(c, List.of("S:INVALID_QUOTE"));
        }
        for (String unit : Arrays.asList(null, "-1")) {
            var c = direct(med("M", "A", unit, "1"));
            equal(List.of("INVALID_UNIT_PRICE"), c.plannedItems().getFirst().validateInputs());
            noCalculation(c, List.of("M:INVALID_UNIT_PRICE"));
        }
        for (String qty : Arrays.asList(null, "0", "-1")) {
            var c = direct(med("M", "A", "2", qty));
            equal(List.of("INVALID_QUANTITY"), c.plannedItems().getFirst().validateInputs());
            noCalculation(c, List.of("M:INVALID_QUANTITY"));
        }
        var valid = direct(service("S", "A", "0"), med("M", "B", "2", "0.5"), med("Z", "B", "0", "1"));
        equal(List.of(), system(valid).validate(valid)); money("1", system(valid).estimate(valid).total());
    }
    static void tc06() {
        for (ItemSpec spec : List.of(
                item("S", SERVICE, "A", "10", null, null, true, null),
                item("S", SERVICE, "A", "10", null, null, true, "-1"),
                item("S", SERVICE, "A", "10", null, null, false, "1"),
                item("S", NON_CHARGEABLE, null, null, null, null, true, "0"))) {
            var c = direct(spec);
            equal(List.of("INVALID_PROVIDER_ADDITION"), c.plannedItems().getFirst().validateInputs());
            noCalculation(c, spec.kind() == NON_CHARGEABLE
                    ? List.of("NO_CHARGEABLE_ITEM", "S:INVALID_PROVIDER_ADDITION")
                    : List.of("S:INVALID_PROVIDER_ADDITION"));
        }
        for (String a : Arrays.asList(null, "0")) {
            var c = direct(item("S", SERVICE, "A", "10", null, null, false, a));
            equal(List.of(), c.plannedItems().getFirst().validateInputs());
            money("10", system(c).estimate(c).total());
        }
        var zero = direct(item("S", SERVICE, "A", "10", null, null, true, "0"));
        money("10", system(zero).estimate(zero).total());
    }
    static void tc07() {
        var c = SeedData.course("I1", FundingMode.INSURANCE, SeedData.policy(), SeedData.plan());
        var s = c.plannedItems().get(0);
        var m = c.plannedItems().get(1);
        FundingChargePolicy d = new DirectClientChargePolicy(), i = new InsuranceChargePolicy(c.applicablePolicy());
        IChargeEstimation[] combinations = {new TreatmentServiceCharge(s, d), new MedicationCharge(m, d),
                new TreatmentServiceCharge(s, i), new MedicationCharge(m, i)};
        String[] expected = {"100", "7.50", "110", "5"};
        for (int k = 0; k < combinations.length; k++) money(expected[k], combinations[k].estimateLine().amount());
        // Concrete charge must delegate to the supplied implementor, not hardcode a funding type.
        AtomicInteger calls = new AtomicInteger();
        FundingChargePolicy testPolicy = (base, item) -> { calls.incrementAndGet(); return base.add(decimal("1")); };
        money("101", new TreatmentServiceCharge(s, testPolicy).estimateLine().amount());
        equal(1, calls.get());
    }
    static void tc08() {
        var p = policy(term(SERVICE, "A", "0"), term(MEDICATION, "A", "3"));
        var c = insured(p, service("S", "A", "10"), med("M", "A", "2", "1"),
                service("X", "MISSING", "10"), service("N", null, "10"));
        var items = c.plannedItems();
        money("0", p.adjustmentFor(items.get(0))); money("3", p.adjustmentFor(items.get(1)));
        equal(null, p.adjustmentFor(items.get(2))); equal(null, p.adjustmentFor(items.get(3)));
        equal(null, p.adjustmentFor(null)); equal(2, p.terms().size());
    }
    static void tc09() {
        for (String amount : List.of("2", "3")) {
            rejected(IllegalArgumentException.class,
                    () -> policy(term(SERVICE, "A", "2"), term(SERVICE, "A", amount)));
        }
        var p = policy(term(SERVICE, "A", "2"));
        for (var status : List.of(ItemSpec.Applicability.UNRESOLVED, ItemSpec.Applicability.AMBIGUOUS))
            rejected(IllegalArgumentException.class, () -> insured(p,
                    new ItemSpec("S", "Service", SERVICE, "A", decimal("10"), null, null, false, null, status)));
    }
    static void tc10() {
        var item = direct(service("S", "A", "10")).plannedItems().getFirst();
        money("0", new InsuranceChargePolicy(policy(term(SERVICE, "A", "-10"))).adjust(decimal("10"), item));
        rejected(IllegalArgumentException.class,
                () -> new InsuranceChargePolicy(policy(term(SERVICE, "A", "-10.01"))).adjust(decimal("10"), item));
        money("13", new InsuranceChargePolicy(policy(term(SERVICE, "A", "3"))).adjust(decimal("10"), item));
        money("10", new DirectClientChargePolicy().adjust(decimal("10"), item));
        rejected(IllegalArgumentException.class, () -> new DirectClientChargePolicy().adjust(decimal("-1"), item));
        rejected(IllegalArgumentException.class, () -> new DirectClientChargePolicy().adjust(decimal("1"), null));
        rejected(IllegalArgumentException.class, () -> new InsuranceChargePolicy(policy()).adjust(decimal("10"), item));
    }
    static void tc11() {
        noCalculation(SeedData.course("D", FundingMode.DIRECT, policy(), List.of(service("S", "A", "10"))),
                List.of("FUNDING_CONTEXT"));
        noCalculation(insured(null, service("S", "A", "10")), List.of("FUNDING_CONTEXT"));
    }
    static void tc12() {
        noCalculation(direct(), List.of("NO_CHARGEABLE_ITEM"));
        noCalculation(direct(item("N", NON_CHARGEABLE, null, null, null, null, false, null)),
                List.of("NO_CHARGEABLE_ITEM"));
    }
    static void tc13() {
        noCalculation(insured(policy(), service("S", "A", "10")), List.of("S:MISSING_OR_UNRESOLVED_TERM"));
        noCalculation(insured(policy(term(SERVICE, "A", "-11")), service("S", "A", "10")),
                List.of("S:NEGATIVE_ADJUSTED_BASE"));
    }
    static void tc14() {
        noCalculation(direct(item("R1", RESTART_FEE, "R", "5", null, null, false, null),
                item("R2", RESTART_FEE, "R", "5", null, null, false, null)), List.of("DUPLICATE_RESTART_FEE"));
    }
    static void assertEstimate(String id, FundingMode mode, InsurancePolicy p, String[] bases,
                               String[] adjusted, String[] providers, String[] amounts, String total) {
        var c = SeedData.course(id, mode, p, SeedData.plan());
        var before = snapshot(c);
        var sys = system(c);
        var available = Set.copyOf(sys.availableCourses());
        equal(List.of(), sys.validate(c));
        var result = sys.estimate(c);
        check(result.course() == c, "Wrong course");
        equal(4, result.breakdown().size());
        var identities = Collections.newSetFromMap(new IdentityHashMap<EstimateLine, Boolean>());
        for (int k = 0; k < 4; k++) {
            var line = result.breakdown().get(k);
            check(identities.add(line), "Line reused");
            check(line.sourceItem() == c.plannedItems().get(k), "Source/order mismatch");
            check(line.owner() == result, "Ownership mismatch");
            equal(c.plannedItems().get(k).description(), line.description());
            money(bases[k], line.base()); money(adjusted[k], line.adjustedBase());
            money(providers[k], line.providerAddition()); money(amounts[k], line.amount());
        }
        money(total, result.total());
        equal(before, snapshot(c)); equal(available, sys.availableCourses());
    }
    static void tc15() {
        assertEstimate("D1", FundingMode.DIRECT, null,
                new String[]{"100", "7.50", "15", "80"}, new String[]{"100", "7.50", "15", "80"},
                new String[]{"0", "0", "0", "20"}, new String[]{"100", "7.50", "15", "100"}, "222.50");
    }
    static void tc16() {
        assertEstimate("I1", FundingMode.INSURANCE, SeedData.policy(),
                new String[]{"100", "7.50", "15", "80"}, new String[]{"110", "5", "15", "85"},
                new String[]{"0", "0", "0", "20"}, new String[]{"110", "5", "15", "105"}, "235");
    }
    static void tc17() {
        var c = insured(policy(), item("M", MEDICATION, "A", null, "-1", "0", true, null),
                service("S", "B", null));
        noCalculation(c, List.of("M:INVALID_UNIT_PRICE", "M:INVALID_QUANTITY", "M:INVALID_PROVIDER_ADDITION",
                "M:MISSING_OR_UNRESOLVED_TERM", "S:INVALID_QUOTE", "S:MISSING_OR_UNRESOLVED_TERM"));
        String out = console("I\nY\n", system(c));
        check(out.contains("Estimate rejected:") && !out.contains("COMPLETED ESTIMATE"), "AF3 console incorrect");
    }
    static void tc18() {
        var c = direct(service("S1", "A", "10"), service("S2", "B", "20"));
        var before = snapshot(c);
        AtomicInteger calls = new AtomicInteger();
        List<EstimateLine> observedFirst = new ArrayList<>(); // Test instrumentation only.
        var s = new TreatmentCostEstimationSystem(List.of(c), charge -> {
            if (calls.incrementAndGet() == 2) throw new IllegalStateException("Injected calculation failure");
            var line = charge.estimateLine();
            observedFirst.add(line);
            return line;
        });
        equal(List.of(), s.validate(c));
        var failure = rejected(EstimationException.class, () -> s.estimate(c));
        check(failure.getCause() instanceof IllegalStateException, "Cause not retained");
        equal(List.of("Calculation failed; no estimate completed"), failure.diagnostics());
        equal(2, calls.get()); equal(1, observedFirst.size());
        money("10", observedFirst.getFirst().amount()); equal(null, observedFirst.getFirst().owner());
        equal(before, snapshot(c));
        calls.set(0); observedFirst.clear();
        String out = console("D\nY\n", s);
        check(out.contains("Calculation failed; no estimate completed") && !out.contains("COMPLETED ESTIMATE")
                && !out.contains("TOTAL:"), "Partial result emitted");
        equal(2, calls.get()); equal(1, observedFirst.size()); equal(null, observedFirst.getFirst().owner());
        equal(before, snapshot(c));
        money("30", system(c).estimate(c).total());
    }
    static void tc19() {
        var s = SeedData.system();
        var c = s.findCourse("D1");
        var before = snapshot(c);
        var first = s.estimate(c); var second = s.estimate(c);
        check(first != second, "Estimate reused");
        for (int k = 0; k < first.breakdown().size(); k++) {
            check(first.breakdown().get(k) != second.breakdown().get(k), "Line reused");
            check(first.breakdown().get(k).owner() == first, "Owner changed");
            check(second.breakdown().get(k).owner() == second, "Owner changed");
        }
        rejected(EstimationException.class, () -> s.estimate(s.findCourse("V1")));
        equal(before, snapshot(c)); money("222.50", first.total()); money("222.50", second.total());
    }
    static void tc20() {
        var c = direct(service("S", "A", "10"), service("T", "B", "20"));
        var s = system(c);
        var item = c.plannedItems().getFirst();
        check(item.course() == c, "Missing inverse association");
        rejected(NullPointerException.class, () -> new TreatmentCourse("X", null, c.contact(), FundingMode.DIRECT, null, List.of()));
        rejected(NullPointerException.class, () -> new TreatmentCourse("X", c.client(), null, FundingMode.DIRECT, null, List.of()));
        rejected(NullPointerException.class, () -> new TreatmentServiceCharge(null, new DirectClientChargePolicy()));
        rejected(NullPointerException.class, () -> new TreatmentServiceCharge(item, null));
        rejected(NullPointerException.class, () -> new InsuranceChargePolicy(null));
        rejected(NullPointerException.class, () -> new EstimateLine(null, decimal("1"), decimal("1"), decimal("0")));
        rejected(NullPointerException.class, () -> CostEstimate.complete(null, List.of()));
        rejected(IllegalArgumentException.class, () -> direct(service("S", "A", "10"), service("S", "A", "1")));
        rejected(IllegalArgumentException.class, () -> new TreatmentCostEstimationSystem(List.of(c, direct())));
        rejected(UnsupportedOperationException.class, () -> c.plannedItems().clear());
        rejected(UnsupportedOperationException.class, () -> s.availableCourses().clear());
        var p = policy(term(SERVICE, "A", "1"));
        rejected(UnsupportedOperationException.class, () -> p.suppliedAdjustments().get(SERVICE).put("X", decimal("1")));
        rejected(UnsupportedOperationException.class, () -> p.terms().clear());
        var result = s.estimate(c);
        rejected(UnsupportedOperationException.class, () -> result.breakdown().clear());
        rejected(IllegalArgumentException.class, () -> CostEstimate.complete(c, result.breakdown()));
        var pending = new TreatmentServiceCharge(item, new DirectClientChargePolicy()).estimateLine();
        rejected(IllegalArgumentException.class, () -> CostEstimate.complete(c, List.of(pending, result.breakdown().get(1))));
        equal(null, pending.owner()); // no partial attachment on failure
        rejected(IllegalArgumentException.class, () -> CostEstimate.complete(c, List.of(pending, pending)));
        var later = new TreatmentServiceCharge(c.plannedItems().get(1), new DirectClientChargePolicy()).estimateLine();
        rejected(IllegalArgumentException.class, () -> CostEstimate.complete(c, List.of(later, pending)));
        equal(null, pending.owner()); equal(null, later.owner());
        rejected(IllegalArgumentException.class, () -> CostEstimate.complete(c, List.of()));
        check(result.breakdown().getFirst().owner() == result, "Ownership changed after invalid assembly");
        // Shared client/practitioner/policy and line-source multiplicities allow multiple courses/results.
        var a = new TreatmentCourse("A", c.client(), c.contact(), FundingMode.INSURANCE, p, List.of(service("A", "A", "1")));
        var b = new TreatmentCourse("B", c.client(), c.contact(), FundingMode.INSURANCE, p, List.of(service("B", "A", "1")));
        var shared = new TreatmentCostEstimationSystem(List.of(a, b));
        money("2", shared.estimate(a).total()); money("2", shared.estimate(b).total());
    }
    static void tc21() {
        var c = direct(service("S", "A", "0.005"), service("T", "B", "0.005"));
        var result = system(c).estimate(c);
        money("0.005", result.breakdown().get(0).amount()); money("0.005", result.breakdown().get(1).amount());
        money("0.010", result.total());
        String out = ConsoleApp.render(result);
        check(out.contains("TOTAL: GBP 0.01") && out.contains("Rounded displayed lines sum to GBP 0.02")
                && out.contains("exact sum 0.010"), "Rounding reconciliation missing");
    }
    static void tc22() {
        var c = insured(policy(term(SERVICE, "A", "2")), service("S", "A", "10"));
        var before = snapshot(c);
        equal("Demo client", c.client().displayName()); equal("Demo practitioner", c.contact().displayName());
        equal(1, c.plannedItems().size()); money("2", c.applicablePolicy().adjustmentFor(c.plannedItems().getFirst()));
        var result = system(c).estimate(c);
        money("12", result.breakdown().getFirst().amount()); money("12", result.total());
        equal(before, snapshot(c));
    }

    // TC23: regression for the externally accessible completed-result factory in v1.
    static void tc23() {
        try {
            var factory = CostEstimate.class.getDeclaredMethod("complete", TreatmentCourse.class, List.class);
            int m = factory.getModifiers();
            check(!java.lang.reflect.Modifier.isPublic(m)
                    && !java.lang.reflect.Modifier.isProtected(m)
                    && !java.lang.reflect.Modifier.isPrivate(m),
                    "Completed-estimate assembly is not package-private");
            for (var constructor : CostEstimate.class.getDeclaredConstructors())
                check(java.lang.reflect.Modifier.isPrivate(constructor.getModifiers()),
                        "Completed-estimate constructor is accessible");
            check(Arrays.stream(CostEstimate.class.getMethods()).noneMatch(x -> x.getName().equals("complete")),
                    "Completed result factory present on public API");
        } catch (NoSuchMethodException e) {
            throw new AssertionError(e);
        }
        var invalid = direct(service("S", "A", null));
        noCalculation(invalid, List.of("S:INVALID_QUOTE"));
        var valid = direct(service("S", "A", "10"));
        money("10", system(valid).estimate(valid).total());
    }
}
