#!/usr/bin/env bash
# No credentials, network publication, or writes to ~/.m2. Requires macOS/Xcode,
# an Android SDK, Python 3 and a JDK supported by the pinned Gradle wrapper.
set -euo pipefail
cd "$(dirname "$0")/.."
version=$(python3 scripts/release_version.py --version "${1:?usage: validate-distribution.sh VERSION}")
modules=(coreBottomBar basicBottomBar tinyGlideBottomBar aztopiaBottomBar)
local_tasks=()
for module in "${modules[@]}"; do
  local_tasks+=(":$module:publishAllPublicationsToReleaseValidationRepository")
done
# Prevent credentials inherited from a release shell from enabling local signing.
unset ORG_GRADLE_PROJECT_signAllPublications
./gradlew "${local_tasks[@]}" -PVERSION_NAME="$version" -PRELEASE_SIGNING_ENABLED=false -PsignAllPublications=false --stacktrace
python3 scripts/check_distribution_metadata.py build/release-validation-repo "$version"
./gradlew -p smokeTest/distribution \
  -PreleaseRepository="$PWD/build/release-validation-repo" -PreleaseVersion="$version" \
  compileCommonMainKotlinMetadata compileKotlinDesktop compileReleaseKotlinAndroid \
  compileKotlinWasmJs compileKotlinIosArm64 compileKotlinIosSimulatorArm64 --stacktrace
# Task graph only: this must never upload or require real keys/tokens.
./gradlew --dry-run :stageCentralRelease -PVERSION_NAME="$version" \
  -PRELEASE_SIGNING_ENABLED=true -PsignAllPublications=true --stacktrace
