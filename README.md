# Diggus Optimus

Diggus Optimus is a standalone Fabric 26.3 fork of Diggus Maximus Reborn. It keeps
Diggus Maximus's original mining behavior and adds a small set of focused
client and server features.

## Added features

- Staircase Up and Staircase Down, both with four blocks of vertical clearance
- Live two-color outlines while the excavation key is active, including faint
  see-through lines for selected blocks behind the front wall
- Clean merged exterior outlines without shared lines between adjacent blocks
- Per-player block and distance preferences, clamped to the server's hard maximums
- A non-pausing quick menu (default key: G) for limits and direct shape selection
- Per-shape switches in Mod Menu that control the cycle key and quick menu
- Player-selectable visible and see-through outline colors in Mod Menu
- Optional server-side auto-collection for every player-mined block, including
  ordinary single-block mining and the first block of an excavation
- Optional instant XP-orb collection that preserves vanilla Mending behavior
- Optional vanilla-style Fortune drops from Ancient Debris

## Original shapes retained unchanged

- No Shape
- Horizontal Layer
- Vertical Layer
- Hole
- 1x2
- 1x2 Tunnel
- 3x3
- 3x3 Tunnel

Diggus Optimus conflicts with Diggus Maximus and LiteMiner by design. Use Diggus Optimus
instead of loading either original mining mod alongside it.

## Server and player limits

The server's `maxMinedBlocks` and `maxMineDistance` settings are hard caps.
Each player can choose lower personal values. Client requests are always
clamped again by the server before excavation begins.

## Credits and license

Based on [Diggus Maximus Reborn](https://github.com/qyl27/DiggusMaximus) by
kyrptonaught and qyl27. Distributed under the original MIT License.
