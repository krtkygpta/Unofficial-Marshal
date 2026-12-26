# Unofficial Marshall

A fast companion for Marshall Bluetooth earbuds, headphones, and speakers. Not the
official Marshall app, not affiliated with Marshall Group, Zound, or Airoha.

The name uses “Marshall” only to say **what devices it talks to**. The
launcher title is **Unofficial Marshall** on purpose so it is not passed
off as Marshall Bluetooth.

The stock app is slow. This is a small Compose stand-in: BLE connect, ANC /
EQ / touch, and (on Motif II) the same custom-EQ path the official app uses.

Current release: **1.1.9**.

**Tested and working** — Motif II A.N.C., Emberton II, Major IV, and Milton A.N.C.

**Likely works:** other Zound / Marshall devices on the same BLE profile
(see [Supported devices](#supported-devices)).

## Package name / official app

This build uses the **same Android package name** as official Marshall
Bluetooth:

`com.zoundindustries.marshallbt`

Some Motif / Airoha behaviour (SPP RACE, pairing identity, firmware checks)
keys off that id. Using it lets this APK spoof those checks.

**You cannot install this next to the official app.** Android allows one
app per package. Uninstall Marshall Bluetooth first, then sideload. Putting
the official app back later replaces this one (or the install is refused if
the signing keys differ).

## Features

- Scan and connect Motif-class devices (`MOTIF II A.N.C. [LE]`)
- **My Marshall switcher** — saved products plus phone-paired Marshall /
  Motif `[LE]` / Major / Monitor; tap a row to switch
- Left / case / right batteries (Motif mapping matches Android Device details)
- ANC / Transparency / Off plus 4-level strength
- Sound: **Simple** factory presets, **Advanced** custom curve
- Factory EQ: Marshall, Bass boost, Mid boost, Treble, Mid reduction
  (GATT `0017` on profile 2)
- **Custom 5-band EQ** on Motif II — drag the same filled response graph
  as Simple (160 / 400 / 1k / 2.5k / 6.25 kHz, ±6 dB) over official
  Airoha SPP + `libnative-peq`
- Named local EQ snapshots and restore last curve on connect
- **Find buds** page — illustrations, ring left or right, stop
- Multipoint host list when the buds expose `0034`
- Touch map, wear detect, UI sounds
- LE Audio experiment if firmware advertises `003d` (Motif II does not)
- Home-screen 2×2 widget: battery page + ANC page, light / dark, tap
  battery to open the app
- Themes: Material You, true black/white **Mono**, or a custom accent

## Requirements

- Android 8.0+ (API 26)
- **arm64-v8a** phone (the native PEQ library is 64-bit only)
- Bluetooth on; Motif II must already be paired for A2DP (music)

## Install

A signed release APK is produced by:

```bat
gradlew.bat assembleRelease
```

Output:

`app/build/outputs/apk/release/app-release.apk`

Sideload it **after** uninstalling official Marshall Bluetooth (same package
id — they cannot coexist). The home-screen name is **Unofficial Marshall**.

## Build from source

Need JDK 17 and Android SDK 35.

```bat
gradlew.bat :app:assembleDebug
gradlew.bat :app:assembleRelease
```

Release signing: copy `keystore.properties.example` to `keystore.properties`,
point `storeFile` at a JKS, and fill in the passwords. If that file is
missing, release is signed with the Android debug key (fine for personal use,
not for Play).

## Custom EQ (Motif II)

**Simple** lists the factory presets and shows a read-only response
plot. **Advanced** is the same plot with draggable band nodes.

Presets go over BLE GATT (`EQUALIZER_SETTINGS` / `0017`) on **profile 2**.

Band gains go over **Bluetooth Classic SPP** to the Airoha RACE UUID
`00000000-0000-0000-0099-AABBCCDDEEFF` — the same path as the official app.

| Band     | Frequency |
|----------|-----------|
| Bass     | 160 Hz    |
| Low mid  | 400 Hz    |
| Mid      | 1 kHz     |
| High mid | 2.5 kHz   |
| Treble   | 6.25 kHz  |

Range is **±6 dB**. The buds must already be paired as a normal Bluetooth
headset so Classic SPP can open.

## Supported devices

### Tested and working

- **Earbuds** — Motif II A.N.C.
- **Headphones** — Major IV and Milton A.N.C.
- **Speaker** — Emberton II

### Other compatible models

Motif A.N.C., Minor III / IV, Major V, Monitor II / III A.N.C., and other
Zound devices may work if they use the same BLE profile
(`0000xxxx-1337-1dea-feed-c0ffee70c0de`). The GATT layout comes from the
[marshall-protocol](https://github.com/c0ffee-audio/marshall-protocol)
notes for Marshall Bluetooth app 3.7.1.

### Feature availability

Available controls vary by model. Gestures, in-ear detection, and Find buds
appear only for recognized earbuds.

| Feature              | Motif II | Other Zound devices      |
|----------------------|----------|--------------------------|
| Connect / batteries  | Yes      | If they expose the chars |
| ANC + strength       | Yes      | If `0013` / `0019`/`001a`|
| EQ presets           | Yes      | If `0017` exists         |
| Custom 5-band EQ     | Yes      | Motif II Airoha path     |
| Touch / wear         | Yes      | Supported earbuds only   |
| Home widget          | Yes      | Yes                      |

Older Motif / speakers may use Graphical EQ (`000f`), custom preset (`0018`),
or tone control (`0025`) instead of Airoha SPP. Those writes are attempted
when the characteristic is present.

## Protocol

See [docs/PROTOCOL.md](docs/PROTOCOL.md).

## Project layout

```
app/src/main/java/com/marshall/motif/   UI + widget
app/src/main/java/com/marshall/motif/ble/  GATT, SPP, Motif EQ
app/src/main/jniLibs/arm64-v8a/         libnative-peq.so
docs/                                   protocol notes
```

## Disclaimer

Unofficial. Use at your own risk. Firmware differs by model and version;
if something misbehaves, disconnect, put the buds in the case, and reopen
the official app once.

## License

MIT — see [LICENSE](LICENSE). Native PEQ and Marshall trademarks: [NOTICE](NOTICE).
