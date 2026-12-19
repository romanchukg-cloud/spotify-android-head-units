#!/bin/bash
# Plain-JVM checks of how the track menu tells the artists in a track's artist line (HuArtists).
set -euo pipefail
cd "$(dirname "$0")/../.."
OUT=tests/menu/out
rm -rf "$OUT" && mkdir -p "$OUT"
javac -nowarn -source 8 -target 8 -d "$OUT" src/local/spotify/unified/HuArtists.java tests/menu/src/local/spotify/unified/HuArtistsTest.java
java -cp "$OUT" local.spotify.unified.HuArtistsTest
