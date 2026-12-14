# Changelog

## 0.1.4

- Fix chunks failing to generate ("Failed to load chunk", then a frozen world) with data packs that scatter features widely, such as Still Life. Dynamic Trees Compat looked up the biome of every feature before placing it, including ones outside the area being generated.

## 0.1.3

- Fix the server producing a slightly different tree pack on every restart, which made clients download it and restart Minecraft even though no mods had changed. Tree detection no longer picks leaf variants that other mods derive from Dynamic Trees Compat's own generated leaves.
- After updating both sides, expect the restart prompt up to two more times while the server settles on its final pack. After that it only appears when the modpack's trees really change.

## 0.1.2

- Keep the restart prompt's title and explanation sharp instead of blurring them into the background.

## 0.1.1

- Fix joining servers whose generated tree pack contains branches, seeds, or saplings missing from the client's older pack. Pack synchronization now runs before registry validation.
- When the server pack changes, the first connection downloads it and asks you to restart Minecraft. After a full restart, reconnect to use the updated pack.

## 0.1.0

- Fix Dynamic Trees Compat 2.3 generating different wood compatibility blocks on cached and fresh startup, which can prevent joining multiplayer servers.
- Preserve generated tree caches and the original mod's pack synchronization.
