# LHM UC06 – Prepare Treatment Cost Estimate

Java 21 / Maven console prototype for **UC06 – Prepare Treatment Cost Estimate** (LH Medical Company case study).

- **Module:** Applied Software Engineering (`CP6UA19O`, Level 6)
- **Institution:** University of West London (Ras al Khaimah Campus, UAE)
- **Assessment:** Assignment 2 – Component Software Development (Element 1)
- **Release:** `1.0.1` (`target/uc06-estimation-1.0.1.jar`)

## Overview

A contact practitioner enters a treatment-course identifier, reviews the displayed plan, and confirms (`Y`) to produce an itemised estimate using exact `BigDecimal` arithmetic. Invalid plans throw `EstimationException` with ordered diagnostics before calculation begins; runtime calculation failures clear pending lines in `finally` so no partial estimate is exposed.

## Project Structure

```text
.gitignore                               Build and IDE ignore rules
pom.xml                                  Maven build (Java 21, JUnit Jupiter 5.11.4, Surefire 3.5.2)
verify-local.sh                          Plain javac (-Xlint:all -Werror) + VerificationMain script
RECOVERED_FILE_HASHES.txt                Baseline SHA-256 checksums (commit bf22921)
RECOVERY_PROVENANCE.txt                  Source-archive provenance notice and file inventory
specification/
  UC06_OCL_v2.ocl                        OCL 2.4 constraints specification
checks/
  ExternalConstructionProbe.java         Compile-negative probe outside Maven source roots
src/
  main/java/lhm/uc06/
    app/                                 ConsoleApp, Main, SeedData
    domain/                              Client, FundingMode, InsurancePolicy, ItemKind, ItemSpec,
                                         Practitioner, TreatmentCourse, TreatmentServiceItem
    estimation/                          CostEstimate, EstimateLine, EstimationException,
                                         ICostEstimation, LineCalculator, TreatmentCostEstimationSystem
    charge/                              IChargeEstimation, TreatmentCharge,
                                         MedicationCharge, TreatmentServiceCharge
    funding/                             IFundingChargeAdjustment, FundingChargePolicy,
                                         DirectClientChargePolicy, InsuranceChargePolicy
  test/java/lhm/uc06/estimation/
    UC06Test.java                        JUnit 5 test suite
    VerificationCases.java               Verification cases TC01–TC23
    VerificationMain.java                Dependency-free runner for TC01–TC23
```

## Architecture and Design

The Assignment 1 logical component assembly is realised in-process across five packages:

| Interface | Provider → Consumer | Signatures |
|---|---|---|
| `ICostEstimation` | Estimation → `ConsoleApp` | `findCourse(String id)`, `validate(TreatmentCourse course)`, `estimate(TreatmentCourse course)` |
| `IChargeEstimation` | Charge → Estimation | `estimateLine()` |
| `IFundingChargeAdjustment` | Funding → Charge | `adjust(BigDecimal base, TreatmentServiceItem item)` |

The **Bridge** pattern separates two independent dimensions of variation:
- **Charge calculation:** `TreatmentCharge` → `TreatmentServiceCharge`, `MedicationCharge`
- **Funding adjustment:** `FundingChargePolicy` → `DirectClientChargePolicy`, `InsuranceChargePolicy`

Key implementation details:
- **Exact money:** `CostEstimate.total()` sums exact `BigDecimal` line amounts; two-decimal `HALF_UP` rounding is restricted to display output.
- **Controlled assembly:** `CostEstimate` uses a `private` constructor and package-private `complete(...)` factory, verified by `TC23` and `checks/ExternalConstructionProbe.java`.
- **Fail-fast validation:** Missing or invalid monetary inputs, missing insurance terms, and negative adjusted bases raise errors rather than defaulting to zero.

## Seed Data (`SeedData`)

| Course | Funding | Expected result |
|---|---|---|
| `D1` | Direct | 4 chargeable lines (`N1` skipped) — `TOTAL: GBP 222.50` |
| `I1` | Insurance | `S1` 110.00, `M1` 5.00, `R1` 15.00, `S2` 105.00 (incl. provider 20.00) — `TOTAL: GBP 235.00` |
| `V1` | Direct | Rejected: `BAD:INVALID_QUOTE` |
| `UNKNOWN` / `Q` | — | Course unavailable / cancelled; no estimate |

## Build and Run

With JDK 21 and Maven (from the `pom.xml` directory):
```bash
mvn clean verify
java -jar target/uc06-estimation-1.0.1.jar
```

Without Maven (bash, JDK 21):
```bash
bash verify-local.sh
```

Without Maven (Windows, with compiled `target\classes` and `target\test-classes`):
```powershell
java -cp "target\classes;target\test-classes" lhm.uc06.estimation.VerificationMain
java -cp "target\classes;target\test-classes" lhm.uc06.app.Main
```

## Verification and Scope Notes

- **Archived Maven / Surefire** (OpenJDK 21.0.13.1, Maven 3.9.9, JUnit Jupiter 5.11.4, Surefire 3.5.2): **25/25 passed** (0 failures, 0 errors, 0 skipped).
- **Local plain-Java run** (14 December 2026, `-Xlint:all -Werror`): `VerificationMain` passed **23/23 case groups**; five console outputs matched the archive.
- **OCL:** `specification/UC06_OCL_v2.ocl` was manually reviewed against OMG OCL 2.4 (not executed by an OCL parser).
- **TDD & metrics:** Test planning preceded implementation, though strict red-green-refactor TDD is not claimed. Code coverage and SCI/sustainability metrics are unmeasured.
- **Scope:** Synthetic in-memory data only. Billing, persistence, live authentication, clinical record management, agreement recording, and external insurer APIs are excluded (consistent with A1 `UC-AS1` and `UC-AS3`).
- **Archive notes:** See `RECOVERY_PROVENANCE.txt` (aligned with report pp. 4 and 14) and `RECOVERED_FILE_HASHES.txt` (SHA-256 baseline from commit `bf22921`, before documentation updates).
