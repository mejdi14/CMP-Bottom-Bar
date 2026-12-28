#!/usr/bin/env python3
"""Validate the release version before importing keys or invoking Central tasks.

Accept SemVer without build metadata, prefixed with v for a Git tag. Numeric
prerelease identifiers cannot have leading zeroes. Snapshots are never releases.
"""
import argparse
import re

VERSION = re.compile(r"(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)(?:-([0-9A-Za-z-]+(?:\.[0-9A-Za-z-]+)*))?", re.ASCII)


def release_version(value: str, *, tag: bool = False) -> str:
    if tag:
        if not value.startswith("v"):
            raise ValueError("release tags must start with v")
        value = value[1:]
    match = VERSION.fullmatch(value)
    if not match or "snapshot" in value.lower():
        raise ValueError("expected a release such as v1.2.3 or v1.2.3-rc.1 (no snapshots/build metadata)")
    prerelease = match.group(4)
    if prerelease and any(part.isdigit() and len(part) > 1 and part[0] == "0" for part in prerelease.split(".")):
        raise ValueError("numeric prerelease identifiers cannot have leading zeroes")
    return value


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    source = parser.add_mutually_exclusive_group(required=True)
    source.add_argument("--tag")
    source.add_argument("--version")
    args = parser.parse_args()
    try:
        print(release_version(args.tag if args.tag is not None else args.version, tag=args.tag is not None))
    except ValueError as error:
        parser.error(str(error))


if __name__ == "__main__":
    main()
