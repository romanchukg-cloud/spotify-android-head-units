Test.23 is easier to use on narrow and portrait screens, and gives tracks a menu. Most of it was contributed by [DefiniteCoding](https://github.com/DefiniteCoding) (#127, #128, #129, #130). Thank you!

**Narrow and portrait screens**

- **Playlists, albums and artists:** a compact header leaves room for the tracks. Once you scroll past it, a slim bar keeps back, the title and play in reach.
- **Mini-player:** one row with the cover, title, previous, play, next and like.
- **Settings:** each control sits under its title, so the text is no longer squeezed.

**Everywhere**

- **Track menu:** tap ⋮ or hold a track in a list, in search results or in the queue to go to the artist or start a song radio. The playing track's menu also has like, the album and devices. In the queue on narrow screens, hold the track: there is no room for the ⋮.
- **Player:** tap the artist to open the artist's page. A long title or artist scrolls while the music plays. The "Now playing" label is gone.

**Which APK?**

- `Spotify-5.5.0-HeadUnit-test.23.apk` is the regular build. **Updating:** test.9–test.22 offer it in the app (or Head unit settings → Updates → Check). From older builds, install it once by hand as an update without uninstalling. Package and signing certificate match test.22. Android 9+ (API 28).
- `Spotify-5.5.0-HeadUnit-test.23-alongside.apk` is for cars that already have Spotify as a system app, such as European BYDs, where the regular build cannot be installed. It installs next to the built-in app and shows up as "Spotify HU", with its own sign-in. It has no Waze panel and no in-app updates: install this version by hand over the previous "Spotify HU", and your sign-in stays. One owner of a BYD Seal U DM-i runs test.22 of it and reports that it works, except that the car's ambient lighting does not follow the music (#32).

Built with the full reference build (`adapter/build.sh`). See [adapter/README.md](https://github.com/romanchukg-cloud/spotify-android-head-units/blob/main/adapter/README.md) (section "After test.22").

Validation: the release audit passes 58/58 (regular) and 59/59 (alongside); 152 updater, 70 sign-in, 14 panel-access, 13 Connect-message, 66 App Remote, 14 artist-line and 19 playback-start checks pass. On Android 9 and 13 emulators the regular APK installs as an update over the published test.22, starts and runs its update check without a crash; the Accounts flow passes on Android 13. The screens were looked at on an Android 13 emulator at phone-like, full portrait and full landscape sizes. The alongside APK updated over test.22 alongside and kept its sign-in.

**Experimental prerelease.** Not verified: these exact APKs in a car, switching tracks with a swipe on the new mini-player, the ambient lighting on DiLink 5.1 and BYD Android 10 (#32), and other head units.

Українською: test.23 зручніший на вузьких і вертикальних екранах: компактна шапка плейлиста, міні-плеєр в один рядок, налаштування, які вміщаються. У треків є меню (⋮ або довге натискання). З test.9–test.22 оновлення прийде в застосунку. «Spotify HU» для машин із вбудованим Spotify оновіть вручну поверх попередньої версії: вхід збережеться.
