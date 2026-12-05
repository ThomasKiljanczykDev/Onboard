#!/usr/bin/env bash
# Builds the documentation site into site/: the Markdown files as pages, and the Dokka reference under api/.
# Needs the packages in docs/requirements.txt.
set -euo pipefail
cd "$(dirname "$0")/../.."

blob="https://github.com/ThomasKiljanczykDev/Onboard/blob/main"
tree="https://github.com/ThomasKiljanczykDev/Onboard/tree/main"

# Links between the root Markdown files point at the generated pages; links to other files point at GitHub.
rewrite_links() {
  sed -e 's#(docs/images/#(images/#g' \
      -e 's#(CHANGELOG\.md)#(changelog.md)#g' \
      -e 's#(CONTRIBUTING\.md)#(contributing.md)#g' \
      -e 's#(DESIGN\.md)#(design.md)#g' \
      -e "s#(RELEASING\\.md)#(${blob}/RELEASING.md)#g" \
      -e "s#(LICENSE)#(${blob}/LICENSE)#g" \
      -e "s#(sample)#(${tree}/sample)#g" \
      "$1"
}

rewrite_links README.md > docs/index.md
rewrite_links CHANGELOG.md > docs/changelog.md
rewrite_links DESIGN.md > docs/design.md
rewrite_links CONTRIBUTING.md > docs/contributing.md

./gradlew dokkaGenerate
rm -rf docs/api
cp -R build/dokka/html docs/api

zensical build --strict
