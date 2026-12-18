package lhm.uc06.estimation;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Jupiter adapter: one JUnit test per verified case group. */
final class UC06Test {
    @Test void tc01() { assertDoesNotThrow(VerificationCases::tc01); }
    @Test void tc02() { assertDoesNotThrow(VerificationCases::tc02); }
    @Test void tc03() { assertDoesNotThrow(VerificationCases::tc03); }
    @Test void tc04() { assertDoesNotThrow(VerificationCases::tc04); }
    @Test void tc05() { assertDoesNotThrow(VerificationCases::tc05); }
    @Test void tc06() { assertDoesNotThrow(VerificationCases::tc06); }
    @Test void tc07() { assertDoesNotThrow(VerificationCases::tc07); }
    @Test void tc08() { assertDoesNotThrow(VerificationCases::tc08); }
    @Test void tc09() { assertDoesNotThrow(VerificationCases::tc09); }
    @Test void tc10() { assertDoesNotThrow(VerificationCases::tc10); }
    @Test void tc11() { assertDoesNotThrow(VerificationCases::tc11); }
    @Test void tc12() { assertDoesNotThrow(VerificationCases::tc12); }
    @Test void tc13() { assertDoesNotThrow(VerificationCases::tc13); }
    @Test void tc14() { assertDoesNotThrow(VerificationCases::tc14); }
    @Test void tc15() { assertDoesNotThrow(VerificationCases::tc15); }
    @Test void tc16() { assertDoesNotThrow(VerificationCases::tc16); }
    @Test void tc17() { assertDoesNotThrow(VerificationCases::tc17); }
    @Test void tc18() { assertDoesNotThrow(VerificationCases::tc18); }
    @Test void tc19() { assertDoesNotThrow(VerificationCases::tc19); }
    @Test void tc20() { assertDoesNotThrow(VerificationCases::tc20); }
    @Test void tc21() { assertDoesNotThrow(VerificationCases::tc21); }
    @Test void tc22() { assertDoesNotThrow(VerificationCases::tc22); }
    @Test void tc23() { assertDoesNotThrow(VerificationCases::tc23); }
    // Native Jupiter examples supplement the common assertions and illustrate API usage.
    @Test void directTotalAndLineCount() {
        var system = lhm.uc06.app.SeedData.system();
        var course = system.findCourse("D1");
        var result = system.estimate(course);
        assertEquals(0, new java.math.BigDecimal("222.50").compareTo(result.total()));
        assertEquals(4, result.breakdown().size());
        assertSame(course, result.course());
        assertSame(result, result.breakdown().getFirst().owner());
    }
    @Test void invalidQuoteRejected() {
        var system = lhm.uc06.app.SeedData.system();
        var invalid = system.findCourse("V1");
        var error = assertThrows(EstimationException.class, () -> system.estimate(invalid));
        assertEquals(java.util.List.of("BAD:INVALID_QUOTE"), error.diagnostics());
        assertNull(system.findCourse("UNKNOWN"));
    }
}
