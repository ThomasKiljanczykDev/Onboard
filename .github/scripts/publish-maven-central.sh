#!/usr/bin/env bash
# Publishes VERSION to Maven Central. Run from the repository root.
# Skips a version that Maven Central already serves, so a re-run after a partial failure continues.
set -euo pipefail

group_path="$(sed -n 's/^GROUP=//p' gradle.properties | tr . /)"
if curl -sfI "https://repo1.maven.org/maven2/$group_path/onboard-tour/$VERSION/onboard-tour-$VERSION.pom" > /dev/null; then
  echo "Maven Central already serves $VERSION."
else
  ./gradlew publishAndReleaseToMavenCentral --no-configuration-cache --stacktrace
fi
