#!/bin/sh
# Makes Dager-Lively.zip for Lively Wallpaper. Usage: lively/pack.sh <output folder>
set -e
root=$(cd "$(dirname "$0")/.." && pwd); mkdir -p "$1"; out=$(cd "$1" && pwd); tmp=$(mktemp -d)
sed 's/<html lang="en">/<html lang="en" data-wallpaper>/' "$root/index.html" > "$tmp/index.html"
grep -q data-wallpaper\> "$tmp/index.html"
cp "$root"/lively/*.json "$root/lively/thumbnail.jpg" "$root/LICENSE" "$tmp/"
rm -f "$out/Dager-Lively.zip"; (cd "$tmp" && zip -q -X "$out/Dager-Lively.zip" ./*); rm -r "$tmp"
