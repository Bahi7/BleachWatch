# Gotei 13 — watch face (Watch Face Format)

Declarative Wear OS watch face, Watch Face Format v1 (Wear OS 4 and newer: Galaxy Watch 4/5/6/7/8, Pixel Watch, etc.). No code — the whole face is one XML file plus images, which is what Google Play requires for every new watch face since January 2025.

## How it reads

| Element | Meaning |
|---|---|
| Captain on screen | The **hour**. Squad number = hour (squad 1 = 1 o'clock … squad 12 = 12 o'clock). |
| Captain vs. bankai | **AM** shows the captain, **PM** shows the bankai state. |
| Zanpakuto | The **minute hand**. It pivots at the tsuba (guard); the blade points at the minute, the hilt swings past center as the counterweight. |
| Always-on display | The squad emblem of the current hour, pre-dimmed to ~55 %. |

## Repository layout

```
settings.gradle.kts / build.gradle.kts     Gradle 8.9 wrapper, AGP 8.7.3 (gradle/libs.versions.toml)
keystore.properties.example                copy to keystore.properties for release signing (git-ignored)
watchface/                                 the only module
  build.gradle.kts                         minSdk 33 · targetSdk 35 · release signing · monolithic bundle
  src/main/AndroidManifest.xml             hasCode=false · format version 1
  src/main/res/raw/watchface.xml           the watch face (450×450 canvas) — validated against Google's WFF v1 XSD
  src/main/res/xml/watch_face_info.xml     preview / category metadata
  src/main/res/xml/watch_face_shapes.xml   CIRCLE 450×450 → @raw/watchface
  src/main/res/drawable/preview.png        gallery preview (15:20, squad 3 bankai)
  src/main/res/drawable-nodpi/
      captain_1..12.png   450×450 opaque   AM background
      bankai_1..12.png    450×450 opaque   PM background
      sword_1..12.png     RGBA             minute hand, chroma-keyed, soft shadow baked in
      emblem_1..12.png    360×360 opaque   ambient emblem (upscaled by the renderer; kept small for the 10 MB ambient budget)
  src/main/res/mipmap-*/                   adaptive launcher icon
store/                                     Play Console listing kit (see below)
```

`drawable-nodpi` stops Android from density-scaling the bitmaps; the Watch Face Format renderer scales the 450 px canvas to 384/396/432/480 px screens itself.

## Logic in watchface.xml

* One `Condition` on `[HOUR_1_12]` with twelve `Compare` branches.
* Each branch is a `Group` with a nested `Condition` on `[AMPM_STATE]` (`0` → `captain_N`, otherwise `bankai_N`) and an `AnalogClock` whose only hand is that captain's `MinuteHand`.
* The interactive group carries `<Variant mode="AMBIENT" target="alpha" value="0"/>`; the ambient group starts at `alpha="0"` and does the reverse, showing `emblem_N` through the same hour condition.

Hand geometry, per sword: blade length (tip → guard) is normalized to 195 px; `x = 225 − width/2`, `y = 225 − pivotY·height`, `pivotX = 0.5`, `pivotY` = the guard row as a fraction of the image height, so every pivot lands on the dial center.

## Build

```bash
./gradlew :watchface:assembleDebug      # → watchface/build/outputs/apk/debug/watchface-debug.apk
./gradlew :watchface:bundleRelease      # → watchface/build/outputs/bundle/release/watchface-release.aab  (needs keystore.properties)
```
Requirements: JDK 17+, Android SDK with platform 35 (Android Studio installs it on first sync). The wrapper downloads Gradle 8.9 on first run.

### Sideload for testing
1. Watch: Settings → About watch → Software → tap *Software version* 5× → Developer options → enable **ADB debugging** and **Wireless debugging**; note IP and pairing code.
2. `adb pair <ip>:<pairing-port>` · `adb connect <ip>:<port>` · `adb install -r watchface/build/outputs/apk/debug/watchface-debug.apk`
3. Long-press the current face → swipe to the end → *Gotei 13* (or Galaxy Wearable → Watch faces → Downloaded).

## Publish on Google Play

1. **Pre-checks Google runs on upload** (both tools live in github.com/google/watchface):
   * XSD validator: `java -jar wff-validator.jar 1 watchface/src/main/res/raw/watchface.xml` — this file already passes the official v1 schema (0 errors).
   * Memory footprint evaluator: `java -jar memory-footprint.jar --watch-face watchface-release.aab --schema-version 1 --ambient-limit-mb 10 --active-limit-mb 100 --apply-v1-offload-limitations --estimate-optimization`. Worst-case estimate for this face: ≈ 3 MB ambient (all twelve 360 px emblems), ≈ 14 MB interactive (every bitmap at once) — far inside the 10 / 100 MB limits.
2. **Upload key**: `keytool -genkeypair -v -keystore gotei13-upload.jks -alias upload -keyalg RSA -keysize 2048 -validity 10000`, then fill `keystore.properties`. Enroll in Play App Signing when you create the app; the `.jks` is only your *upload* key. Never commit it.
3. **Build the bundle**: `./gradlew :watchface:bundleRelease`. Play accepts only `.aab` for new apps.
4. **Play Console → Create app** → Wear OS form factor. Under *Advanced settings → Form factors* add Wear OS and upload the AAB to a Wear OS track (internal testing first). `targetSdk 35` satisfies the Wear OS target-API requirement in force since 31 Aug 2026.
5. **Store listing** from `store/`: `icon_512.png` (app icon), `feature_graphic_1024x500.png`, and `screenshots/*.png` (1080×1080, 1:1 as Play requires for Wear OS; upload at least two, in the Wear OS screenshots slot).
6. **Data safety** form: declares *no data collected* (a WFF face has no code and no network). You still need a privacy-policy URL for the listing; a one-paragraph "this watch face collects no data" page is enough.
7. **Content rating** questionnaire, then roll out to internal testing, verify on a real watch, and promote to production. Wear-OS-only apps are reviewed against the Wear OS app quality guidelines; watch faces with no complications and no tap actions have nothing extra to satisfy.

### Intellectual-property note
The artwork depicts characters from *Bleach* (Tite Kubo / Shueisha). Google Play's impersonation and IP policy allows rights holders to file takedowns, and unlicensed fan-art watch faces are removed regularly — sometimes with a strike against the developer account. For a public listing consider a generic name and description (the `watch_face_name` string and `applicationId` are already free of the trademark), keep the listing text free of series/character names, or publish it as an internal-testing / private-link release for yourself and friends. This is a judgment call that's yours to make; the code is identical either way.

## Swapping artwork

Replace any `captain_N.png` / `bankai_N.png` with a new opaque square image (450×450 or larger; it's scaled). Emblems: opaque, 360×360. Swords must stay tip-up on a flat green background before keying; if you regenerate one, re-run the asset step so `x / y / height / pivotY` in `watchface.xml` match the new guard row.

## Possible extensions
* Thin minute hand or digits in ambient mode; a `SecondHand` (a reiatsu spark) inside each `AnalogClock`.
* A `ComplicationSlot` for battery / steps / date.
* Format version 2+ (Wear OS 5) for user flavors, e.g. a setting to swap AM/PM behaviour — raise `format.version` and `minSdk` together.
