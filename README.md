# Sweet Tuner

**A minimal Android guitar tuner with sweetened tunings.**

![Platform](https://img.shields.io/badge/platform-Android%208.0%2B-3DDC84)
![Language](https://img.shields.io/badge/Kotlin-2.1-7F52FF)
![Dependencies](https://img.shields.io/badge/dependencies-none-blue)
![License](https://img.shields.io/badge/license-MIT-green)
[![Release](https://img.shields.io/github/v/release/StefFriend/swettuner)](https://github.com/StefFriend/swettuner/releases/latest)

Sweet Tuner listens through the phone's microphone and shows, in one glance, the note, the string
and how far off you are, measured against a **sweetened** target rather than plain equal temperament.
It supports standard, drop, open and modal tunings, and explains each one and how to tune it.

<p align="center">
  <img src="docs/screenshot.jpg" alt="Sweet Tuner: high E string in tune with the Acoustic Stretch sweetening" width="320">
</p>

---

## Features

- **Microphone input only**: no cable or clip-on needed
- **Minimal screen**: big note name, small string number, needle or **strobe** display
  - top: current tuning, sweetening type and preset
  - bottom: detected frequency, target frequency and the string's sweetening offset
- **Automatic string detection**, or tap a string at the bottom of the screen to lock it
- **15 tunings**: standard, drop, open and modal
- **6 sweetening profiles**, including chord-aware just intonation for open tunings
- **10 starter presets** for common setups, plus **your own presets** with custom notes for each
  string and custom per-string offsets in cents
- **Built-in guide** for every tuning and sweetening: what it is, how to get there from standard
  tuning, and relative tuning by ear
- **Adjustable reference pitch** (A4 = 415–466 Hz)
- No ads, no network access, no tracking; the only permission is the microphone
  ([privacy policy](PRIVACY.md))

Store listing texts and graphics live in `fastlane/metadata/android/en-US/`, the layout used by
Google Play tooling and F-Droid.

## What is a sweetened tuning?

Guitars are fretted for **equal temperament**, where every semitone is exactly 100 cents. That makes
every key playable, but the intervals are not acoustically pure: a major third is about 14 cents wider
than the natural 5:4 ratio, and a fifth is about 2 cents narrower than 3:2. Pressing strings against
the frets also pulls notes sharp, by a different amount on each string.

A **sweetened tuning** sets each open string a few cents away from equal temperament so that the
chords you actually play sound smoother. The idea was popularised by Peterson strobe tuners. Their
built-in sweeteners are proprietary and are **not** reproduced here; Sweet Tuner uses published or
openly derived offsets instead.

Sweetening is always a compromise: what sounds better on open chords can sound worse elsewhere.
To match a piano or a backing track exactly, choose **Equal Temperament**.

## Tunings

| Family | Tunings |
|---|---|
| Standard & drop | Standard (E A D G B E), E♭ Standard, D Standard, Drop D, Double Drop D, Drop C |
| Open (chord) | Open D, Open D minor, Open E, Open G, Open G minor, Open A, Open C |
| Modal & suspended | DADGAD, CGDGCD |

## Sweetening profiles

Offsets are in cents from equal temperament, listed from string 6 to string 1.

| Profile | Offsets | Basis |
|---|---|---|
| **Equal Temperament** | 0 0 0 0 0 0 | No correction |
| **Buzz Feiten (open strings)** | −2 −2 −2 −2 +1 0 (−4 on a dropped 6th string) | Values published by Tom Anderson Guitarworks for BFTS-equipped guitars |
| **Acoustic Stretch** | −12 −10 −8 −4 −6 −3 | Widely circulated chart attributed to James Taylor's setup; compensates for fretting and capo sharpness |
| **Just Thirds** | major third −13.7, minor third +15.6 | Only the string playing the third: the B string in standard tuning, the chord's third in open tunings |
| **Just Open Chord** | depends on the tuning | Every string on its 5-limit just interval above the open chord's root (fifths +2.0, fourths −2.0, thirds as above) |
| **Just Open Chord ½** | half of the above | Smoother open chords while staying closer to equal temperament |

The chord-aware profiles adapt to the selected tuning. In Open G, for example, Just Open Chord gives
`+2.0 0 +2.0 0 −13.7 +2.0`, and in DADGAD it gives `0 +2.0 0 −2.0 +2.0 0`. The menu shows the exact
offsets and target frequencies for the current tuning.

## Presets

A preset stores a tuning, a sweetening and the reference pitch. Tap one in the menu to use it; the
tuner screen shows its name under the sweetening.

| Starter preset | Tuning | Sweetening | A4 |
|---|---|---|---|
| Electric · Buzz Feiten | Standard | Buzz Feiten | 440 |
| Electric · High gain | Standard | Just Thirds | 440 |
| Acoustic · Capo-friendly | Standard | Acoustic Stretch | 440 |
| Studio · Equal temperament | Standard | Equal Temperament | 440 |
| Drop D · Buzz Feiten | Drop D | Buzz Feiten | 440 |
| Half step down · Buzz Feiten | E♭ Standard | Buzz Feiten | 440 |
| Slide · Open G (pure) | Open G | Just Open Chord | 440 |
| Slide · Open D (pure) | Open D | Just Open Chord | 440 |
| Celtic · DADGAD | DADGAD | Just Open Chord ½ | 440 |
| Orchestra · A4 = 442 Hz | Standard | Equal Temperament | 442 |

**Custom presets** are created with *New preset from current settings*, or with *Copy & edit* on a
starter. In the editor you can:

- pick any built-in tuning, or set **custom notes** string by string, with an optional open-chord root
  so Just Thirds and Just Open Chord work on your tuning;
- pick any built-in sweetening, or enter **custom offsets** in cents for each string (±50 ¢, 0.1 ¢
  resolution); they start from the sweetening you had selected, ready to tweak;
- set the reference pitch.

A practical way to build your own sweetening: tune the guitar by ear until your reference chords
sound right, read each string's deviation with Equal Temperament, and enter those values.

## Needle or strobe

The meter has two displays; tap it on the tuner screen to switch, or choose in the menu under
*Display*.

- **Needle**: a cents scale from −50 to +50 with a ±2 cent in-tune zone.
- **Strobe**: three bands drift right when the string is sharp and left when it is flat, faster the
  further off you are, and stand still when it is in tune. The finer bands show the upper
  harmonics. Small deviations are easier to see as slow drift than as a needle position.

## Download

**Latest version: [GitHub Releases](https://github.com/StefFriend/swettuner/releases/latest).**
Download the `.apk` file and install it (you will need to allow installs from unknown sources).
Every release lists the APK's SHA-256 checksum.

Development builds from every push are available in the **Actions** tab, as the **SweetTuner-apk**
artifact of the latest successful **Build APK** run.

Builds signed with the project's release key install over older ones. Builds whose file name ends
in `-debug` are signed with a temporary key that changes every time: uninstall the previous version
before installing one (saved presets are lost).

### Publishing a release (maintainers)

1. On GitHub, open **Releases → Draft a new release**.
2. Create a new tag such as `v1.1.0` on `main`, write the release notes and press **Publish release**.
3. The **Build APK** workflow builds the APK with version name `1.1.0`, attaches it to the release
   with `SHA256SUMS.txt`, and appends the checksum to the notes.

With the signing secrets set (see *Release signing*), the APK is `SweetTuner-v1.1.0.apk`, signed
with the project's key; the notes also list the signing certificate fingerprint, and the `.aab` for
Google Play is in the run's artifacts. Without them, the release gets `SweetTuner-v1.1.0-debug.apk`
and a note telling users to uninstall the previous version first.

## Build from source

Requirements: Android Studio (Ladybug or newer) or JDK 17 plus the Android SDK.

```bash
git clone https://github.com/StefFriend/swettuner.git
cd swettuner
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

Or open the folder in Android Studio and press **Run**.

### Release signing

`./gradlew assembleRelease` builds a minified APK. It is signed with your own key when these
environment variables are set, and with the debug key otherwise:

| Variable | Value |
|---|---|
| `KEYSTORE_PATH` | path to the `.jks` keystore |
| `KEYSTORE_PASSWORD` | keystore password |
| `KEY_ALIAS` | key alias |
| `KEY_PASSWORD` | key password (optional, defaults to the keystore password) |

The GitHub workflow reads the keystore from the repository secrets `KEYSTORE_BASE64`
(the `.jks` file encoded in Base64), `KEYSTORE_PASSWORD` and `KEY_ALIAS`. Without these secrets
it builds a debug-signed APK instead. Never commit the keystore itself. Google Play accepts only
bundles signed with a real key, so the secrets are required before publishing there.

Stack: Android Gradle Plugin 8.9.1, Kotlin 2.1.20, Gradle 8.14.3, compileSdk 36, targetSdk 36, minSdk 26.
The app uses only the Android framework and the Kotlin standard library, with no third-party
dependencies.

## How it works

- **Audio**: `AudioRecord`, mono float PCM at 48 or 44.1 kHz. The `UNPROCESSED` source is used when
  the device supports it, so automatic gain control and noise suppression don't distort the pitch.
- **Pitch detection**: the YIN algorithm (de Cheveigné & Kawahara, 2002) with parabolic
  interpolation, an analysis window of at least four periods of 58 Hz (covers Drop C), and about
  23 analyses per second.
- **Stabilisation**: a median filter over recent frames removes octave glitches, followed by light
  exponential smoothing in the cents domain.
- **String matching**: the detected pitch is compared with every string's sweetened target, and the
  nearest one wins, unless a string is locked.

On synthetic guitar tones (C2 to E4, strong and weak fundamentals, noise and decay), single-frame
error is within 0.75 cents in 99.8 % of 2160 test cases, with a worst case of 1.1 cents on the lowest
strings. Smoothing reduces it further. Real strings are slightly inharmonic, so any tuner can read
a few tenths of a cent differently depending on how the string is plucked.

## Project structure

```
app/src/main/java/app/sweettuner/
├── core/                 Pure Kotlin, no Android dependencies (unit-testable on the JVM)
│   ├── Music.kt          Note names, MIDI ↔ frequency, cents
│   ├── Tunings.kt        Tuning data, descriptions, auto-generated tuning guides
│   ├── Sweetening.kt     Sweetening profiles and per-tuning offset computation
│   ├── Presets.kt        Starter presets, custom tunings/offsets, preset storage format
│   └── PitchDetector.kt  YIN detector, string matcher, smoother
├── audio/AudioEngine.kt  Microphone capture and the analysis thread
├── ui/TunerView.kt       The tuner screen with needle and strobe displays, drawn on a Canvas
├── ui/Insets.kt          Edge-to-edge system bar padding
├── MainActivity.kt       Tuner screen and microphone permission
├── MenuActivity.kt       Presets, tuning, sweetening, reference pitch and display, with explanations
├── PresetEditorActivity.kt  Custom preset editor
└── Prefs.kt              Saved settings and presets
```

## Adding a tuning or a sweetening

- **Tuning**: add an entry to `Tunings.all` in `core/Tunings.kt`, with MIDI notes from string 6 to 1.
  Set `chordRoot` (pitch class, 0 = C) if the open strings form a chord, so that the chord-aware
  sweetenings work. The step-by-step guides are generated automatically.
- **Sweetening**: add an entry to `Sweetenings.all` in `core/Sweetening.kt`, either as fixed
  per-string offsets (`SweetKind.PER_STRING`) or as a rule computed from the tuning.
- **Starter preset**: add an entry to `Presets.starters` in `core/Presets.kt`.

Contributions are welcome: open an issue or a pull request.

## Roadmap

- Capture custom offsets directly from a guitar tuned by ear
- 7-string, 12-string, bass and baritone support

## License

Released under the [MIT License](LICENSE). © 2026 StefFriend.

*Buzz Feiten Tuning System is a trademark of its respective owner. Peterson and the names of its
sweeteners are trademarks of Peterson Electro-Musical Products. This project is not affiliated
with or endorsed by either.*
