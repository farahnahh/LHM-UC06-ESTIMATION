#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
if command -v javac >/dev/null 2>&1; then
    compiler=(javac)
else
    compiler=(java -m jdk.compiler/com.sun.tools.javac.Main)
fi
mkdir -p target/classes target/test-classes
find src/main/java -name '*.java' | sort > target/main-sources.txt
"${compiler[@]}" -source 21 -target 21 -Xlint:all -Werror -d target/classes @target/main-sources.txt
echo 'Production compilation: PASS (warnings treated as errors)'
"${compiler[@]}" -source 21 -target 21 -Xlint:all -Werror -cp target/classes -d target/test-classes \
    src/test/java/lhm/uc06/estimation/VerificationCases.java \
    src/test/java/lhm/uc06/estimation/VerificationMain.java
echo 'Dependency-free verification source compilation: PASS'
java -cp target/classes:target/test-classes lhm.uc06.estimation.VerificationMain
