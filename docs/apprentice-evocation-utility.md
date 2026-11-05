# Apprentice Evocation: volley, search and pets

Native baseline: Apprentice Codex 1.0.1 on NeoForge 1.21.1 and Forge 1.20.1.
Core fixed at `a74ee1c8073a12ee38a7fa3fcf53ef3742232bcb` (0.1.52); no Core changes.

## Behavior

- **齐射火铳 / Tiro Volley**: effect glyph, self/ally/position + direction. Native spawn scheduling, random formations, two-thirds look-target preference, nearby/random fallback, obstruction tests, lock/turn/fire, tracers, muzzle flash, recoil and cleanup. Owner and power remain the payer; source geometry follows the actual executor's head or fixed position. Retains native no-knockback / hurt-immunity bypass. Native 200-tick channel, duration augments, native cost per 10 ticks; startup covers the first interval. It is a channel, not a physical-action lock. Empty Mana stops new summons; already paid muskets finish their short native lifecycle. Owner loss, unload and lease expiry clean them up. No standalone musket projectile glyph: native shots are hitscan.
- **搜寻信标 / Search Beacon**: player-owned native brazier at the Ars hit. Self/selected-entity placement appears a short distance ahead; block hits use the struck face. Native one-active-brazier / pending-refund checks and collision checks remain. Placement beyond the native 32-block owner leash is rejected before payment rather than spawning a brazier which immediately disappears. Search tuning uses caster level/power. Offerings, search UI, discovery and visited markers, item refunds and cancel cooldown reset are native. No effect-resource lease is attached, so the device is not deleted by a combat session timer. Native player cooldown backend is shared by this glyph.
- **驯兽口袋 / Tamer's Pocket**: only a player caster's own native pet storage. Entity hit stores an owned tamed pet; self follows native look-target/nearby-store/stored-release decision. Block hits release stored pets at nearby safe positions. Calls native ownership checks, withdraw, snapshot, safe-position search and deploy helpers rather than copying serialization. Native slow stored healing retained. Failed placement/invalid pet/unsupported caster costs no trigger Mana. Released pets are real permanent pets, without temporary summon leases. No Amplify or AOE since native level/power does not improve this utility.

All three retain native spell IDs, official Chinese names, native icon paths, scroll + Source Gem recipe generation, native cooldown/chant coordination, and Conflux/Instinct hints. No new dependency or shared Core behavior.

## Verification

- `tools/check_apprentice_evocation_utility.py` checks both actual native release JARs, exact method owners/descriptors, Forge SRG refmap entries, optional mixin registration, language/hints/pack metadata, and exclusion of native assets/classes.
- `ApprenticeEvocationUtilityGameTests` provides four targeted integration cases (including native pet roundtrip); compiled only. No Minecraft/GameTest process launched due to the user's memory constraint.
- Client visuals, live offerings/refunds, restart persistence and full in-game combinations remain unverified.
- See `apprentice-evocation-utility-build.json` for final artifacts and hashes. No CurseForge upload in this batch.

Remaining native Evocation candidates: 刃舞者、线性建造、呼唤扫帚.
