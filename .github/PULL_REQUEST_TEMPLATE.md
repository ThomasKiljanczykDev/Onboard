## Summary

-

## Checklist

- [ ] `./gradlew detekt lint allTests verifyRoborazziAndroidHostTest checkKotlinAbi` passes.
- [ ] `./gradlew updateKotlinAbi` is run and the `api/` dumps committed if the public API changed.
- [ ] The title follows Conventional Commits. It becomes the commit message and the release note.
- [ ] `DESIGN.md` is updated if an API or build decision changed.
