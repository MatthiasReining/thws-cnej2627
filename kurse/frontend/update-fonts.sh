#!/bin/sh
# Vendors the two variable fonts of the design system as single woff2 files.
# Like lit-html, the fonts are plain files in app/src — no package manager at runtime.
#   Instrument Sans (UI) and JetBrains Mono (codes, numbers), both SIL Open Font License.
# usage: ./update-fonts.sh [fontsource-version]   e.g. ./update-fonts.sh 5.2.8
set -e
VERSION=${1:-5.2.8}
TARGET=app/src/fonts
mkdir -p "$TARGET"
for font in instrument-sans jetbrains-mono; do
  curl -fsSL "https://cdn.jsdelivr.net/npm/@fontsource-variable/${font}@${VERSION}/files/${font}-latin-wght-normal.woff2" \
    -o "${TARGET}/${font}.woff2"
  echo "${TARGET}/${font}.woff2 (${VERSION})"
done
