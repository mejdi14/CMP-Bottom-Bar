# Published artifact validation

From the repository root on macOS with Xcode, Android SDK and JDK 17 or 21:

```sh
python3 -m unittest discover -s scripts -p 'test_release_version.py'
scripts/validate-distribution.sh 0.5.0-rc.1
```

The script publishes **only core, basic, tinyGlide and aztopia** into a fresh
temporary repository under `build/release-validation-repo`. It removes that
directory on exit. Each run checks all 24 root/desktop/Android/Wasm/iOS POMs,
Gradle variants and target links, binaries, sources and javadoc jars.
Dependency checks cover public API and implementation scopes, including
TinyGlide animation and the matching core version for each style. The three
styles use Compose Material internally. Direct Material 3 dependencies fail
validation in both POMs and Gradle metadata for all four libraries.

Common POMs use runtime scope. Android and desktop POMs use compile scope for
API dependencies and runtime scope for implementation dependencies. Wasm and
iOS POMs combine both in compile scope. Gradle metadata still separates API
and runtime variants for Wasm, Android and desktop.
Validation stays active even under Python optimization.

The script recompiles four isolated consumers for each target without
reusing build cache results. Each consumer depends on exactly one published Maven
coordinate. Exclusive repository content prevents fallback to Central for this
library group; there are no project or explicit Compose/core dependencies.
The root visibility lambda and TinyGlide transition functions exercise animation
public types. Style entries use real typed models/listeners and configurations.

No GPG key or Central token is needed. `~/.m2` is never used. The last Gradle
invocation checks the Central **task graph only** with signing enabled; do not
remove `--dry-run` for local validation. Java/Gradle caches and official upstream
repositories are needed for third-party dependencies.

## Validation workflows and optional owner publishing

`.github/workflows/publish.yml` validates a `vMAJOR.MINOR.PATCH` tag (optionally a
SemVer prerelease such as `-rc.1`, without snapshots or build metadata). It runs
all desktop tests, all four Kotlin ABI checks, demo Android/Wasm/both iOS
compilations and debug frameworks, local distribution sanity and isolated
consumer compilations. It uses no secrets and publishes only into the build
directory. The web tag workflow only builds the Wasm distribution.
**No workflow publishes a library or deploys a website.**

Android analysis uses the independent `android.experimental.lint.version=9.1.1`
pin in `gradle.properties`: AGP 8.13.2's bundled Kotlin 2.2 reader emits metadata
errors for the pinned Kotlin 2.4 compiler even when lint exits successfully.
The lint-only override is supported by the
[Android Compose lint documentation](https://developer.android.com/develop/ui/compose/tooling/lint).
It keeps AGP, Kotlin, Compose and application dependencies unchanged. CI selects
`lintDebug` across the demo and libraries. Lint 9.5.1 was
also evaluated but skipped two upstream Lifecycle checks; 9.1.1 reports neither
metadata errors nor skipped checks on this source tree.

See the [maintainer release guide](../../RELEASING.md) for the single owner
staging command, credentials and manual Portal review. Local validation uses
`--dry-run` for that task. It does not exercise signing or authenticate to Central.

The DSL and task behavior are verified against the **pinned 0.35.0 source**:

- [MavenPublishBaseExtension.kt](https://github.com/vanniktech/gradle-maven-publish-plugin/blob/0.35.0/plugin/src/main/kotlin/com/vanniktech/maven/publish/MavenPublishBaseExtension.kt):
  `publishToMavenCentral(automaticRelease = false)` configures Portal staging,
  `publishToMavenCentral` stages, and `publishAndReleaseToMavenCentral` opts into
  automatic release. The current 0.37 guide has a different API; do not copy its DSL.
- [MavenPublishPlugin.kt](https://github.com/vanniktech/gradle-maven-publish-plugin/blob/0.35.0/plugin/src/main/kotlin/com/vanniktech/maven/publish/MavenPublishPlugin.kt):
  `RELEASE_SIGNING_ENABLED=true` invokes `signAllPublications()`. Each release
  module selects `useGpgCmd()` without registering duplicate signing operations.
- [PrepareMavenCentralPublishingTask.kt](https://github.com/vanniktech/gradle-maven-publish-plugin/blob/0.35.0/plugin/src/main/kotlin/com/vanniktech/maven/publish/central/PrepareMavenCentralPublishingTask.kt):
  preparation registers the upload service, so the direct Gradle credential gate
  protects preparation as well as every Central publication task.

The plugin supplies sources and empty javadoc jars for Kotlin Multiplatform by
default. The metadata checker verifies these classifiers exist for every target;
the empty javadoc jars satisfy packaging requirements and contain no generated API
documentation.
