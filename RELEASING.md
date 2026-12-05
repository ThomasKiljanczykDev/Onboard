# Releasing Onboard

A maintainer releases a version:

1. Set `VERSION_NAME` in `gradle.properties` to the new version.
2. In `CHANGELOG.md`, rename `## [Unreleased]` to `## [X.Y.Z] - YYYY-MM-DD` and add a new empty `## [Unreleased]`.
3. For a minor version, test the sample with TalkBack and with a keyboard.
4. Merge the change, then push the tag `vX.Y.Z`.
   The `Release` workflow checks the tag against `VERSION_NAME`, runs the checks, uploads to Maven Central,
   and creates the GitHub release from the changelog entry.
   The `Docs` workflow publishes the documentation site.
5. When the `Release` workflow finishes, publish the deployment in the
   [Maven Central Portal](https://central.sonatype.com/publishing/deployments).
6. Set `VERSION_NAME` to the next `-SNAPSHOT` version.

The release needs four repository secrets:
`MAVEN_CENTRAL_USERNAME`, `MAVEN_CENTRAL_PASSWORD`, `SIGNING_KEY`, and `SIGNING_KEY_PASSWORD`.
