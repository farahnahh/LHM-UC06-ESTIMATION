package lhm.uc06.estimation;
import java.util.List;
import java.util.ArrayList;

/** Controlled application failure, separate from successful-return OCL contracts. */
public final class EstimationException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    private final ArrayList<String> diagnostics;
    EstimationException(List<String> diagnostics) {
        super(String.join("; ", diagnostics));
        this.diagnostics = new ArrayList<>(diagnostics);
    }
    EstimationException(String message, Throwable cause) {
        super(message, cause);
        diagnostics = new ArrayList<>(List.of(message));
    }
    public List<String> diagnostics() { return List.copyOf(diagnostics); }
}
