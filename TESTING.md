# Testing Measure Twice in the PICO Emulator

No headset is needed. Everything below was run on the official PICO Emulator 6.3.0 (macOS, Apple Silicon) on
19 Dec 2026.

## 1. Get the APK

Download `measure-twice-pico-0.2.0.apk` from the
[v0.2.0 release](https://github.com/DesignMaster-Solutions/measure-twice-pico/releases/tag/v0.2.0)
(SHA-256 `7ad6979e3a130078c5d8586d4749e6e842a83c744098323f72c4d6596641822a`), or build it:
`./gradlew assembleDebug` with JDK 17 → `app/build/outputs/apk/debug/app-debug.apk`.

## 2. Install and open

With the PICO Emulator running (`pico-cli emulator start --avd <name>`):

```
adb install -g measure-twice-pico-0.2.0.apk
pico-cli app launch com.designmastersolutions.measuretwice
```

`-g` grants the spatial data permission (`com.picovr.permission.SPATIAL_DATA`) used by plane tracking. Without it
the app asks on first launch; allow it, or the 1:1 slab falls back to a fixed 86 cm spot.

## 3. What to try (about 2 minutes)

The window shows a 122 x 56 cm vanity top, a 2D plan and a small 3D slab.

1. Pick a sink: **Oval**, **Rectangle** or **Large rectangle**. The cutout and the rails change in both views.
2. Nudge it with **Left 1 cm**, **Right 1 cm**, **Back 1 cm**, **Front 1 cm**, then **Center**. The rail
   distances under the plan update and the sink stays inside the top.
3. Press **Lock** (it is refused while the front or back rail is under the 7.5 cm sample shop minimum). The pencil-mark walk starts: the current mark turns amber on the plan and on the slab.
4. Press **On the stone 1:1**. A mixed Stage opens with the slab at real size. Plane tracking places it on the
   first table or cabinet top it finds (at least 40 x 30 cm, 50-120 cm above the floor); the window line says
   how high it was found and how far it turned to the top's long edge. In the emulator room `bedroom_day` it sits on the
   round table by the window, 70.3 cm above the floor: walk or turn the emulator camera toward the window to see
   it.
5. Look at the amber mark on the stone and pinch. It turns green and the next one turns amber; the note above the
   back edge names it. Pinching any other mark changes nothing. After the fifth the note reads the locked rails
   (for example "Done · Front 9.0 cm · Back 9.0 cm · Centered · 5 marks"). **Marked** in the window does the same.
6. **Close 1:1** closes the Stage; **New layout** starts over.

The same flow, recorded in the emulator: https://youtu.be/7eu7VyGi7QQ

## 4. Unit tests

`./gradlew testDebugUnitTest` runs 28 tests (layout limits, real sink cut lines and the template faucet clearance warning, mark walk, pinch on the current mark, shared plan, 3D marks, table-top choice
and heading). Each was seen failing on a mutated line before it passed; the mutations are listed in
[docs/toolchain.md](docs/toolchain.md).

## Known limits

- The emulator reports every plane unrotated, so turning the slab to a rotated top is proven by unit test only.
- Pinch was tested with the input the emulator injects (`pico-cli emulator input tap --source eye_hand`), not with a
  real hand. An injected tap is sometimes lost; repeat it.
