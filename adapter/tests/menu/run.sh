#!/bin/bash
# Plain-JVM checks of the track menu: the artists in a track's artist line (HuArtists), which likes and
# artist lookups still count (HuMenuRules, HuLatest) and when the narrow page's bar shows.
set -euo pipefail
cd "$(dirname "$0")/../.."
OUT=tests/menu/out SRC=src/local/spotify/unified
rm -rf "$OUT" && mkdir -p "$OUT"
javac -nowarn -source 8 -target 8 -d "$OUT" $SRC/HuArtists.java $SRC/HuMenuRules.java $SRC/HuLatest.java tests/menu/src/local/spotify/unified/*.java
java -cp "$OUT" local.spotify.unified.HuArtistsTest
java -cp "$OUT" local.spotify.unified.HuMenuRulesTest
