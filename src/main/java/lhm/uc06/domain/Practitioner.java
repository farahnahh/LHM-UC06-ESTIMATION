package lhm.uc06.domain;
import java.util.Objects;

public final class Practitioner {
    private final String practitionerId, name;
    public Practitioner(String practitionerId, String name) {
        this.practitionerId = Objects.requireNonNull(practitionerId);
        this.name = Objects.requireNonNull(name);
    }
    public String practitionerId() { return practitionerId; }
    public String name() { return name; }
    public String displayName() { return name; }
}
