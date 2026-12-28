#!/usr/bin/env bash
# No credentials, network publication, or writes to ~/.m2. Requires macOS/Xcode,
# an Android SDK, Python 3 and a JDK supported by the pinned Gradle wrapper.
set -euo pipefail
cd "$(dirname "$0")/.."
unset ORG_GRADLE_PROJECT_mavenCentralUsername ORG_GRADLE_PROJECT_mavenCentralPassword
unset ORG_GRADLE_PROJECT_signingInMemoryKey ORG_GRADLE_PROJECT_signingInMemoryKeyPassword
version=$(python3 scripts/release_version.py --version "${1:?usage: validate-distribution.sh VERSION}")
modules=(coreBottomBar basicBottomBar tinyGlideBottomBar aztopiaBottomBar)
local_tasks=()
for module in "${modules[@]}"; do
  local_tasks+=(":$module:publishAllPublicationsToReleaseValidationRepository")
done
# Give every run a new repository URL, even for repeated validation of the same version.
mkdir -p build/release-validation-repo
repository=$(mktemp -d "$PWD/build/release-validation-repo/run.XXXXXXXX")
trap 'rm -rf -- "$repository"' EXIT
./gradlew "${local_tasks[@]}" -PVERSION_NAME="$version" -PreleaseValidationRun="${repository##*/}" \
  -PmavenCentralPublishing=false -PRELEASE_SIGNING_ENABLED=false -PsignAllPublications=false --stacktrace
python3 scripts/check_distribution_metadata.py "$repository" "$version"
./gradlew -p smokeTest/distribution --rerun-tasks --no-build-cache \
  -PreleaseRepository="$repository" -PreleaseVersion="$version" \
  compileCommonMainKotlinMetadata compileKotlinDesktop compileReleaseKotlinAndroid \
  compileKotlinWasmJs compileKotlinIosArm64 compileKotlinIosSimulatorArm64 --stacktrace
# Task graph only: this must never upload or require real keys/tokens.
./gradlew --dry-run --no-configuration-cache :stageCentralRelease -PVERSION_NAME="$version" \
  -PRELEASE_SIGNING_ENABLED=true -PsignAllPublications=true --stacktrace
