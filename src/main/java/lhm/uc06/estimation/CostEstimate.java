package lhm.uc06.estimation;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import lhm.uc06.domain.TreatmentCourse;
import lhm.uc06.domain.TreatmentServiceItem;

public final class CostEstimate {
    private final TreatmentCourse course;
    private final List<EstimateLine> lines;

    private CostEstimate(TreatmentCourse course, List<EstimateLine> pending) {
        this.course = Objects.requireNonNull(course);
        lines = List.copyOf(pending);
        List<TreatmentServiceItem> expected = course.plannedItems().stream()
                .filter(TreatmentServiceItem::isChargeable).toList();
        if (lines.isEmpty() || lines.size() != expected.size())
            throw new IllegalArgumentException("Incomplete estimate");
        // Validate the entire batch BEFORE attaching any owner; identity and order matter.
        for (int n = 0; n < lines.size(); n++) {
            EstimateLine line = lines.get(n);
            if (line.owner() != null || line.sourceItem() != expected.get(n))
                throw new IllegalArgumentException("Wrong source item, order or existing owner");
        }
        for (EstimateLine line : lines) line.attachTo(this);
    }
    /** Package-private assembly: only the trusted estimation layer may create a completed result. */
    static CostEstimate complete(TreatmentCourse course, List<EstimateLine> pending) {
        return new CostEstimate(course, pending);
    }
    public TreatmentCourse course() { return course; }
    public List<EstimateLine> breakdown() { return lines; }
    public BigDecimal total() {
        return lines.stream().map(EstimateLine::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
