#!/usr/bin/env python3
"""Check all six publications for each of the four distributed libraries."""
import json
from pathlib import Path
import sys
import xml.etree.ElementTree as ET

from release_version import release_version

GROUP = "io.github.mejdi14"
ARTIFACTS = ("core", "basic", "tinyGlide", "aztopia")
# Publication suffix -> binary, Kotlin platform (or native target), API usage, runtime usage.
TARGETS = {
    "": ("jar", "common", "kotlin-metadata", None),
    "-desktop": ("jar", "jvm", "java-api", "java-runtime"),
    "-android": ("aar", "androidJvm", "java-api", "java-runtime"),
    "-wasm-js": ("klib", "wasm", "kotlin-api", "kotlin-runtime"),
    "-iosarm64": ("klib", "ios_arm64", "kotlin-api", None),
    "-iossimulatorarm64": ("klib", "ios_simulator_arm64", "kotlin-api", None),
}
NS = {"m": "http://maven.apache.org/POM/4.0.0"}
CORE = (GROUP, "cmp-bottombar-core")
ANIMATION = ("org.jetbrains.compose.animation", "animation")
RESOURCES = ("org.jetbrains.compose.components", "components-resources")
COMPOSE = {RESOURCES} | {("org.jetbrains.compose." + name, name) for name in ("runtime", "foundation", "ui")}
MATERIAL = ("org.jetbrains.compose.material", "material")
MATERIAL3_GROUPS = {"org.jetbrains.compose.material3", "androidx.compose.material3"}


def require(condition, message):
    if not condition:
        raise ValueError(message)


def pom_coordinate(dependency, target):
    # Android resolves most Compose modules directly. Resources use Kotlin target casing.
    group, module = dependency
    if dependency == RESOURCES:
        target = {"-iosarm64": "-iosArm64", "-iossimulatorarm64": "-iosSimulatorArm64",
                  "-wasm-js": "-wasmJs"}.get(target, target)
    elif group != GROUP and target == "-android":
        target = ""
    return group, module + target


def check_pom(path, artifact, version, target, api, implementation):
    pom = ET.parse(path).getroot()
    fields = ("groupId", "artifactId", "version")
    coordinates = tuple(pom.findtext(f"m:{field}", namespaces=NS) for field in fields)
    require(coordinates == (GROUP, artifact, version), f"{artifact}: incorrect POM {coordinates}")
    for field in ("name", "description", "url", "licenses/m:license/m:name", "licenses/m:license/m:url",
                  "scm/m:url", "scm/m:connection", "developers/m:developer/m:name"):
        require(pom.findtext(f"m:{field}", "", NS).strip(), f"{artifact}: missing POM {field}")

    scopes = {}
    for dep in pom.findall("m:dependencies/m:dependency", NS):
        group, module, required = (dep.findtext(f"m:{field}", namespaces=NS) for field in fields)
        require(group not in MATERIAL3_GROUPS, f"{artifact}: unexpected Material 3 POM dependency {module}")
        if group == GROUP:
            require(CORE in api and module == CORE[1] + target and required == version,
                    f"{artifact}: unexpected POM dependency {module}:{required}")
        require((group, module) not in scopes, f"{artifact}: duplicate dependency {module}")
        scopes[group, module] = dep.findtext("m:scope", namespaces=NS)

    for dependency in api | implementation:
        coordinate = pom_coordinate(dependency, target)
        # Only the JVM and Android POMs split API from implementation.
        compile_scope = target and (dependency in api or target not in ("-desktop", "-android"))
        expected = "compile" if compile_scope else "runtime"
        require(scopes.get(coordinate) == expected, f"{artifact}: expected {coordinate} in {expected} scope")


def check_module(directory, root, target, version, api, implementation):
    artifact = root + target
    stem = f"{artifact}-{version}"
    extension, platform, api_usage, runtime_usage = TARGETS[target]
    binary = f"{stem}.{extension}"
    metadata = json.loads((directory / f"{stem}.module").read_text())
    component = metadata["component"]
    require((component["group"], component["module"], component["version"]) == (GROUP, root, version),
            f"{artifact}: incorrect Gradle component {component}")
    if target:
        require(component["url"] == f"../../{root}/{version}/{root}-{version}.module",
                f"{artifact}: incorrect Gradle root URL")

    redirects = set()
    usages = set()
    for variant in metadata["variants"]:
        label = f"{artifact} {variant['name']}"
        attributes = variant["attributes"]
        usage = attributes["org.gradle.usage"]
        variant_platform = attributes["org.jetbrains.kotlin.platform.type"]
        if variant_platform == "native":
            variant_platform = attributes["org.jetbrains.kotlin.native.target"]
        if variant_platform == "wasm":
            require(attributes.get("org.jetbrains.kotlin.wasm.target") == "js", f"{label}: expected Wasm JS")
        if "available-at" in variant:
            link = variant["available-at"]
            module = link["module"]
            suffix = module[len(root):]
            require(not target and module.startswith(root) and suffix and suffix in TARGETS and
                    variant_platform == TARGETS[suffix][1] and link["group"] == GROUP and
                    link["version"] == version and link["url"] == f"../../{module}/{version}/{module}-{version}.module",
                    f"{label}: incorrect target {link}")
            if attributes.get("org.gradle.category") == "library":
                redirects.add((suffix, usage))
            continue

        files = set()
        for file in variant.get("files", []):
            path = directory / file["url"]
            require(path.parent == directory and path.is_file() and path.stat().st_size == file["size"] > 0,
                    f"{label}: missing or incorrect file {path}")
            files.add(file["url"])
        dependencies = set()
        for dep in variant.get("dependencies", []):
            coordinate = (dep["group"], dep["module"])
            require(dep["group"] not in MATERIAL3_GROUPS, f"{label}: unexpected Material 3 dependency {coordinate}")
            if dep["group"] == GROUP:
                require(CORE in api and coordinate == CORE and dep["version"]["requires"] == version,
                        f"{label}: unexpected Gradle dependency {dep}")
            dependencies.add(coordinate)

        if attributes.get("org.gradle.category") != "library" or usage not in (api_usage, runtime_usage):
            continue
        require(variant_platform == platform and binary in files, f"{label}: expected {platform} {binary}")
        usages.add(usage)
        # Common and native metadata combine API and implementation dependencies.
        if runtime_usage and usage == api_usage:
            require(not dependencies & implementation, f"{label}: implementation leaked into API")
            required = api
        else:
            required = api | implementation
        require(required <= dependencies, f"{label}: missing dependencies {required - dependencies}")

    require(api_usage in usages and (not runtime_usage or runtime_usage in usages),
            f"{artifact}: missing API or runtime variant")
    if not target:
        expected = {(suffix, usage) for suffix, spec in TARGETS.items() if suffix
                    for usage in spec[2:] if usage}
        require(expected <= redirects, f"{artifact}: missing target links {expected - redirects}")


def check(repository: Path, version: str) -> None:
    group_dir = repository / "io/github/mejdi14"
    expected = {f"cmp-bottombar-{style}{target}" for style in ARTIFACTS for target in TARGETS}
    found = {p.name for p in group_dir.iterdir() if p.is_dir()}
    require(found == expected, f"Unexpected/missing publications: {found ^ expected}")
    for style in ARTIFACTS:
        root = f"cmp-bottombar-{style}"
        api = COMPOSE | {ANIMATION} if style == "core" else {CORE}
        if style == "tinyGlide":
            api.add(ANIMATION)
        implementation = set() if style == "core" else COMPOSE | {MATERIAL}
        for target in TARGETS:
            artifact = root + target
            directory = group_dir / artifact / version
            stem = f"{artifact}-{version}"
            for classifier in ("sources", "javadoc"):
                path = directory / f"{stem}-{classifier}.jar"
                require(path.is_file() and path.stat().st_size > 0, f"{artifact}: missing or empty {classifier}")
            check_pom(directory / f"{stem}.pom", artifact, version, target, api, implementation)
            check_module(directory, root, target, version, api, implementation)
    print(f"Validated {len(expected)} POM/Gradle publications, files and dependency scopes ({version}).")


if __name__ == "__main__":
    check(Path(sys.argv[1]), release_version(sys.argv[2]))
