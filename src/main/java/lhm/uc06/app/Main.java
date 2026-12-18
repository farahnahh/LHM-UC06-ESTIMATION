package lhm.uc06.app;
import java.io.*;
import java.nio.charset.StandardCharsets;

public final class Main {
    private Main() {}
    public static void main(String[] args) throws IOException {
        ConsoleApp.run(new InputStreamReader(System.in, StandardCharsets.UTF_8),
                new PrintWriter(System.out, true, StandardCharsets.UTF_8), SeedData.system());
    }
}
