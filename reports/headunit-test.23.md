# HeadUnit test.23 — Narrow and portrait screens, and a track menu

Signed test.23 prerelease with two APKs from one source commit. [Release](https://github.com/romanchukg-cloud/spotify-android-head-units/releases/tag/v5.5.0-headunit-test.23).

## Build identity and update compatibility

Source: commit [`0a0fb10`](https://github.com/romanchukg-cloud/spotify-android-head-units/tree/0a0fb10/adapter). Upstream version `5.5.0.16251`, versionCode **95500** (published test.22: 95499). Signing certificate SHA-256 `a29d95f7a8eda7508dd97fa0c7c6889a65677050e69e4c0f14123d42d33dc2b1`, matching test.22 (apksigner; `zipalign -c -P 16 4`).

| | Regular | Alongside |
|---|---|---|
| File | `Spotify-5.5.0-HeadUnit-test.23.apk` | `Spotify-5.5.0-HeadUnit-test.23-alongside.apk` |
| Package | `com.spotify.music` | `io.github.romanchukgcloud.spotifyhu` |
| SHA-256 | `90d678fe4b60c72a551cd15b0362fdbd927f668ee80927cac952da19fcf857d7` | `dd38525ecf6b4f00eae1004c7ebd682d45f678b4874357993f9375defad9c7c1` |
| Size | 48,452,722 bytes | 48,452,722 bytes |
| Records | [release.json](headunit-test.23/release.json) | [release-alongside.json](headunit-test.23/release-alongside.json) |

The regular APK installs as an update over test.22; the alongside APK over test.22 alongside.

## How it was built

`adapter/build.sh` and `HU_EDITION=alongside adapter/build.sh`, with the prepared Spotify input only, signed with the release key.

## Implemented in these APKs

Pull requests #127, #128, #129 and #130 by [DefiniteCoding](https://github.com/DefiniteCoding), merged unchanged, and the fixes in commit `8dee251`. See [adapter/README.md](../adapter/README.md) (section "After test.22").

The review of the pull requests found, and `8dee251` fixes:

- The pinned bar of narrow pages let touches through: holding its title opened the menu of the track hidden under it.
- An artist with a comma in the name ("Tyler, The Creator") was offered as two artists.
- The queue had no track menu, although the pull request described one.
- A long title kept scrolling while the music was paused.
- The menu's window did not take its intended width.

## Verification

- **152** updater, **70** sign-in, **14** panel-access, **13** Connect-message, **66** App Remote, **14** artist-line plain-JVM checks and **19** playback-start fixture checks pass.
- The release audit passed **58/58** (regular, [apk-audit.txt](headunit-test.23/apk-audit.txt)) and **59/59** (alongside, [apk-audit-alongside.txt](headunit-test.23/apk-audit-alongside.txt)).
- `adapter/tests/updates/emulator.sh` with the regular APK on **Android 9 (API 28)** and **Android 13 (API 33)**: the published test.22 APK installed and started, test.23 installed over it (versionCode 95500), the player started, and the forced update job ran with no crash.
- `adapter/tests/accounts_ui.py` on Android 13 passed, with the first-use choice set beforehand with automatic sending off.
- The alongside APK on an Android 13 emulator, signed in: it updated over test.22 alongside and kept its sign-in. Holding the pinned bar no longer opened a menu; "Tyler, The Creator, Kali Uchis" gave two artists; a title too long for its place stood still while paused; the ⋮ of a queue row opened its menu. No crash was logged.
- The four pull requests before the fixes, on the same emulator: home, playlist, player, search and the artist page at 378 dp wide, 720 × 1280 dp and 1280 × 720 dp; settings at 378 dp in Ukrainian, Russian and Arabic.

## Not yet verified

These exact APKs in a car; playing music and switching tracks with a swipe on the new mini-player; ambient lighting on DiLink 5.1 / Android 13 and BYD Android 10 (#32); right-hand drive; other head units. The pull requests' author reports looking at parts of them on a DiLink 5.0 head unit. One owner of a BYD Seal U DM-i reports that test.22 alongside works in the car, except for the ambient lighting.

## Update feed

After the release, the operator publishes [spotify-update-test.23.json](headunit-test.23/spotify-update-test.23.json) with the commands in [adapter/README.md](../adapter/README.md#test9-app-updates). The alongside APK has no feed.
