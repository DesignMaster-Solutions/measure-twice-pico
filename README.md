# Measure Twice for PICO

You cut the sink hole in a stone vanity top once. Too close to an edge, the thin rail cracks and the slab is scrap.
Measure Twice puts the cutout on the top at real size and walks the installer through the five pencil marks
before the cut: look at the amber mark, pinch, and the next one lights up.

![The slab at real size on a table, two marks done, the note naming the next one](docs/evidence/r1238-pinch-on-the-stone.png)

[Demo video](https://youtu.be/7eu7VyGi7QQ) · [Try it in the PICO Emulator](TESTING.md) · [Submission text](docs/SUBMISSION.md)

Port of [Measure Twice](https://github.com/DesignMaster-Solutions/measure-twice), a SPECS Lens for stone
fabricators, to the PICO Platform for the [PICO Space Program](https://pico-space-program.devpost.com/)
(Build with AI). Target categories: Best XR Productivity & Tools Port (Emulator Project) and Best Use of Agentic Workflow.

Status, 21 Dec 2026 (v0.3.0, adds the Kraus faucet-clearance warning): the Spatial SDK 6.3.4 app builds and runs in the PICO Emulator 6.3.0 as a 2D window with
the slab stand-in seen from above (122 x 56 cm), the three sink cards (two from manufacturer cutouts), the four rail distances, 1 cm nudges
and the shop-minimum check that blocks the lock (amber when a front/back rail is under 7.5 cm)
([screenshot](docs/evidence/r1048-sink-cards-rails.png)). Lock freezes the layout and starts the pencil-mark walk:
the next mark (four corners, then the faucet hole) is highlighted and named, each "Marked" moves it on, and the
fifth ends with the summary of the locked rails ([screenshot](docs/evidence/r1049-mark-walk.png)). The geometry is a straight port of the Lens math
(`content/Layout.kt`, with the Lock/Marked/Unlock state machine of the Lens controller), checked by `./gradlew testDebugUnitTest` with the same assertions as the Lens self-check.
Below the plan, the same layout is drawn as a scaled 3D slab in a SpatialView inside the window (`content/Slab3D.kt`: stone box, cutout, faucet hole and the five marks, which turn amber when current and green when done) and follows every nudge, sink change and Marked ([3D slab](docs/evidence/r1050-slab-3d.png), [mid-walk](docs/evidence/r1050-slab-3d-walk.png)).
"On the stone 1:1" opens a mixed Stage with the slab at real size; plane tracking (`content/SlabTop.kt`, `PlaneTrackingManager`) puts it on the counter-height surface it finds (table or cabinet first, at least 40 x 30 cm, 50-120 cm above the detected floor) and falls back to an 86 cm spot when there is none. In the emulator bedroom (`bedroom_day`) it sits on the round table in the window nook, 70.3 cm above the floor ([screenshot](docs/evidence/r1052-slab-on-detected-table.png), [zoom](docs/evidence/r1052-slab-on-detected-table-zoom.png)); that table is far smaller than the slab, the emulator has no vanity.
The slab turns to the long edge of the detected top (`slabYawDeg`; the emulator sends every plane unrotated, so the turned case is proven by unit test only).
On the stone, the five marks take gaze and pinch (`detectSpatialTapGesture` in `content/SlabStage.kt`). Only the current mark counts; pinching another one changes nothing. A note above the back edge names the next mark and turns to whoever is looking.
The demo video is a real capture from the PICO Emulator, driven by the agent through the PICO CLI (recipe in `docs/video/`).
Not done yet: a headset run. Pinch was tested with the input the emulator injects, not with a real hand.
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
| Three sink cards (Kohler K-2210, Kraus KCU-241, Kraus KCU-251) | Same three, as spatial UI cards |
| Rail distances written on the stone | Same, as world-anchored labels |
| Shop minimum slider (7.5 cm sample) | Same |
| "Marked" button | Gaze and pinch on the mark itself, button kept |
| LEAF scenarios (7 done criteria) | Same 7 criteria as emulator checks driven by `pico-cli interact` and `capture` |

Done = the 7 criteria from the SPECS design brief pass in the PICO Emulator, with screenshots from
`pico-cli capture`, and a video of the emulator run (real capture, no generated footage, as the rules ask).

## Honest limits (expected)

- No PICO headset here: emulator only, as the program allows ("No Headset Needed").
- Scene understanding in the emulator uses its virtual rooms, not a real slab.
- The Oval card is a real catalog cutout: Kohler K-2210 Caxton, whose [spec sheet](https://resources.kohler.com/webassets/kpna/catalog/pdf/en/K-2210_spec.pdf) says "Fits standard 14- x 17-inch countertop cutout" (43 x 36 cm in the app, within 0.5 cm, `RealSinkTest`). Centered on the 22-inch (56 cm) top it leaves 10 cm front and back, above the 7.5 cm minimum.
- The Rectangle card is a real cut line too: Kraus KCU-241 Elavo, whose [undermount template DXF](https://images.salsify.com/raw/upload/s--Y0YzEY9e--/zlwbwambotccfwkhgmnn.dxf) (linked on the [product page](https://www.kraususa.com/kraus-kcu-241-rectangular-undermount-21-ceramic-bathroom-sink-in-white.html)) marks "Cut Along This Line" at 455 x 295 mm with 9 mm corners (45.5 x 29.5 cm in the app, exact, `RealSinkTest`). The same template asks for at least 4.5 in (11.4 cm) from the wall for faucet clearance; centered on the 22-inch top the back rail is 13.25 cm. The demo video was recorded with the earlier 46 x 33 cm sample.
- The Large rectangle card is the Kraus KCU-251 cut line: its [undermount template DXF](https://images.salsify.com/raw/upload/s--O1qkmJFe--/iwzzgkywswhchba88fzc.dxf) (linked on the [product page](https://www.kraususa.com/kraus-kcu-251-rectangular-undermount-23-ceramic-bathroom-sink-in-white.html)) marks "Cut Along This Line" at 506 x 342 mm with 9 mm corners (50.6 x 34.2 cm in the app, exact, `RealSinkTest`). Centered on the 22-inch top its back rail is 10.9 cm, under the 4.5 in (11.4 cm) faucet clearance the same template asks for; one 1 cm nudge toward the front gives 11.9 cm back and 9.9 cm front, still above the shop minimum. The app now says so before Lock: on the Kraus cards the Back rail turns amber and the window reads "Back 10.9 cm is under the 11.4 cm template faucet clearance · move 1 cm to the front"; one Front 1 cm clears it ([warning](docs/evidence/r1259-faucet-clearance-warning.png), [after one nudge](docs/evidence/r1259-faucet-clearance-after-nudge.png), PICO Emulator 6.3.0). It is a warning, not a lock rule (the shop decides); the Oval card has none because the K-2210 spec sheet gives no wall clearance (`RealSinkTest`, seen failing on a mutated clearance). The demo video shows the earlier 53 x 38 cm sample on this card.
- The 7.5 cm shop minimum is still a sample, not an industry standard.

## Toolchain log

See [docs/toolchain.md](docs/toolchain.md).

License: MIT
