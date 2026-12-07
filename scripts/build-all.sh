#!/usr/bin/env bash
# Builds every platform and collects the jars into ./dist.
#
# Each platform needs a particular JDK to RUN Gradle. Point these env vars at
# your JDK homes (any that are unset fall back to the current JAVA_HOME):
#   JAVA_HOME_8   forge-1.12.2   (ForgeGradle 2.3 / Gradle 4.9 only run on Java 8)
#   JAVA_HOME_21  forge-1.20.1, neoforge-1.21.1, fabric-1.21.x
#   JAVA_HOME_25  fabric-26.1.2
# Usage: scripts/build-all.sh [platform-dir ...]   (default: all)
set -euo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
declare -A JDK=(
  [forge-1.12.2]="${JAVA_HOME_8:-${JAVA_HOME:-}}"
  [forge-1.20.1]="${JAVA_HOME_21:-${JAVA_HOME:-}}"
  [neoforge-1.21.1]="${JAVA_HOME_21:-${JAVA_HOME:-}}"
  [fabric-1.21.1]="${JAVA_HOME_21:-${JAVA_HOME:-}}"
  [fabric-1.21.8]="${JAVA_HOME_21:-${JAVA_HOME:-}}"
  [fabric-1.21.10]="${JAVA_HOME_21:-${JAVA_HOME:-}}"
  [fabric-1.21.11]="${JAVA_HOME_21:-${JAVA_HOME:-}}"
  [fabric-26.1.2]="${JAVA_HOME_25:-${JAVA_HOME:-}}"
)
targets=("$@"); [ ${#targets[@]} -gt 0 ] || targets=("${!JDK[@]}")
mkdir -p "$root/dist"
(cd "$root/common" && ./gradlew test)
for t in "${targets[@]}"; do
  echo "=== $t"
  (cd "$root/platforms/$t" && JAVA_HOME="${JDK[$t]}" ./gradlew build)
  cp "$root"/platforms/"$t"/build/libs/*[0-9].jar "$root/dist/"
done
echo "Done. Jars in $root/dist"
