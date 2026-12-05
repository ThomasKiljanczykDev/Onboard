# Contributing to Onboard

## Report a bug or request a feature

Open an issue with the bug report or feature request form.
For a bug, include the Onboard, Compose, and Material 3 versions and the smallest code that shows the problem.

## Change the code

1. Open an issue first for a change to the public API, so the design can be agreed before you write it.
2. Make the change on a branch.
3. Run the checks:

   ```shell
   ./gradlew detekt lint testDebugUnitTest verifyRoborazziDebug metalavaGenerateSignatureRelease
   ```

4. If the public API changed, commit the regenerated `api.txt` files.
5. If a screenshot changed on purpose, record the references again with `./gradlew recordRoborazziDebug`
   and commit them.
6. Add a line under `## [Unreleased]` in [CHANGELOG.md](CHANGELOG.md).
7. Open a pull request.

Commit messages follow [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/).

## Rules

- [DESIGN.md](DESIGN.md) records the API and build decisions. Change it in the same pull request as the code.
- Every public declaration has KDoc.
- Use no experimental API of another library in `src/main`.
- Every string resource exists in all 14 languages. Name it with the `onboard_tour_` or `onboard_intro_` prefix.
- A user-visible change gets a test.
  Behavior tests run under Robolectric. Accessibility checks run in the sample's device tests:

  ```shell
  ./gradlew :sample:pixel6Api34DebugAndroidTest
  ```

## Release

A maintainer releases a version:

1. Set `VERSION_NAME` in `gradle.properties` to the new version.
2. In `CHANGELOG.md`, rename `## [Unreleased]` to `## [X.Y.Z] - YYYY-MM-DD` and add a new empty `## [Unreleased]`.
3. For a minor version, test the sample with TalkBack and with a keyboard.
4. Merge the change, then push the tag `onboard-vX.Y.Z`.
5. When the workflow finishes, release the deployment in the Maven Central Portal.
6. Set `VERSION_NAME` to the next `-SNAPSHOT` version.
