# Measure Twice for PICO (port in progress)

Port of [Measure Twice](https://github.com/DesignMaster-Solutions/measure-twice), a SPECS Lens for stone
fabricators, to the PICO Platform for the [PICO Space Program](https://pico-space-program.devpost.com/)
(Build with AI). Target categories: Best XR App Port and Best Use of Agentic Workflow.

Status, 7 Dec 2026: the Spatial SDK 6.3.4 app builds and runs in the PICO Emulator 6.3.0 as a 2D window with
the slab stand-in seen from above (122 x 56 cm), the three sample sink cards, the four rail distances, 1 cm nudges
and the shop-minimum check that blocks the lock (amber when a front/back rail is under 7.5 cm)
([screenshot](docs/evidence/r1048-sink-cards-rails.png)). Lock freezes the layout and starts the pencil-mark walk:
the next mark (four corners, then the faucet hole) is highlighted and named, each "Marked" moves it on, and the
fifth ends with the summary of the locked rails ([screenshot](docs/evidence/r1049-mark-walk.png)). The geometry is a straight port of the Lens math
(`content/Layout.kt`, with the Lock/Marked/Unlock state machine of the Lens controller), checked by `./gradlew testDebugUnitTest` with the same assertions as the Lens self-check.
Below the plan, the same layout is drawn as a scaled 3D slab in a SpatialView inside the window (`content/Slab3D.kt`: stone box, cutout, faucet hole and the five marks, which turn amber when current and green when done) and follows every nudge, sink change and Marked ([3D slab](docs/evidence/r1050-slab-3d.png), [mid-walk](docs/evidence/r1050-slab-3d-walk.png)).
"On the stone 1:1" opens a mixed Stage with the slab at real size; plane tracking (`content/SlabTop.kt`, `PlaneTrackingManager`) puts it on the counter-height surface it finds (table or cabinet first, at least 40 x 30 cm, 50-120 cm above the detected floor) and falls back to an 86 cm spot when there is none. In the emulator living room it sits on the round table in the window nook, 70.3 cm above the floor ([screenshot](docs/evidence/r1052-slab-on-detected-table.png), [zoom](docs/evidence/r1052-slab-on-detected-table-zoom.png)); that table is far smaller than the slab, the emulator has no vanity.
The slab turns to the long edge of the detected top (`slabYawDeg`; the emulator sends every plane unrotated, so the turned case is proven by unit test only).
Demo video, real capture from the PICO Emulator driven by the agent through the PICO CLI: https://youtu.be/fYSU1wvtXfQ (1:59; recipe in `docs/video/`).
Not done yet: hand/eye input, a headset run.
To install and try it in the PICO Emulator (APK, steps, unit tests): [TESTING.md](TESTING.md). Submission text (inspiration, what was ported, AI tools used): [docs/SUBMISSION.md](docs/SUBMISSION.md).
Everything below the "Plan" heading is a plan, not a result.

## What it does (in the SPECS version)

Before an irreversible cut, it lays an undermount sink cutout at real size on a vanity top blank, writes the
distance to each edge on the stone, flags a rail thinner than the shop minimum, and walks the installer through
the pencil marks corner by corner, hands free. The SPECS version runs in the Lens Studio preview only (7/7 LEAF
done criteria pass there); nothing was tried on glasses.

## Why PICO

The SPECS version had to fake the slab: a virtual 122 x 56 cm stand-in. The PICO Platform gives what the shop
version needs and the Lens did not have: passthrough with scene understanding to find the real slab top and its
edges, hand tracking for the pencil-mark walk, and eye-hand input so "Marked" does not need a free hand.

## Plan

Track: PICO Spatial SDK (Android/Kotlin), built with the PICO CLI and an AI coding agent (Claude Code with the
PICO plugin installed by `pico-cli setup`), run in the official PICO Emulator.

What gets ported, and what is new in the Submission Period (after 18 Nov 2026):

| SPECS Lens (before 18 Nov) | PICO port (new) |
|---|---|
| Virtual slab stand-in | Slab top found by scene understanding; stand-in kept as fallback in the emulator |
| Three sample sink cards | Same three samples, as spatial UI cards |
| Rail distances written on the stone | Same, as world-anchored labels |
| Shop minimum slider (7.5 cm sample) | Same |
| "Marked" button | Eye-hand select, button kept |
| LEAF scenarios (7 done criteria) | Same 7 criteria as emulator checks driven by `pico-cli interact` and `capture` |

Done = the 7 criteria from the SPECS design brief pass in the PICO Emulator, with screenshots from
`pico-cli capture`, and a video of the emulator run (real capture, no generated footage, as the rules ask).

## Honest limits (expected)

- No PICO headset here: emulator only, as the program allows ("No Headset Needed").
- Scene understanding in the emulator uses its virtual rooms, not a real slab.
- Sink sizes and the shop minimum are samples, not an industry standard.

## Toolchain log

See [docs/toolchain.md](docs/toolchain.md).

License: MIT
