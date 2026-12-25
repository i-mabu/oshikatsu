# Yoru Oshikatsu

[English](README.md) | [日本語](README.ja.md)

An Android app for following VTubers ("oshikatsu"). Kotlin, standard Views only, minimal dependencies.
Package `jp.yoru.oshikatsu`, minSdk 26 / targetSdk 34. The app UI is in Japanese.

## Features

- **Favorites tab**: Only your favorite VTubers. Live streams pinned to the top, next scheduled streams and anniversary countdowns (debut date / birthday) as cards
- **Live tab**: Live and upcoming streams from Holodex, with agency filters (All / Hololive / Nijisanji / VSPO! / Independents, etc.)
- **Search tab**: Search channels and star them as favorites. Details show subscriber/video counts and links to the latest video/stream (opens YouTube)
- **Favorite details**: Register/edit anniversaries (debut date / birthday), oshikatsu notes (date + one line, stored on device), that channel's live/upcoming streams
- **Settings tab**: Enter/save/delete your Holodex API key, sample-mode explanation

Initial suggestions show the names 一ノ瀬うるは, ローレン・イロアス, 珠乃井ナナ, chibidoki, and ズズちゃんねる
(channel IDs are not guessed; search by name to register them). Anniversaries start unset.

## Data source and sample mode

The data source is the [Holodex API v2](https://holodex.net/api/v2).

- The API key is entered in the Settings tab and stored only on the device (SharedPreferences). It is not embedded in the code
- The only external traffic is GET requests to the Holodex API. Favorites, anniversaries, and notes stay on the device
- **Sample mode**: With no API key, or when the network fails, every screen works with bundled sample data, with a banner saying so. The samples are not real channels (IDs use the `sample-` prefix)

### Getting a Holodex API key

1. Open https://holodex.net, create an account, and log in
2. Open Settings from the profile menu at the top right
3. Issue and copy a key in the API Key section
4. Paste it into the app's Settings tab and save

## Building

Offline manual build without Gradle/AGP (aapt2 + kotlinc + D8).

```sh
./build.sh            # unit tests -> APK build -> dist/yoru-oshikatsu.apk
./build.sh --skip-tests
./tests/run-tests.sh  # unit tests only
```

On Windows, use `build.bat` (runs build.sh via Git Bash / WSL).

Requirements: JDK 21, Kotlin 2.0.21, Android SDK (platforms;android-34 / build-tools;34.0.0).

Releases are signed with the official release key (certificate SHA-256:
`10:D1:EC:1A:2C:1A:F5:F9:E5:9E:E4:4D:97:FE:A4:73:41:D6:02:67:34:C6:6F:F4:6E:33:C7:73:F2:42:89:8F`). Local builds default to a locally generated debug key
(`debug.keystore`, not tracked in git). To use your own key, set the
`YORU_OSHIKATSU_KEYSTORE` environment variable (or the `RELEASE_KEYSTORE` /
`RELEASE_KEYSTORE_PASS` / `RELEASE_KEY_ALIAS` / `RELEASE_KEY_PASS` variables).
The old debug key remains in git history, so verify releases against the
fingerprint above.

## Layout

- `app/src/main/java/jp/yoru/oshikatsu/` — the app (MainActivity / HolodexClient / HolodexParser / MiniJson / AnniversaryLogic / FilterLogic / SampleData / Store)
- `tests/` — JVM unit tests for pure logic (anniversary calculation, JSON parsing, filters)
- `DESIGN.md` — design notes (Japanese)

## License

[MIT License](LICENSE).
