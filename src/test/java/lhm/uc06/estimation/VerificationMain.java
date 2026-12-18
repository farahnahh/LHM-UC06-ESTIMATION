package lhm.uc06.estimation;
import java.util.List;

/** Dependency-free runner: NOT JUnit. Use Maven/Jupiter for formal test execution. */
public final class VerificationMain {
    public static void main(String[] args) {
        List<Runnable> cases = List.of(
            VerificationCases::tc01,
            VerificationCases::tc02,
            VerificationCases::tc03,
            VerificationCases::tc04,
            VerificationCases::tc05,
            VerificationCases::tc06,
            VerificationCases::tc07,
            VerificationCases::tc08,
            VerificationCases::tc09,
            VerificationCases::tc10,
            VerificationCases::tc11,
            VerificationCases::tc12,
            VerificationCases::tc13,
            VerificationCases::tc14,
            VerificationCases::tc15,
            VerificationCases::tc16,
            VerificationCases::tc17,
            VerificationCases::tc18,
            VerificationCases::tc19,
            VerificationCases::tc20,
            VerificationCases::tc21,
            VerificationCases::tc22,
            VerificationCases::tc23);
        int passed = 0;
        for (int i = 0; i < cases.size(); i++) {
            try {
                cases.get(i).run();
                System.out.printf("PASS TC%02d%n", i + 1);
                passed++;
            } catch (Throwable t) {
                System.out.printf("FAIL TC%02d: %s%n", i + 1, t);
                t.printStackTrace(System.out);
            }
        }
        System.out.printf("Plain-Java verification: %d/%d case groups passed.%n", passed, cases.size());
        if (passed != cases.size()) throw new AssertionError("Verification failures");
    }
}
