# LARPCRAFT Development Log

## Project state

- Minecraft 26.3
- Fabric
- Java 25
- Characters implemented: Gojo, Ayanokoji, Goku, Light Yagami, Herobrine
- Commands: `/larp`, `/unlarp`, `/larpinfo`
- Tooling: Gradle, opencode

## Accepted decisions

- Area skills hit targets through walls on purpose.
- Creative players may use skills.
- Phantom Step's Slow Falling overlaps Herobrine's passive harmlessly.

## Known issues

- Character assignment and cooldowns are in memory only and reset on server restart; skills become inert until `/larp` is run again
- Items stored in chests or dropped on the ground are not removed by `/larp` or `/unlarp`, so a player can stash a set and retrieve it later (accepted limitation)
- Skill buff tracking is pruned on disconnect, so a skill buff that outlives a disconnect is not removed by `/unlarp` after reconnecting (accepted limitation)

## Next up

- Persist larp state across server restarts (optional)

## Log

## 2026-12-12

### Verified

- Area skills respect the stated radius.
- Whiffed area skills show "No targets in range" and keep the cooldown unused.
- Passive refresh does not overwrite active skill buffs.
- Skill buffs are removed on `/unlarp`, character switch and death.
- Unrelated potion effects survive.

### Area skill reach

- Fixed: area skills now filter targets by true distance from the player after the bounding-box query, so diagonal targets no longer exceed each skill's stated radius.
- Build verified, verified in game.

### Area skill whiffs

- Fixed: skills that only affect other entities now report "No targets in range" and skip the cooldown when nothing is in range; skills that also buff the caster still always fire and start the cooldown.
- Build verified, verified in game.

### Passive refresh

- Fixed: the passive refresh now checks the current effect instance and only applies a passive when no instance exists or the existing instance is ambient and invisible; it no longer overwrites skill buffs, potions, beacons or food effects.
- Verified against the mapped 26.3 jar: re-applying an effect merges flags through `MobEffectInstance.update`, which overwrites the visible and ambient flags on an existing instance.
- Build verified, verified in game.

### Skill buff cleanup

- Fixed: skill buffs applied to the caster are tracked per effect type and removed on `/unlarp`, character switch and death; passives and unrelated potion, beacon or food effects are left alone.
- Rule: a recorded effect is removed only when the current instance is not a passive, has the recorded amplifier, and its remaining duration is within 20 ticks of the expected remaining duration.
- Build verified, verified in game.

### Decisions recorded

- Area skills hit through walls on purpose, creative players may use skills, and Phantom Step's Slow Falling overlaps Herobrine's passive harmlessly.
- Known issues and Next up updated; the remaining design work is the deferred persistence task.
- Build verified, verified in game.

## 2026-12-11

### Goku

- Fixed: Kamehameha no longer heals undead hostile mobs. `INSTANT_DAMAGE` heals `#minecraft:undead`, so it now deals the same 12 damage directly to every hostile target.
- Deferred design questions: area skills hit targets through walls; a whiffed Kamehameha still consumes the cooldown; the passive refresh clears the particle-visible flag on active skill buffs; active skill buffs persist after `/unlarp` and character switch; creative players can use skills.
- Build verified, verified in game.

### Gojo

- Fixed: Hollow Purple no longer heals undead hostile mobs. `INSTANT_DAMAGE` heals `#minecraft:undead`, so it now deals the same 24 damage directly to every hostile target.
- Deferred design questions: area skills hit targets through walls; a whiffed Blue or Hollow Purple still consumes the cooldown; the passive refresh clears the particle-visible flag on active skill buffs; active skill buffs persist after `/unlarp` and character switch; creative players can use skills.
- Build verified, verified in game.

### Ayanokoji

- Reviewed, no changes needed.
- Deferred design questions: area skills hit targets through walls; the `nearbyHostile` box means diagonal reach exceeds the stated radius; a whiffed Manipulate still consumes the cooldown; the passive refresh clears the particle-visible flag on active skill buffs; active skill buffs persist after `/unlarp` and character switch; creative players can use skills.
- Build verified, verified in game.

### Yagami

- Reviewed, no changes needed.
- Deferred design questions: area skills hit targets through walls; the `nearbyHostile` box means diagonal reach exceeds the stated radius; the ultimate's self Resistance persists after `/unlarp` and character switch; creative players can use skills.
- Build verified, verified in game.

### Herobrine

- Reviewed, no changes needed.
- Deferred design questions: area skills hit targets through walls; the `nearbyHostile` box means diagonal reach exceeds the stated radius; Phantom Step's Slow Falling overlaps the passive and can be extended by it; active skill buffs persist after `/unlarp` and character switch; creative players can use skills.
- Build verified, verified in game.

## 2026-12-10

### Done

- Recloned the project to `~/Projects/LARPCRAFT` and attached it to opencode
- Ran a full read-only review of the project; the build passed
- Cooldown key made per-character and cooldown entries pruned on player disconnect
- `clearPassives()` changed to remove only mod-applied effects (ambient and not visible)
- Player death now ends the larp: skill items removed, passives cleared, character assignment removed, cooldowns pruned

### Verified

- Death handling with `keepInventory` on: skill items are removed on `/kill`
- Cooldown key and disconnect pruning: implemented and verified in game
- `clearPassives()` ambient/not-visible filtering: implemented and verified in game

### Decisions

- Dying ends the larp; the player must run `/larp` again
- Review findings rejected after checking the code: `sound(level, null, ...)` is correct, since `null` means exclude nobody so the caster hears it; `removeAll()` matches by item type plus `ITEM_NAME`, so vanilla and anvil-renamed items are safe
- Items stashed in chests or dropped on the ground survive `/larp` and `/unlarp`; accepted as a known limitation

### Notes

- Run and test with `./gradlew runClient` (client) and `./gradlew runServer` (needs `eula=true` in `run/eula.txt`)

## 2026-12-03

### Done

- Goku and Light Yagami are working, and Herobrine was added

### Verified

- Not recorded

### Decisions

- Not recorded

### Notes

- Not recorded

## 2026-11-28

### Done

- Moved development to Arch Linux, started work on Goku and Light Yagami, and made area skills hit only hostile mobs

### Verified

- Not recorded

### Decisions

- Not recorded

### Notes

- Not recorded

## 2026-11-18

### Done

- Added skill sounds and the `/larpinfo` command

### Verified

- Not recorded

### Decisions

- Not recorded

### Notes

- Not recorded

## 2026-11-03

### Done

- First working `.jar` file

### Verified

- Not recorded

### Decisions

- Not recorded

### Notes

- Not recorded

## 2026-10-31

### Done

- Added character skills, items and `/unlarp`

### Verified

- Not recorded

### Decisions

- Not recorded

### Notes

- Not recorded

## 2026-10-24

### Done

- `/larp <character>` now shows the character's skills

### Verified

- Not recorded

### Decisions

- Not recorded

### Notes

- Not recorded

## 2026-10-22

### Done

- `/larp` now works and shows the available characters (Gojo and Ayanokoji)

### Verified

- Not recorded

### Decisions

- Not recorded

### Notes

- Not recorded

## 2026-10-21

### Done

- Started the project and added the `/larp` command (it didn't do anything yet)

### Verified

- Not recorded

### Decisions

- Not recorded

### Notes

- Not recorded
