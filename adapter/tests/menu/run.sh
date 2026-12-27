#!/bin/bash
# Plain-JVM checks of the track menu: the artists in a track's artist line (HuArtists)
# and its rules (HuMenuRules).
set -euo pipefail
cd "$(dirname "$0")/../.."
OUT=tests/menu/out SRC=src/local/spotify/unified
rm -rf "$OUT" && mkdir -p "$OUT"
javac -nowarn -source 8 -target 8 -d "$OUT" $SRC/HuArtists.java $SRC/HuMenuRules.java tests/menu/src/local/spotify/unified/*.java
java -cp "$OUT" local.spotify.unified.HuArtistsTest
java -cp "$OUT" local.spotify.unified.HuMenuRulesTest
