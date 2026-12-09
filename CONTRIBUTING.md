# Contributing to Onboard

## Report a bug or request a feature

Open an issue with the bug report or feature request form.
For a bug, include the Onboard, Compose, and Material 3 versions and the smallest code that shows the problem.

## Change the code

1. Open an issue first for a change to the public API, so the design can be agreed before you write it.
2. Make the change on a branch.
3. Run the checks:

   ```shell
   ./gradlew detekt lint allTests verifyRoborazziAndroidHostTest checkKotlinAbi
   ```

   `allTests` runs the iOS simulator tests on macOS only.
4. If the public API changed, run `./gradlew updateKotlinAbi` and commit the `api/` dumps.
5. If a screenshot changed on purpose, record the references again with `./gradlew recordRoborazziAndroidHostTest`
   and commit them.
6. Open a pull request with a [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/) title.

## Pull request titles

A pull request merges as one commit, and its title becomes the commit message.
The release computes the next version from these titles and writes them into the release notes.
A check fails the pull request when the title does not follow Conventional Commits.

| Title type | Release |
| --- | --- |
| `feat` | Minor version. Listed under Added. |
| `fix` | Patch version. Listed under Fixed. |
| `perf`, `revert` | Patch version. Listed under Changed. |
| `build(deps)` | Patch version. Listed under Dependencies. Use it when you raise a dependency of the artifacts. |
| `docs`, `ci`, `test`, `refactor`, `chore`, other `build` | No release. |

- Mark a breaking change with `!`, for example `feat!: remove TourState.reset`.
  Before `1.0.0`, a breaking change releases a minor version. From `1.0.0`, it releases a major version.
- Write the title as the release note a user reads: what changed, in the imperative.
- A comment on the pull request shows the version that the next release gets after the merge.

## Rules

- [DESIGN.md](DESIGN.md) records the API and build decisions. Change it in the same pull request as the code.
- Every public declaration has KDoc.
- Use no experimental API of another library in `commonMain`.
- Every string resource exists in all 14 languages. Name it with the `onboard_tour_` or `onboard_intro_` prefix.
- A user-visible change gets a test.
  Behavior tests run under Robolectric. Accessibility checks run in the sample's device tests:

  ```shell
  ./gradlew :sample:pixel6Api34DebugAndroidTest
  ```

## Preview the documentation site

```shell
pip install -r docs/requirements.txt
.github/scripts/build-docs.sh
zensical serve
```
