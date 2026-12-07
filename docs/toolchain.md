# Toolchain log

## 7 Dec 2026, host: MacBook (macOS, Apple Silicon)

1. `npm install -g @picoxr/pico-cli` → `pico-cli/1.0.0 (public) darwin-arm64 node-v26.14.0`.
   The binary is `pico-cli`; `pico` on macOS is the UW PICO text editor, not this tool.
2. `pico-cli doctor` before setup: Node ok, no `.pico-env.json`, Primer CLI and Android SDK checks blocked by a
   missing Java runtime.
3. `pico-cli setup --agent-tool claude-code --region us --yes` → rc 0. Ready: PICO_HOME
   (`~/Library/PICO/sdk`), Agent Vault 6.3, Unity CLI, uv, Graphify, `pico-auth-cli-us`. Supported SDKs:
   PICO Spatial SDK 6.2 (Android/Kotlin) and PICO Unity SDK 6.0. Warning: `pico-aps` has no
   public/us/darwin/arm64 build (only needed for the Spatial Generation Service, not for this port).
4. `pico-cli emulator doctor`: platform macos, Android SDK Platform 35 ok, storage layout ok; PICO_HOME must be
   exported in the shell (`export PICO_HOME=~/Library/PICO/sdk`); emulator bundle not downloaded yet.
5. `pico-cli emulator install --yes` (without `--yes` it stops for confirmation, rc 3): 2.3 GB, checksum verified,
   PICO Emulator 6.3.0 at `~/Library/PICO/sdk/6.3/emulator`, rc 0. `emulator doctor` now reports the bundle ok.

Next: emulator bundle, `pico-cli project create` for a Spatial SDK template, first run in the emulator.
