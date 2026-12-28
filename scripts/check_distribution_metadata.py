#!/usr/bin/env python3
"""Check all six publications for each of the four distributed libraries."""
import json
from pathlib import Path
import sys
import xml.etree.ElementTree as ET

from release_version import release_version

GROUP = "io.github.mejdi14"
ARTIFACTS = ("core", "basic", "tinyGlide", "aztopia")
TARGETS = ("", "-desktop", "-android", "-wasm-js", "-iosarm64", "-iossimulatorarm64")
NS = {"m": "http://maven.apache.org/POM/4.0.0"}


def check(repository: Path, version: str) -> None:
    group_dir = repository / "io/github/mejdi14"
    roots = {f"cmp-bottombar-{style}{target}": f"cmp-bottombar-{style}" for style in ARTIFACTS for target in TARGETS}
    expected = set(roots)
    found = {p.name for p in group_dir.iterdir() if (p / version).is_dir()}
    assert found == expected, f"Unexpected/missing publications: {found ^ expected}"
    for artifact in sorted(expected):
        directory = group_dir / artifact / version
        stem = f"{artifact}-{version}"
        pom = ET.parse(directory / f"{stem}.pom").getroot()
        assert [pom.findtext(f"m:{field}", namespaces=NS) for field in ("groupId", "artifactId", "version")] == [GROUP, artifact, version]
        for field in ("name", "description", "url", "licenses", "scm", "developers"):
            assert pom.find(f"m:{field}", NS) is not None, (artifact, field)
        for classifier in ("sources", "javadoc"):
            assert (directory / f"{stem}-{classifier}.jar").is_file(), (artifact, classifier)
        metadata = json.loads((directory / f"{stem}.module").read_text())
        assert metadata["component"]["group"] == GROUP
        assert metadata["component"]["version"] == version
        # Platform modules can identify the root module via component.url.
        assert metadata["component"]["module"] in (artifact, roots[artifact])
        extension = "aar" if artifact.endswith("-android") else "klib" if artifact.endswith(("-wasm-js", "-iosarm64", "-iossimulatorarm64")) else "jar"
        assert (directory / f"{stem}.{extension}").is_file(), (artifact, extension)
        for variant in metadata["variants"]:
            if "available-at" in variant:
                target = variant["available-at"]
                assert target["group"] == GROUP and target["version"] == version
                assert target["module"] in expected
                assert (directory / target["url"]).is_file(), (artifact, target)
            for file in variant.get("files", []):
                assert (directory / file["url"]).is_file(), (artifact, file)
            for dependency in variant.get("dependencies", []):
                if dependency["group"] == GROUP:
                    assert dependency["module"] in expected, (artifact, dependency)
                    assert dependency["version"]["requires"] == version, (artifact, dependency)
        # API dependencies must be visible in Gradle compile metadata AND Maven compile scope.
        if artifact.endswith("-desktop"):
            api = next(v for v in metadata["variants"] if v["attributes"].get("org.gradle.usage") == "java-api")
            api_coordinates = {(d["group"], d["module"]) for d in api.get("dependencies", [])}
            required = ("org.jetbrains.compose.animation", "animation") if artifact == "cmp-bottombar-core-desktop" else (GROUP, "cmp-bottombar-core")
            assert required in api_coordinates, (artifact, required, api_coordinates)
            if artifact == "cmp-bottombar-tinyGlide-desktop":
                assert ("org.jetbrains.compose.animation", "animation") in api_coordinates
            pom_deps = {(d.findtext("m:groupId", namespaces=NS), d.findtext("m:artifactId", namespaces=NS)): d for d in pom.findall("m:dependencies/m:dependency", NS)}
            # Maven POMs use target-specific dependency artifact IDs.
            pom_required = ("org.jetbrains.compose.animation", "animation-desktop") if artifact == "cmp-bottombar-core-desktop" else (GROUP, "cmp-bottombar-core-desktop")
            assert pom_deps[pom_required].findtext("m:scope", namespaces=NS) == "compile", (artifact, pom_required)
            if pom_required[0] == GROUP:
                assert pom_deps[pom_required].findtext("m:version", namespaces=NS) == version
    print(f"Validated {len(expected)} POM/Gradle publications, artifacts, sources/javadoc and API dependency scopes ({version}).")


if __name__ == "__main__":
    check(Path(sys.argv[1]), release_version(sys.argv[2]))
