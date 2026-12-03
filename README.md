# LARPCRAFT

A Fabric mod for Minecraft **26.3** that lets you larp as anime and game characters. Pick a character with `/larp`, and you get their passive powers, plus three named skill items you right-click to use their skills and ultimate. Everything uses vanilla items, effects and sounds, so no resource pack is needed.

## Features

- Five characters, each with a passive, two skills and an ultimate
- Skills are triggered by right-clicking named vanilla items that the mod gives you
- Per-skill cooldowns, with vanilla sound effects on every skill
- Area skills only hit hostile mobs, so animals, villagers and friends are safe
- `/larpinfo` shows what every skill does

## Commands

| Command | What it does |
|---|---|
| `/larp` | Lists the available characters |
| `/larp <name>` | Become that character: gives you their skill items and passive effects (tab-complete supported) |
| `/unlarp` | Stop larping: removes your skill items and passive effects |
| `/larpinfo` | Shows info for your current character, or lists the names if you haven't picked one |
| `/larpinfo <name>` | Shows a character's passive, skills, items and cooldowns |

## Characters

| Character | Passive | Skill 1 | Skill 2 | Ultimate |
|---|---|---|---|---|
| **Satoru Gojo** (`gojo`) | Six Eyes: Resistance II, Night Vision | Blue (Amethyst Shard): slows and highlights nearby hostile mobs | Infinity (Ender Eye): Resistance V for 5s | Hollow Purple (Nether Star): heavy damage and Weakness to nearby hostile mobs |
| **Kiyotaka Ayanokoji** (`ayanokoji`) | Observer: Speed II, Night Vision | Observe (Book): Invisibility and Speed III | Manipulate (Fermented Spider Eye): weakens and slows nearby hostile mobs | White Room (Echo Shard): blinds and slows hostile mobs, boosts you for 15s |
| **Son Goku** (`goku`) | Saiyan Blood: Strength I, Jump Boost I | Kamehameha (Blaze Powder): burst damage around you | Kaioken (Sugar): Strength II and Speed III, with Hunger as the cost | Super Saiyan (Gold Ingot): 30s transformation with stacked buffs and a glowing aura |
| **Light Yagami** (`yagami`) | Kira's Intellect: Night Vision, Haste I | Death Note (Paper): Wither on the nearest hostile mob | Shinigami Eyes (Clock): everything nearby glows | Judgment of the New World (Netherite Ingot): Wither, Weakness and Slowness on hostile mobs |
| **Herobrine** (`herobrine`) | Phantom Presence: Night Vision, Slow Falling | Haunting Gaze (Ghast Tear): blinds and slows hostile mobs | Phantom Step (Phantom Membrane): Invisibility, Speed II, Slow Falling | Wrath of Herobrine (Diamond): Wither on hostile mobs, Strength and Resistance for you |

Cooldowns are 20s for skill 1, 30s for skill 2 and 120s for ultimates. Use `/larpinfo <name>` in game for exact numbers.

## How to play

1. Run `/larp <name>` to pick a character. You receive three named items.
2. Right-click an item to use its skill. Only the named items work, not plain ones with the same type.
3. If you die and lose your items, run `/larp <name>` again to get fresh ones.
4. Run `/unlarp` when you're done.

Your picked character and skill cooldowns are kept in memory, so they reset when the game closes.

## Installing

You need:

- Minecraft **26.3** (Java Edition)
- [Fabric Loader](https://fabricmc.net/use/) 0.19.5 or newer
- [Fabric API](https://modrinth.com/mod/fabric-api) for 26.3

Put the Fabric API jar and the LARPCRAFT jar in your `mods` folder, then launch the Fabric profile.

## Building from source

You need **Java 25**.

```
git clone https://github.com/leaffoil/LARPCRAFT.git
cd LARPCRAFT
./gradlew build
```

The mod jar is in `build/libs/`. Use `larpcraft-1.0.0.jar` and ignore the `-sources` jar. To test in a development game without installing anything:

```
./gradlew runClient
```

On Windows, use `.\gradlew` instead of `./gradlew`. For general setup help, see the [Fabric Documentation](https://docs.fabricmc.net/develop/getting-started/creating-a-project#setting-up).

## Development log

- **October 21, 2026** - Started the project and added the `/larp` command (it didn't do anything yet)
- **October 22, 2026** - `/larp` now works and shows the available characters (Gojo and Ayanokoji)
- **October 24, 2026** - `/larp <character>` now shows the character's skills
- **October 31, 2026** - Added character skills, items and `/unlarp`
- **November 3, 2026** - First working `.jar` file
- **November 18, 2026** - Added skill sounds and the `/larpinfo` command
- **November 28, 2026** - Moved development to Arch Linux, started work on Goku and Light Yagami, and made area skills hit only hostile mobs
- **December 3, 2026** - Goku and Light Yagami are working, and Herobrine was added

## Disclaimer

This is an unofficial fan project. The characters belong to their respective creators, and the mod is not affiliated with or endorsed by Mojang or Microsoft.

## License

This project is based on the Fabric example mod template, which is available under the CC0 license. Feel free to learn from it and incorporate it in your own projects.
