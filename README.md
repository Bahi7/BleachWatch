# Gotei 13 — a fan-made Wear OS watch face

An animated-hand watch face for Wear OS where **the captain tells the hour and their zanpakuto tells the minute.**
Free, unofficial, non-commercial fan project.

<p align="center">
  <img src="docs/hero.jpg" alt="The same hour shown three ways: captain in the morning, bankai in the afternoon, squad emblem on the always-on display" width="100%">
</p>

<p align="center">
  <img src="docs/minute_sweep.gif" alt="The sword minute hand sweeping through one hour" width="300">
  &nbsp;&nbsp;
  <img src="docs/day_timelapse.gif" alt="Time-lapse through all 24 hours" width="300">
</p>

## How to read it

| What you see | What it means |
|---|---|
| **Which captain** | The hour. Squad 1 at 1 o'clock, squad 2 at 2 o'clock … squad 12 at 12. |
| **Captain or bankai** | Morning (AM) shows the captain. Afternoon and evening (PM) show their bankai. |
| **The sword** | The minute hand. It pivots at the guard, so the blade points at the minute. |
| **Squad emblem** | Always-on display. Dimmed and nearly black to save battery. |

There are no numbers, no ticks and no hour hand. The art itself is the clock.

## All twelve hours

### Morning — captains

![All twelve captains, one per hour, from 1 AM to 12 AM](docs/hours_am.jpg)

### Afternoon and evening — bankai

![All twelve bankai forms, one per hour, from 1 PM to 12 PM](docs/hours_pm.jpg)

### Always-on display — squad emblems

![The twelve squad emblems shown on the always-on display](docs/ambient.jpg)

## Compatibility

| | |
|---|---|
| **Works on** | Wear OS 4 or newer: Galaxy Watch 4, 5, 6, 7, 8 and Ultra, Pixel Watch 1–4, and other Wear OS 4+ watches |
| **Format** | Watch Face Format v1. No code, no permissions, no network, no data collected. |
| **Screen** | Round. The 450 px design scales to every round Wear OS screen. |
| **Does not work on** | Wear OS 3 and older, Apple Watch, and watches with their own systems such as Xiaomi Watch S1, Huawei, Garmin or Amazfit |

## Install on your watch

The face isn't on any app store. You build it on a computer and send it to the watch over Wi-Fi.

**1. Build the APK.** You need JDK 17 and the Android SDK with platform 35. Android Studio installs both.

```bash
cd BleachWatchWFF
./gradlew :watchface:assembleDebug
```

The file appears at `BleachWatchWFF/watchface/build/outputs/apk/debug/watchface-debug.apk`.

**2. Turn on debugging on the watch.**
Settings → About watch → Software → tap *Software version* five times.
Then Settings → Developer options → turn on **ADB debugging** and **Wireless debugging**.
Tap *Pair new device* and note the IP address, port and pairing code.

**3. Pair, connect and install from the computer.** Keep the watch and computer on the same Wi-Fi.

```bash
adb pair <watch-ip>:<pairing-port>
```

```bash
adb connect <watch-ip>:<debug-port>
```

```bash
adb install -r BleachWatchWFF/watchface/build/outputs/apk/debug/watchface-debug.apk
```

**4. Pick the face.** Long-press the current watch face, swipe to the end and tap **+**, then choose **Gotei 13**.
On Galaxy watches you can also use the Galaxy Wearable phone app: Watch faces → Downloaded.

## Project layout

```
BleachWatchWFF/
  watchface/                          the watch face module (the one that gets built)
    src/main/res/raw/watchface.xml    the whole face: hour logic, AM/PM switch, sword hands, always-on
    src/main/res/drawable-nodpi/      captain_1..12, bankai_1..12, sword_1..12, emblem_1..12
    src/main/res/xml/                 preview and shape metadata
  store/                              screenshots and promo graphics
  README.md                           technical notes: hand geometry, memory budget, validation
assets/                               original source artwork
docs/                                 the images in this README
```

For hand geometry, the memory budget and how to swap artwork, see the [technical README](BleachWatchWFF/README.md).

## How it works

The whole face is one XML file in Google's [Watch Face Format](https://developer.android.com/training/wearables/wff).

- A condition on the current hour picks one of twelve groups.
- Inside each group, a second condition on AM/PM picks the captain or the bankai background.
- Each group has its own minute hand, that captain's sword, sized so every blade is the same length and every guard sits on the dial center.
- The interactive layer fades out in ambient mode, and a separate layer shows the emblem for the current hour.

## Disclaimer

This is an **unofficial, non-commercial fan project**. It is not affiliated with, endorsed by or sponsored by the rights holders.

*Bleach*, its characters, designs and emblems belong to **Tite Kubo / Shueisha**, and the anime to Shueisha, TV Tokyo, dentsu and Pierrot. The artwork here is fan-made in tribute to their work.

- The face is free. It is not sold, has no ads and does not take donations.
- It is not published on Google Play, Galaxy Store or any other store.
- **Rights holders:** if you'd like this removed, open an issue or contact the repository owner and it will be taken down promptly.

The watch face code and XML structure may be reused for your own original designs.
