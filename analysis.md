# LARPCRAFT Mod Analysis

## 1. Project Map

| File | Package | Purpose |
|------|---------|---------|
| `LARPCRAFT.java` | `com.larpcraft.larp` | Main mod initializer; registers commands and ability systems on mod load |
| `CharacterRegistry.java` | `com.larpcraft.larp` | Static map of character IDs to `LarpCharacter` records. Currently has: gojo, ayanokoji, goku, yagami, herobrine |
| `LarpCharacter.java` | `com.larpcraft.larp` | Simple record with `id`, `displayName`, `description` |
| `PlayerCharacters.java` | `com.larpcraft.larp` | Tracks which character each player (by UUID) is currently using |
| `SkillItems.java` | `com.larpcraft.larp` | Maps character IDs to item stacks; handles giving/removing skill items from inventory |
| `PassiveAbilities.java` | `com.larpcraft.larp` | Server tick event; applies passive effects based on player's selected character |
| `ActiveAbilities.java` | `com.larpcraft.larp` | `UseItemCallback`; handles skill activation when right-clicking with skill items |
| `LarpCommand.java` | `com.larpcraft.larp` | Command registration for /larp, /unlarp, /larpinfo |
| `ExampleMixin.java` | `com.larpcraft.larp.mixin` | Mixin for server-side entity/block behavior (empty) |
| `ExampleClientMixin.java` | `com.larpcraft.larp.client.mixin` | Mixin for client-side Minecraft startup (empty) |
| `larpcraft.mixins.json` | resources | Server mixin config; mixes `ExampleMixin` package |
| `larpcraft.client.mixins.json` | resources | Client mixin config; mixes `ExampleClientMixin` package |
| `fabric.mod.json` | resources | Mod descriptor; defines mod ID, version, entrypoints, dependencies |
| `LARPCRAFTClient.java` | client | Client mod initializer (empty, suitable for rendering setup) |

**Build files:**
- `build.gradle` - Loom 1.18.4, Fabric API 0.164.0+26.3, Minecraft 26.3, Java 25
- `gradle.properties` - `minecraft_version=26.3`, `loader_version=0.19.5`, `loom_version=1.18-SNAPSHOT`, `fabric_api_version=0.164.0+26.3`
- `settings.gradle` - Fabric repository + Maven Central

**Version check:** All versions align with Minecraft 26.3 and Java 25. No mismatches detected.

---

## 2. Build Check

Clean build: **BUILD SUCCESSFUL** in 2s. No compilation errors, no warnings.

---

## 3. Architecture

**How characters, skills, item triggers, cooldowns, and command registration work:**

- **Character data** is stored in `CharacterRegistry` as a `LinkedHashMap<String, LarpCharacter>`. Five characters are pre-registered: Gojo, Ayanokoji, Goku, Light Yagami, Herobrine.
- **Player state** is tracked in `PlayerCharacters` (per-UUID mapping of selected character ID).
- **Item triggers**: When a player right-clicks with an item, `ActiveAbilities.register()`'s `UseItemCallback` checks:
  1. Player is a `ServerPlayer` and not spectator
  2. Player has a selected character
  3. The held item matches a skill item for that character (via `SkillItems.slotOf()`)
  4. Cooldown has passed (via `LAST_USED` map)
  5. Then calls the character's skill handler (`gojo()`, `ayanokoji()`, etc.)
- **Cooldowns** are shared per player+slot in a `HashMap<String, Integer>` keyed by `uuid:slot`. Cooldown ticks are hardcoded: skill 1 = 400 ticks (20s), skill 2 = 600 ticks (30s), ultimate = 2400 ticks (120s), same for all characters.
- **Command registration**: `/larp <name>` calls `selectCharacter()` which clears old state, applies new passives/items, and gives feedback. `/unlarp` clears all state. `/larpinfo` shows descriptions.
- **Sound**: Skills play vanilla Minecraft sounds (e.g., `AMETHYST_BLOCK_RESONATE`, `BLAZE_SHOOT`).
- **Feedback**: All `sendSystemMessage` / `sendSuccess` calls use the command source player, so feedback is visible only to the player who ran the command.

**Adding a new character:** Currently, a new character requires:
1. Adding an entry to `CharacterRegistry` static map
2. Adding a `case` in `PassiveAbilities.apply()` for passives
3. Adding a `case` in `ActiveAbilities.activate()` dispatch
4. Adding a `case` in `ActiveAbilities.gojo()`/`ayanokoji()`/`goku()`/`yagami()`/`herobrine()` with skill logic
5. Adding item mappings in `SkillItems` `ITEMS` map
6. Adding skill descriptions in `CharacterInfo.skills()` and `ActiveAbilities.describe()`
7. Updating cooldown handling if different cooldowns are needed

This is **not** just one class + one registration — it touches at least 5-6 files with duplicated switch/logic. Adding Goku, Light Yagami, or Herobrine would require the same multi-file work they already have done (they're already in the registry and have full skill implementations).

---

## 4. Bug and Risk Review

| Severity | File/Line | Problem | Suggested Fix |
|----------|-----------|---------|---------------|
| **Critical** | `PassiveAbilities.java:58-65` | `clearPassives()` removes **all** effects of the listed types from the player, not just the character's passives. If the player had Resistance from a golden apple, it gets removed too. | Track which effects were applied by the mod (e.g., store effect IDs), or only remove effects applied *after* the passive was set. |
| **Critical** | `PlayerCharacters.java:20-22` / `PassiveAbilities.java:21` | Passives are applied every 5 server ticks via `ServerTickEvents.END_SERVER_TICK`. No check for player logout, dimension change, or ghost effects persisting after /unlarp. The tick loop still iterates all players and applies passives if `PlayerCharacters.get()` returns a value. | Add a player logout event handler or use `PlayerEvent.PlayerLoggedOutEvent` to clear passives. Consider tracking passive effect IDs. |
| **Critical** | `SkillItems.java:86-93` | `removeAll()` removes **all** skill items from the player's entire inventory, not just the character's items. If a player somehow has items from multiple characters, all get deleted. | Track which slots contain which character's items, or compare NBT/data before deleting. |
| **Critical** | `ActiveAbilities.java:28` | `LAST_USED` cooldown map is keyed by `uuid:slot`, **not per-character**. Two players with different characters sharing the same skill slot index would overwrite each other's cooldowns. | Change key to `uuid:characterId:slot` or include character ID in the key. |
| **Medium** | `ActiveAbilities.java:287` | `sound(level, null, ...)` passes `null` as the source player. In Fabric/Minecraft, this plays the sound at the block position rather than specifically for the player. May result in sound not being heard or being heard by nearby players incorrectly. | Pass `player` as the first argument: `level.playSound(player, ...)`. |
| **Medium** | `ActiveAbilities.java:98-115` / similar in other skill methods | Skill methods return `true` at the end unconditionally (after executing a valid slot), but the `switch` also has a `default -> { return false; }`. If an unexpected slot value occurs, the method still returns `true` from outside the switch flow... wait, actually looking more carefully: the switch default returns `false`, and the valid cases end with `return true` after the switch block. But the method structure is `switch (...) { case 1 -> ...; case 2 -> ...; case 3 -> ...; default -> { return false; } } return true;`. So if slot is 1, 2, or 3, it executes the case body and then hits `return true` after the switch. If slot is something else, default returns `false`. This is actually correct but the pattern is confusing. | Refactor to make return values explicit; consider using a boolean flag. |
| **Medium** | `ActiveAbilities.java:51` | Cooldown key `serverPlayer.getUUID() + ":" + slot` could overflow or collide if UUIDs contain colons (unlikely but possible). More importantly, it's not per-character. | Use a more robust key format, or include character ID. |
| **Medium** | `PassiveAbilities.java:10-11` | `DURATION = 300` (15s) and `REFRESH_INTERVAL = 100` (5s) are hard-coded. The descriptions in `CharacterInfo` and `ActiveAbilities.describe()` also hard-code "20s cooldown", "30s cooldown", "120s cooldown". These drift out of sync. | Centralize cooldown values in one place and reference them everywhere. |
| **Low** | `SkillItems.java:95-101` | `matches()` checks both `stack.is(def.item())` AND custom name equality. If a player renames an item or if the name component is lost (e.g., after merging in an anvil), the item won't be recognized as a skill item. | Consider checking only the item instance, or store the name as lore rather than a data component that can be overwritten. |
| **Low** | `ActiveAbilities.java:257-262` | `nearbyHostile()` filter uses `entity instanceof Enemy`. In Minecraft 26.3, `Enemy` is an interface that most mobs implement, but some mobs (like villagers, animals) do not. This is likely intentional (only hostile mobs should be affected), but it could miss some edge cases. | Consider also checking `entity.isAlive()` and `entity.getType().getCategory() == EntityCategory.MONSTER` as a fallback. |
| **Low** | `LarpCommand.java:60` | `context.getSource().getPlayerOrException()` will throw an `CommandSyntaxException` if the command is run from console or non-player source. The method doesn't guard against this gracefully. | Add a check `if (!(context.getSource() instanceof ServerPlayer))` and send a failure message. |

---

## 5. API Accuracy

| Item | Status | Note |
|------|--------|------|
| `net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback` | ✅ Used correctly | Standard Fabric API 0.164 for 1.21 / 26.3 |
| `net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents` | ✅ Used correctly | END_SERVER_TICK event for server-side ticking |
| `net.fabricmc.fabric.api.event.player.UseItemCallback` | ✅ Used correctly | Called when player uses an item |
| `net.minecraft.commands.Commands.literal()` | ✅ Used correctly | Standard Brigidadier-based command registration |
| `net.minecraft.world.effect.MobEffects` | ✅ Used correctly | All referenced effects (RESISTANCE, NIGHT_VISION, etc.) exist in 26.3 |
| `net.minecraft.world.effect.MobEffectInstance` | ✅ Used correctly | Correct constructor usage: new MobEffectInstance(effect, duration, amplifier, ambient, particles, true) |
| `net.minecraft.world.item.Items` | ✅ Used correctly | All referenced items (AMETHYST_SHARD, ENDER_EYE, etc.) exist in 26.3 |
| `net.minecraft.world.item.ItemStack` | ✅ Used correctly | Standard usage |
| `net.minecraft.world.item.DataComponents` | ✅ Used correctly | ITEM_NAME component used for skill item naming |
| `net.minecraft.world.entity.monster.Enemy` | ✅ Used in `nearbyHostile` filter | Exists in 26.3 as a functional interface for mob filtering |
| `net.minecraft.commands.CommandSourceStack` | ✅ Used correctly | Standard command source |
| `com.mojang.brigadier.arguments.StringArgumentType` | ✅ Used correctly | Standard brigadier argument type |
| `Identifier.fromNamespaceAndPath()` | ✅ Used correctly | `LARPCRAFT.id()` helper method |
| `Component.literal()` | ✅ Used correctly | Standard Fabric Component |
| `SoundEvents.*` | ✅ All referenced sounds exist | AMETHYST_BLOCK_RESONATE, BLAZE_SHOOT, etc. are valid in 26.3 |
| `SoundSource.PLAYERS` | ✅ Used correctly | Standard sound source |
| `@Nullable` on `level.playSound(null, ...)` | ⚠️ Potential issue | Passing `null` as source may not play sound for the intended player; should pass `player` |

No clearly invented/deprecated APIs detected. All used APIs are standard for Fabric 1.21 / 26.3 / Java 25.

---

## 6. Code Quality

| Issue | File/Line | Detail |
|-------|-----------|--------|
| **Duplicated cooldown values** | `ActiveAbilities.java:24-26` | `COOLDOWN_SKILL_1 = 400`, `COOLDOWN_SKILL_2 = 600`, `COOLDOWN_ULTIMATE = 2400` are defined here but the same values are hard-coded in cooldown descriptions in `CharacterInfo.java` and `ActiveAbilities.describe()`. |
| **Hard-coded cooldown strings in descriptions** | `CharacterInfo.java:11-38` / `ActiveAbilities.describe()` | Cooldown times (20s, 30s, 120s) are repeated as text strings rather than referenced from a constant. |
| **Hard-coded effect durations** | `PassiveAbilities.java:10-11` | `DURATION = 300` (15s) and `REFRESH_INTERVAL = 100` (5s) are magic numbers. |
| **Duplicate skill logic across characters** | `ActiveAbilities.java` | Each character's skill method (`gojo`, `ayanokoji`, `goku`, `yagami`, `herobrine`) has its own switch statement with similar patterns (nearby hostile effects, sound, say). No shared helper functions. |
| **Hard-coded radius values** | `ActiveAbilities.java:91, 127, 155, 189, 225, 240, 206` | Each skill hard-codes a detection radius (8, 8, 10, 10, 12, 15, 12, 24, 20, 12, 16 blocks). These should be constants or config. |
| **No per-character cooldown configuration** | `ActiveAbilities.cooldownTicks()` | Slot 1 always -> 400 ticks, slot 2 -> 600 ticks, default -> 2400 ticks, regardless of character. A character with only 2 skills would still use the ultimate cooldown for slot 3. |
| **Unused import** | `LarpCommand.java:8` | `java.util.concurrent.CompletableFuture` imported but not used. |
| **`shortcut:` comments absent** | Entire project | Project intentionally has no comments (per user note). |

---

## Summary Table of Findings

| # | Severity | File/Line | Problem | Suggested Fix |
|---|----------|-----------|---------|---------------|
| 1 | **Critical** | `PassiveAbilities.java:58-65` | `clearPassives()` removes ALL effects of those types, not just mod-applied ones | Track applied effect IDs or use a more surgical removal approach |
| 2 | **Critical** | `SkillItems.java:86-93` | `removeAll()` deletes ALL skill items from inventory, not just the character's | Track which slots belong to which character; compare before deleting |
| 3 | **Critical** | `ActiveAbilities.java:28` | `LAST_USED` cooldown key is `uuid:slot`, not per-character — cross-player collision | Include character ID in the cooldown key |
| 4 | **Medium** | `ActiveAbilities.java:287` | `sound(level, null, ...)` may not play sound for the intended player | Pass `player` as the source argument |
| 5 | **Medium** | `PassiveAbilities.java:10-11` / descriptions | Cooldown values duplicated as numbers and as text strings | Centralize cooldown constants and reference them everywhere |
| 6 | **Low** | `LarpCommand.java:60` | `getPlayerOrException()` throws if run from console | Add a `instanceof ServerPlayer` check |
| 7 | **Low** | `SkillItems.java:95-101` | `matches()` requires exact custom name match; fragile to renaming | Check item instance only, or use lore-based matching |
| 8 | **Low** | `PassiveAbilities.java:10-11` | `DURATION` and `REFRESH_INTERVAL` are magic numbers | Name them `PASSIVE_TICKS` and `REFRESH_TICKS` |
<tool_call>