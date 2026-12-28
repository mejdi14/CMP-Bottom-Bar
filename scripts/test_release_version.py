import unittest

from release_version import release_version


class ReleaseVersionTest(unittest.TestCase):
    def test_release_tags(self):
        for tag in ("v0.0.0", "v1.2.3", "v1.2.3-rc.1", "v12.23.34-alpha.0", "v1.2.3-beta-1"):
            with self.subTest(tag=tag):
                self.assertEqual(release_version(tag, tag=True), tag[1:])

    def test_rejects_non_release_tags(self):
        for tag in (
            "1.2.3", "v01.2.3", "v1.2", "v1.2.3-SNAPSHOT", "v1.2.3-snapshot.1",
            "v1.2.3-01", "v1.2.3-rc.01", "v1.2.3+build", "v1.2.3-", "v1.2.3\n",
            "v1.2.3;echo bad", "v1.2.3-rc..1", "v1.2.3-rc_1",
        ):
            with self.subTest(tag=tag), self.assertRaises(ValueError):
                release_version(tag, tag=True)

    def test_gradle_version_requires_no_tag_prefix(self):
        self.assertEqual(release_version("1.2.3-rc.1"), "1.2.3-rc.1")
        for version in ("v1.2.3", "0.5.0-SNAPSHOT", "", "1.2.03", "1.2.3 "):
            with self.subTest(version=version), self.assertRaises(ValueError):
                release_version(version)


if __name__ == "__main__":
    unittest.main()
