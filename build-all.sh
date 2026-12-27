#!/bin/sh
# Builds every version; jars are collected in dist/.
mkdir -p dist
failed=""
for f in versions/*.properties; do
  v=$(basename "$f" .properties)
  if ./gradlew build -Pmc="$v"; then cp build/"$v"/libs/*.jar dist/; else failed="$failed $v"; fi
done
[ -z "$failed" ] || { echo "Failed:$failed"; exit 1; }
