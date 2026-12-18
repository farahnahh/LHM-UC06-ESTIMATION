package lhm.uc06.estimation;
import java.util.List;
import lhm.uc06.domain.TreatmentCourse;

/** One public application-facing component contract (A1 §5.2). */
public interface ICostEstimation {
    TreatmentCourse findCourse(String id);
    List<String> validate(TreatmentCourse course);
    CostEstimate estimate(TreatmentCourse course);
}
