package lhm.uc06.domain;
import java.util.Objects;

public final class Client {
    private final String clientId, name;
    public Client(String clientId, String name) {
        this.clientId = Objects.requireNonNull(clientId);
        this.name = Objects.requireNonNull(name);
    }
    public String clientId() { return clientId; }
    public String name() { return name; }
    public String displayName() { return name; }
}
