# Devpost submission text (draft, ready to paste)

Fields of the PICO Space Program form, written against the Submission Requirements of the
[Official Rules](https://pico-space-program.devpost.com/rules): inspiration, how it was built (AI tools and models,
required for Best Use of Agentic Workflow), track and award categories, what was ported, future plans. Every claim
below points to a file in this repo; nothing is planned work presented as done.

- **Project name:** Measure Twice for PICO
- **Tagline:** Lay an undermount sink cutout on the real stone top at 1:1 and walk the pencil marks before the cut.
- **Track:** Android Track (PICO Spatial SDK 6.3.4, Kotlin)
- **Award categories:** Best XR App Port; Best XR Productivity & Tools Port: Emulator Project; Best Use of Agentic Workflow
- **Repository:** https://github.com/DesignMaster-Solutions/measure-twice-pico (public, MIT, license in About)
- **APK:** https://github.com/DesignMaster-Solutions/measure-twice-pico/releases/download/v0.3.0/measure-twice-pico-0.3.0.apk
  (SHA-256 `7ad6979e3a130078c5d8586d4749e6e842a83c744098323f72c4d6596641822a`)
- **Video (1:47, PICO Emulator capture):** https://youtu.be/7eu7VyGi7QQ
- **Testing instructions:** [TESTING.md](../TESTING.md)
- **Built with:** kotlin, android, pico-spatial-sdk, pico-cli, pico-emulator, claude-code, gradle

## Inspiration

A stone shop cuts a sink hole into a vanity top once. If the cutout sits too close to the front or back edge, the
thin rail cracks and the slab is scrap. Today the layout is a tape measure and a pencil. Measure Twice started as a
SPECS Lens (github.com/DesignMaster-Solutions/measure-twice, created 17 Nov 2026, before this Submission Period)
that lays the cutout at real size and walks the installer through the marks. The Lens had to fake the slab with a
virtual stand-in; the PICO Platform has passthrough and plane tracking, so the slab can sit on the real top.

## What it does

- A window with a 122 x 56 cm vanity top, a 2D plan and a small 3D slab.
- Three sinks (Oval = Kohler K-2210 cutout, Rectangle = Kraus KCU-241 cut line, Large rectangle = Kraus KCU-251 cut line); 1 cm nudges and Center move the cutout, which never leaves
  the top. The four rail distances update under the plan.
- Lock is refused while the front or back rail is under the 7.5 cm sample shop minimum. Once locked, the
  pencil-mark walk highlights each mark (four corners, then the faucet hole) on the plan and on the 3D slab; the
  fifth "Marked" ends with the locked rails, for example "Done · Front 9.0 cm · Back 9.0 cm · Centered · 5 marks".
- "On the stone 1:1" opens a mixed Stage with the slab at real size. Plane tracking places it on the first table
  or cabinet top it finds (at least 40 x 30 cm, 50-120 cm above the floor) and turns it to the top's long edge; the
  window says how high the top was found. Without a top it falls back to an 86 cm spot.
- On the stone, look at the amber mark and pinch: it turns green and the next one lights up. Only the current mark
  counts. A note above the back edge names the next mark and turns to the installer as they walk around.

## What was ported, and what is new in the Submission Period

Ported from the Lens (TypeScript, Lens Studio) to Kotlin: the layout math and rail limits (`content/Layout.kt`) and
the Lock / Marked / Unlock state machine of the Lens controller (`Walk`, same file), with the same assertions as the Lens
self-check, now as unit tests.

New for PICO, all built from 7 Dec 2026 (first commit 4abe10a): the Spatial SDK window and 2D plan, the 3D slab in a
SpatialView (`content/Slab3D.kt`), the 1:1 mixed Stage sharing one plan with the window (`content/SlabStage.kt`),
plane tracking that picks a counter-height top and measures height from the detected floor, and the heading that
turns the slab to the top's long edge (`content/SlabTop.kt`), and gaze-and-pinch marking on the stone with the note
that faces the installer (`content/SlabStage.kt`).

## How we built it

Built by an AI coding agent: Claude Code running Claude Opus 5.5, with the PICO Spatial skills that
`pico-cli setup --agent-tool claude-code` and `pico-cli project configure` install. The agent ran every step
through the PICO CLI and logged it in [docs/toolchain.md](toolchain.md) (19 entries):

1. `pico-cli setup`, `emulator install`, `project create --sdk-type spatial` for the toolchain and the project.
2. `./gradlew assembleDebug testDebugUnitTest`: unit tests (layout limits, mark walk, pinch, shared plan, 3D marks,
   table-top choice, heading). Each test was seen failing on a mutated line before it passed.
3. `pico-cli emulator start`, `app install`, `app launch` to run it in the PICO Emulator 6.3.0.
4. `pico-cli interact act` and `interact query` so the agent clicks the buttons and reads the window text back, and
   `pico-cli capture camera move` to walk the emulator camera to the table.
5. `pico-cli capture screenshot` and `capture record` for the evidence in `docs/evidence/` and the demo video,
   recorded by `docs/video/run.sh` in one pass and captioned with ffmpeg. No generated footage and no narration.

What the emulator taught the agent, all in the log: `EulerAngles` takes degrees; a SpatialView origin is its own
bounding-box centre, so the Stage spot goes through `convertPositionFrom`; the emulator room reports table
tops as `HORIZONTAL_DOWNWARD` and a 17 x 17 cm side table first, hence the size floor and the floor-relative height.

The person on the team chose the use case, reviewed the results and owns the decisions; the agent wrote the code,
the tests and this text.

## Challenges and honest limits

- No PICO headset here: everything ran in the official PICO Emulator, as the program allows.
- The emulator reports every plane unrotated, so turning the slab to a rotated top is proven by unit test only.
- Pinch was tested with the input the emulator injects, not with a real hand.
- The Oval card is a real catalog cutout: Kohler K-2210 Caxton, whose [spec sheet](https://resources.kohler.com/webassets/kpna/catalog/pdf/en/K-2210_spec.pdf) says "Fits standard 14- x 17-inch countertop cutout" (43 x 36 cm in the app, within 0.5 cm, `RealSinkTest`). Centered on the 22-inch (56 cm) top it leaves 10 cm front and back, above the 7.5 cm minimum.
- The Rectangle card is a real cut line too: Kraus KCU-241 Elavo, whose [undermount template DXF](https://images.salsify.com/raw/upload/s--Y0YzEY9e--/zlwbwambotccfwkhgmnn.dxf) (linked on the [product page](https://www.kraususa.com/kraus-kcu-241-rectangular-undermount-21-ceramic-bathroom-sink-in-white.html)) marks "Cut Along This Line" at 455 x 295 mm with 9 mm corners (45.5 x 29.5 cm in the app, exact, `RealSinkTest`). The same template asks for at least 4.5 in (11.4 cm) from the wall for faucet clearance; centered on the 22-inch top the back rail is 13.25 cm. The demo video was recorded with the earlier 46 x 33 cm sample.
- The Large rectangle card is the Kraus KCU-251 cut line: its [undermount template DXF](https://images.salsify.com/raw/upload/s--O1qkmJFe--/iwzzgkywswhchba88fzc.dxf) (linked on the [product page](https://www.kraususa.com/kraus-kcu-251-rectangular-undermount-23-ceramic-bathroom-sink-in-white.html)) marks "Cut Along This Line" at 506 x 342 mm with 9 mm corners (50.6 x 34.2 cm in the app, exact, `RealSinkTest`). Centered on the 22-inch top its back rail is 10.9 cm, under the 4.5 in (11.4 cm) faucet clearance the same template asks for; one 1 cm nudge toward the front gives 11.9 cm back and 9.9 cm front, still above the shop minimum. The app now says so before Lock: on the Kraus cards the Back rail turns amber and the window reads "Back 10.9 cm is under the 11.4 cm template faucet clearance · move 1 cm to the front"; one Front 1 cm clears it ([warning](../docs/evidence/r1259-faucet-clearance-warning.png), [after one nudge](../docs/evidence/r1259-faucet-clearance-after-nudge.png), PICO Emulator 6.3.0). It is a warning, not a lock rule (the shop decides); the Oval card has none because the K-2210 spec sheet gives no wall clearance (`RealSinkTest`, seen failing on a mutated clearance). The demo video shows the earlier 53 x 38 cm sample on this card.
- The 7.5 cm shop minimum is still a sample, not an industry standard.

## What's next

- Run on a PICO headset and check the heading on a real, rotated stone top.
- Test the pinch with real hands holding a pencil, and size the targets from that.
- Find the slab edges, not just the plane, so the rails are measured to the real stone edge.
- Shop-defined sink templates and minimums instead of the sample minimum.

## Team

- Rodolfo Sales, Design Master Solutions LLC (Representative)
- Alan de Bortolo (Non-Eligible Team Member)
