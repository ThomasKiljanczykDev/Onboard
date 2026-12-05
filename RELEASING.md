# Releasing Onboard

## Release a version

1. Open **Actions** → **Release** → **Run workflow** on `main`.
   Tick **dry-run** to see the version and the release notes without publishing.
   A dry run also runs on other branches.
2. The workflow does the rest:
   1. It computes the version from the [pull request titles](CONTRIBUTING.md#pull-request-titles)
      merged since the last `v*` tag.
      It fails with "Nothing to release" when no merged title releases.
   2. It runs the checks.
   3. It publishes both artifacts to Maven Central.
   4. It creates the tag `vX.Y.Z` and the GitHub release with the release notes.
   5. It deploys the documentation site.

Maven Central never deletes a version.
To correct a release, release a new patch version.

If the workflow fails after the upload, run it again.
It skips a version that Maven Central already serves and a release that already exists.

## Control the version or the notes

- To set the version, merge a pull request whose description ends with the footer `Release-As: X.Y.Z`.
- To write the release notes by hand, add `.github/release-notes/X.Y.Z.md` before you run the release.
- To fix the notes of a published release, edit the GitHub release.
  The documentation site shows the edit after the next documentation deploy.

## Secrets and variables

The `release` environment holds four secrets:
`MAVEN_CENTRAL_USERNAME`, `MAVEN_CENTRAL_PASSWORD`, `SIGNING_KEY`, and `SIGNING_KEY_PASSWORD`.
Only workflows that run on `main` can read them.

The `Credential expiry` workflow reads two repository variables and opens an issue 60 days before an expiry:

- `SIGNING_KEY_FINGERPRINT`: the signing key on keyserver.ubuntu.com.
- `MAVEN_CENTRAL_TOKEN_EXPIRES`: the expiry date of the Central Portal user token, as `YYYY-MM-DD`.

## Renew the credentials

1. Signing key: extend the expiry with `gpg --quick-set-expire <fingerprint> 3y`,
   then send the key to keyserver.ubuntu.com again.
2. Token: generate a new user token in the [Central Portal](https://central.sonatype.com/usertoken).
3. Set the changed secrets in the `release` environment, and update `MAVEN_CENTRAL_TOKEN_EXPIRES`.
