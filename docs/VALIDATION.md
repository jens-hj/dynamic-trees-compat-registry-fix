# Validation

## 0.1.3: stable generated pack

Incident: the Engineering LAN server staged a different pack on nearly every restart (fingerprints cycled `bad1a1bc…` → `63abdd5d…` → `8f810a39…` → `f13767a3…`), each time rewriting 26 files. Diffing two consecutive packs shows only the eleven `everycomp:ch_shroomcraft_*_purple_shroomwood` trees changing, and only in their leaves, e.g. `…/ch/dynamictreescompat/orange_white_flower_golden_apple_purple_slime_leaves_leaves_leaves` → `…/cherry_orange_white_flower_golden_apple_purple_slime_leaves_leaves_leaves_leaves`.

`StructuralRegistryDetector.findBest` keeps the first best-scoring leaves block in registry (hash) order. Replaying its scoring over the client registry snapshot for `ch_shroomcraft_bundled_purple_shroomwood` gives 22 leaves tied at the top score of 8: 11 real `everycomp:ch/forgeweave/*_purple_slime_leaves` and 11 `everycomp:ch/dynamictreescompat/*` variants that Every Compat derives from the previously generated pack. Picking a derived one changes the next pack's derived names, which changes the tie again.

Isolated, muted production client under Xvfb with the current Engineering mod set, the server's authoritative pack `8f810a39a566993e88c0a89f` and no generation cache: loads and exits normally with the new mixin applied (`require = 1`), detects 489 candidates identical to the live 0.1.2 client's cache, and keeps 394 active trees. Build, testmod compilation and the release preview pass.

Not reproduced in isolation: the dedicated-server loop itself (no current server fixture). Confirm on the live server by checking that the `active pack` fingerprint in the startup log stops changing after two restarts.

## 0.1.2: readable restart prompt

Build, testmod compilation, and the non-publishing release preview pass. An isolated, muted production client under Xvfb opened DTC's original `PendingRestartScreen` using the test auditor's `restart-screen` mode. After 40 ticks it saved `build/audit/client/screenshots/restart-screen.png` and exited normally. Visual inspection confirms sharp title, wrapped explanation, and both original buttons over the blurred panorama.

The rendering mixin is registered only in the Mixin configuration's `client` list. The production jar contains four addon classes, with no test classes. The 0.1.1 networking implementation is unchanged; the full login regression was not rerun for this visual-only patch.

## 0.1.1: stale generated-pack recovery

Tested with isolated production Minecraft 1.21.1 / NeoForge 21.1.266 launches, Java 21, and Engineering fixtures. The server binds only to `127.0.0.1:25579`; the client uses an offline test identity, a separate game directory, Xvfb, and muted audio. No live player connection or world modification is involved.

The server fixture uses the hosted server's generated tree definitions and pack fingerprint `4a65e4d40fda1239e1adf177`. The initial client uses its older authoritative pack `b2c05e297728e8d7cf61d0ac`, missing oak, fancy oak, and the two enchanted Terralith mushroom families reported in the incident.

1. **Baseline:** 0.1.0 on both sides reproduces the unknown-registry-keys disconnect, including `dynamictreescompat:minecraft/oak_branch`.
2. **Transfer:** upgrade only the isolated server to 0.1.1. The still-0.1.0 client receives the new authoritative pack, stages it for restart, and shows DTC's explicit restart message instead of registry rejection.
3. **Reconnect:** upgrade the isolated client to 0.1.1 and fully relaunch it. The staged pack is activated with the server's fingerprint. Every registered ID matches: **15,865 blocks and 18,852 items**, with no client-only or server-only entries.

Use `scripts/check-pack-sync.py build/audit` to check baseline, transfer, and reconnect logs plus the saved `reconnect-result.json`. The reconnect auditor requires entering the world and staying connected for 100 ticks. It also checks that the restart prompt does not repeat. Use `scripts/compare-registries.py` on the server/client snapshots to compare all IDs.

The fix moves the existing DTC task immediately before configuration starts. It neither duplicates the task nor changes its payloads, transfer validation, acknowledgement, or restart behavior; every other queued task retains its relative order.

Build and the non-publishing Modrinth preview pass. The production jar contains three addon classes and no test classes or upstream code/assets.

## 0.1.0

Tested on Minecraft 1.21.1, NeoForge 21.1.266, Java 21, and the Engineering 1.3.0 modpack with Dynamic Trees Compat 2.3. Tests use isolated production client/server launches, not the user's running game or hosted server.

### Registry regression

| Scenario | Blocks | Items |
| --- | ---: | ---: |
| Original mod, fresh client/server | 15,853 | 18,850 |
| Original mod, cached server | 15,934 | 18,934 |
| Fixed client, fresh | 15,853 | 18,850 |
| Fixed client, cached | 15,853 | 18,850 |
| Fixed server, fresh | 15,853 | 18,850 |
| Fixed server, cached | 15,853 | 18,850 |

Comparisons check every registered block and item ID, not just counts. All fixed snapshots match exactly. The 81 blocks and 84 items added by the original cached path are all Every Compat/Supplementaries variants of `sappy_maple`, `hollow_ancient`, and `hollow_blossom`.

The cached scenarios use a separate test-only fixture to keep an existing snapshot eligible despite launcher-dependent input fingerprints. It changes only the input-fingerprint eligibility check: candidate data, pack fingerprint, the original cache loader, and registration code remain in use. Logs confirm cached loading; patched logs additionally confirm the replacement resource scan. Neither the fixture nor the auditor is packaged in the released addon.

### Existing-world preflight

A read-only audit copy of the hosted world was scanned: 32,205 region chunk records, plus playerdata and saved-data files. No affected block/item references or scan errors were found. An isolated patched server loaded a copy of that world, reached the server-started event, and shut down successfully.

This is not a general migration guarantee for other worlds. Back up and inspect worlds that may already contain the removed compatibility variants. The scan excludes `level.dat` registry snapshots, which list unused entries too; actual world loading is checked separately.

### Multiplayer

A patched cached client joined a patched fresh-cache dedicated server running the hosted-world copy. It completed the original DTC configuration handshake, entered the world, remained connected for 100 client ticks, and exited normally. The test used an offline test identity and a loopback-only server; no live hosting account or player session was used.

### Packaging

The release contains only two addon classes, its Mixin configuration, NeoForge metadata, the original icon, and MIT license. It contains no upstream classes or assets and no test classes. Unsupported DTC versions are rejected by the exact `2.3` dependency constraint.

The build provides its own non-publishing `-PmodrinthDryRun` guard: Minotaur 2.10 does not implement that flag itself.
