# nodupefix (2.x — general drop-suppression)

Server-side NeoForge 1.21.1 mod. Fixes item/coin/etc. duplication when blocks are
assembled into physics contraptions.

## Install

1. Download `nodupefix-<ver>.jar` from [Releases](https://github.com/Sacfiritan/nodupefix/releases).
2. Drop it into `mods/` — on the **server** (or your single-player instance).
3. Requires **NeoForge 1.21.1** and a Sable-based physics mod (Sable / Create
   Aeronautics / simulated). Without one it loads harmlessly and does nothing.

Clients don't need it, but it's harmless if present.

## Credits

Researched, written, built and published entirely with **Claude Code** (Anthropic) —
mixin design, bytecode analysis of Create/Sable/Numismatics, and the general
drop-suppression approach.

## Mechanism

All physics assemblers in this pack funnel through one method:
`dev.ryanhcode.sable.api.SubLevelAssemblyHelper.moveBlocks(ServerLevel, AssemblyTransform, Iterable<BlockPos>)`.
Verified: Sable ships, Aeronautics, and `simulated:physics_assembler`
(`SimAssemblyHelper.assembleFromSingleBlock` → `moveBlocks`) all call it. moveBlocks
copies each block+BE into the sub-level, then removes the original; that removal path
drops the original's contents into the world → the sub-level copy + the world drop =
dupe.

Fix = two mixins:
- `SubLevelAssemblyHelperMixin` — `@Inject` HEAD/RETURN on `moveBlocks`, sets
  `AssemblyState.moving` true for the duration.
- `ServerLevelMixin` — `@Inject` HEAD (cancellable) on `ServerLevel.addFreshEntity`;
  while `moving`, any `ItemEntity` spawn returns false (not added).

Every dropped item — vanilla, Create, **Numismatics coins**, any mod — ultimately
becomes an `ItemEntity` via `addFreshEntity`, so this one choke-point catches
everything regardless of how the block stores its contents. The sub-level copy keeps
the items, so nothing is lost.

## Why this replaced the per-BE Clearable approach (v1.x)

v1 implemented `Clearable` on specific BEs (ItemDrain, Arm, Ejector, Copycat…) so
Sable's `tryClear` emptied them. That only worked for BEs whose contents are reachable
via `Clearable`/`Container`/item-capability, and needed a mixin per BE per mod. It
could not reach custom stores — e.g. Numismatics keeps coins in a `DiscreteCoinBag`
(not an item container, not a capability); the vendor/depositor is even nominally
`Clearable` via `WorldlyContainer` but its `clearContent` never touches the coin bag.
Drop-suppression is storage-agnostic and mod-agnostic, so v2 drops all the per-BE
mixins.

## Notes / gotchas

- `AssemblyState.moving` is a plain boolean (not a counter). If `moveBlocks` throws,
  the flag stays true until the next `moveBlocks` call resets it at RETURN — self-
  healing, no permanent global drop-suppression. moveBlocks isn't re-entrant.
- `ServerLevelMixin` targets `ServerLevel` (not `Level`/`ClientLevel`), so only server
  entity spawns are affected. During moveBlocks nothing legitimately spawns an
  ItemEntity, so no false suppression.
- Coverage depends on the drop happening inside the `moveBlocks` call (that's where
  Sable removes originals). If a physics mod ever drops during a *separate* phase that
  doesn't go through moveBlocks, extend by wrapping that entry point the same way
  (e.g. `SimAssemblyHelper.disassembleSubLevel`). Test assembly AND disassembly.
- `sable` is an optional dependency; `SubLevelAssemblyHelperMixin` is gated on it by
  `NoDupeFixMixinPlugin` (missing target would crash otherwise). Without Sable the
  flag never sets and `ServerLevelMixin` is a no-op.
- No compile deps on Create/Copycats/Sable jars: the Sable class is targeted by string
  (`targets=`), everything else is vanilla.

## Build

Needs JDK 21 (global `~/.gradle/gradle.properties` → `org.gradle.java.home`).
`./gradlew build` → `build/libs/nodupefix-<ver>.jar`.
