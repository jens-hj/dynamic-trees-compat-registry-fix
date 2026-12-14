# Dynamic Trees Compat Registry Fix

Fixes two Dynamic Trees: Universal Compat **2.3** inconsistencies that can prevent joining multiplayer servers with errors about unknown blocks or items.

The original mod can detect different wood types depending on whether its cache is used. Every Compat and Supplementaries may then generate different furniture and signs on the client and server. This addon makes both startup paths use the same wood-resource scan.

It also ensures the server's generated tree pack reaches the client **before registry validation**. Without this, an older client pack can cause unknown branch, seed, or sapling errors before the original mod gets a chance to synchronize it.

It also keeps world generation working with data packs that scatter features widely, such as Still Life. Without this, some chunks fail with "Failed to load chunk" and the world freezes.

**If asked to restart after pack synchronization, fully quit and relaunch Minecraft, then reconnect.** This lets Minecraft register the updated trees during startup.

It stops the restart prompt from returning after every server restart. Mods such as Every Compat build leaf variants from the original mod's own generated leaves; tree detection could then pick one of those, so each generated pack differed from the last and clients were asked to restart although nothing had changed. Detection now ignores those derived leaves.

The restart prompt's title and explanation stay sharp and readable, with the background blur preserved.

### Requirements

- Minecraft **1.21.1**, NeoForge **21.1.266 or newer within 1.21.1**.
- [Dynamic Trees: Universal Compat **2.3**](https://modrinth.com/mod/dynamic-trees-universal-compat) and its dependencies.
- Install this addon on **both client and server**, alongside the original mod, then restart both.

Generated-tree caching and the original mod's server pack synchronization remain enabled. Startup performs an extra resource scan when it would otherwise reuse cached wood-finder inputs.

Back up existing worlds and test a copy before installation: furniture or items generated only by the inconsistent cached path may no longer exist. This addon does not migrate existing blocks or fix unrelated mod/configuration mismatches.

Independent addon by jens-hj. Dynamic Trees: Universal Compat is by Gabou; no original mod code or assets are redistributed.
