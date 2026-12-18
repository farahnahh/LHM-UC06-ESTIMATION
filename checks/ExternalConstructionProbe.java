// Intentionally non-compiling external caller: expected to fail access checking.
package external;
import java.math.BigDecimal;
import java.util.List;
import lhm.uc06.app.SeedData;
import lhm.uc06.domain.*;
import lhm.uc06.estimation.*;
public class ExternalConstructionProbe {
    public static void main(String[] args) {
        var course = SeedData.course("X", FundingMode.DIRECT, null,
            List.of(new ItemSpec("S", "Missing quote", ItemKind.SERVICE, "A",
                    null, null, null, false, null)));
        var forged = new EstimateLine(course.plannedItems().getFirst(),
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
        CostEstimate.complete(course, List.of(forged)); // must not be externally accessible
    }
}
