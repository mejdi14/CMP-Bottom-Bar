# Staging a Maven Central release

The owner stages one deployment for `io.github.mejdi14`. The four root artifacts are
`cmp-bottombar-core`, `cmp-bottombar-basic`, `cmp-bottombar-tinyGlide` and
`cmp-bottombar-aztopia`. Each includes Android release, desktop, Wasm JS,
iOS arm64 and iOS simulator arm64 publications, for 24 coordinates in total.
The default build stays at `0.5.0-SNAPSHOT`. CI and tag builds only validate.

1. Use a clean checkout of the reviewed commit on macOS with Xcode, JDK 21,
   Android SDK 36, Python 3 and GnuPG. Choose an unused release version.
   Use SemVer without a leading `v`, snapshot suffix or build metadata.
   For a tag, verify the commit and use its version without the `v`.
2. Run [local distribution validation](smokeTest/distribution/README.md)
   for that exact version and review the build and ABI checks before staging.
   For example, run `scripts/validate-distribution.sh 0.5.0`.
3. Ensure the signing key is available to `gpg` via the local agent, its
   public key is published and the Central Portal account controls the namespace.
   Supply the Portal **user token** through a secret manager as
   `ORG_GRADLE_PROJECT_mavenCentralUsername` and
   `ORG_GRADLE_PROJECT_mavenCentralPassword`. Keep credentials and key material
   out of the checkout, command line and logs. Leave global Central publishing
   and automatic release properties unset.
4. Only when ready to upload, run this single task from the repository root,
   replacing the example version with the validated version.

   ```sh
   ./gradlew --no-configuration-cache :stageCentralRelease \
     -PVERSION_NAME=0.5.0 -PRELEASE_SIGNING_ENABLED=true -PsignAllPublications=true
   ```

   This invokes the four scoped Vanniktech 0.35.0 staging tasks. It requires
   successful signing before deployment preparation. Direct Central tasks,
   extra tasks, exclusions and automatic release are blocked.
5. In [Central Portal](https://central.sonatype.com/publishing/deployments),
   inspect the deployment, version, all 24 coordinates, signatures, sources and
   javadoc jars. Wait for successful validation. **Release manually** only
   after review. Drop an incorrect deployment there. If upload status is
   uncertain, check the Portal before retrying. Clear the token environment
   variables when finished.
