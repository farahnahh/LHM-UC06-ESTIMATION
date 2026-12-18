package lhm.uc06.app;
import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import lhm.uc06.domain.TreatmentCourse;
import lhm.uc06.estimation.ICostEstimation;
import lhm.uc06.estimation.EstimationException;
import lhm.uc06.estimation.CostEstimate;
import lhm.uc06.estimation.EstimateLine;

public final class ConsoleApp {
    private ConsoleApp() {}
    /** The supplied component is an authorised working context, not a login service. */
    public static void run(Reader input, PrintWriter out, ICostEstimation system) throws IOException {
        BufferedReader reader = new BufferedReader(input);
        out.println("UC06 - Prepare Treatment Cost Estimate");
        out.println("Prototype: supplied authorised working context.");
        while (true) {
            out.println("Enter course ID (or Q to cancel):"); out.flush();
            String id = reader.readLine();
            if (id == null || id.trim().equalsIgnoreCase("Q")) {
                out.println("Cancelled; no estimate."); out.flush(); return;
            }
            TreatmentCourse course = system.findCourse(id.trim());
            if (course == null) {
                out.println("Course unavailable."); continue;
            }
            out.printf("Course %s | Client: %s | Contact: %s | Funding: %s%n",
                    course.courseId(), course.client().displayName(), course.contact().displayName(), course.fundingMode());
            if (course.applicablePolicy() != null)
                out.println("Supplied policy: " + course.applicablePolicy().policyId() + " | " + course.applicablePolicy().insurerName());
            for (var item : course.plannedItems()) {
                out.printf("%s | %s | %s | type=%s | quote=%s | unit=%s | qty=%s | provider required=%s | addition=%s%n",
                    item.itemId(), item.description(), item.kind(), item.typeCode(), item.quotedBase(), item.unitPrice(),
                    item.quantity(), item.providerRequired(), item.providerAddition());
                if (course.applicablePolicy() != null && item.isChargeable())
                    out.println("  Supplied adjustment: " + course.applicablePolicy().adjustmentFor(item));
            }
            out.println("Confirm supplied plan and funding? (Y to estimate; anything else cancels):"); out.flush();
            String answer = reader.readLine();
            if (answer == null || !answer.trim().equalsIgnoreCase("Y")) {
                out.println("Cancelled; no estimate."); out.flush(); return;
            }
            var errors = system.validate(course);
            if (!errors.isEmpty()) {
                out.println("Estimate rejected: " + String.join("; ", errors)); out.flush(); return;
            }
            try {
                CostEstimate result = system.estimate(course);
                out.println(render(result)); // Render only after complete successful result.
            } catch (EstimationException failure) {
                out.println("Estimate rejected: " + String.join("; ", failure.diagnostics()));
            }
            out.flush(); return;
        }
    }

    private static BigDecimal rounded(BigDecimal amount) { return amount.setScale(2, RoundingMode.HALF_UP); }
    private static String gbp(BigDecimal amount) { return "GBP " + rounded(amount).toPlainString(); }

    public static String render(CostEstimate result) {
        StringBuilder text = new StringBuilder("COMPLETED ESTIMATE | " + result.course().courseId() + "\n");
        text.append("Item | description | base | adjusted base | provider | amount\n");
        BigDecimal displayedLineSum = BigDecimal.ZERO;
        for (EstimateLine line : result.breakdown()) {
            text.append(String.join(" | ", line.sourceItem().itemId(), line.description(),
                    gbp(line.base()), gbp(line.adjustedBase()), gbp(line.providerAddition()), gbp(line.amount()))).append('\n');
            displayedLineSum = displayedLineSum.add(rounded(line.amount()));
        }
        text.append("TOTAL: ").append(gbp(result.total()));
        if (displayedLineSum.compareTo(rounded(result.total())) != 0)
            text.append("\nRounded displayed lines sum to ").append(gbp(displayedLineSum))
                .append("; total is rounded from exact sum ").append(result.total().toPlainString()).append(".");
        return text.toString();
    }
}
