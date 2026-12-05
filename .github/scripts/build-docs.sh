#!/usr/bin/env bash
# Builds the documentation site into site/: the Markdown files as pages, the GitHub releases as the changelog,
# and the Dokka reference under api/. Needs the packages in docs/requirements.txt and an authenticated gh.
set -euo pipefail
cd "$(dirname "$0")/../.."

blob="https://github.com/ThomasKiljanczykDev/Onboard/blob/main"
tree="https://github.com/ThomasKiljanczykDev/Onboard/tree/main"

# Links between the root Markdown files point at the generated pages; links to other files point at GitHub.
rewrite_links() {
  sed -e 's#(docs/images/#(images/#g' \
      -e 's#(CONTRIBUTING\.md)#(contributing.md)#g' \
      -e 's#(DESIGN\.md)#(design.md)#g' \
      -e "s#(RELEASING\\.md)#(${blob}/RELEASING.md)#g" \
      -e "s#(LICENSE)#(${blob}/LICENSE)#g" \
      -e "s#(sample)#(${tree}/sample)#g" \
      "$1"
}

rewrite_links README.md > docs/index.md
{
  echo "# Changelog"
  echo
  echo "Onboard uses [Semantic Versioning](https://semver.org/spec/v2.0.0.html)."
  echo "Until \`1.0.0\`, a minor version can change the public API."
  echo
  gh api "repos/ThomasKiljanczykDev/Onboard/releases" --paginate --jq '.[] | select(.draft | not) |
    "## [\(.tag_name | ltrimstr("v"))](\(.html_url)) - \(.published_at[:10])\n\n\(.body)\n"'
} > docs/changelog.md
rewrite_links DESIGN.md > docs/design.md
rewrite_links CONTRIBUTING.md > docs/contributing.md

./gradlew dokkaGenerate
rm -rf docs/api
cp -R build/dokka/html docs/api

zensical build --strict
