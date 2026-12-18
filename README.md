# UC06 – Prepare Treatment Cost Estimate

Java 21 / Maven project reconstructed from the Appendix D software listing.

## Provenance
This is a recovery reconstruction, not the original standalone project archive. See `RECOVERY_PROVENANCE.txt`.

## Build and run
```bash
mvn clean verify
java -jar target/uc06-estimation-1.0.1.jar
```

## Dependency-free verification
```bash
bash verify-local.sh
```

The `checks/ExternalConstructionProbe.java` file is an intentional compile-negative probe and is not part of the normal Maven source roots.
