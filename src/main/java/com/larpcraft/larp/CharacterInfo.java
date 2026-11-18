package com.larpcraft.larp;

public class CharacterInfo {

    public static String text(LarpCharacter character) {
        return character.displayName() + "\n"
                + character.description() + "\n"
                + skills(character.id());
    }

    private static String skills(String characterId) {
        return switch (characterId) {
            case "gojo" ->
                    "Passive - Six Eyes: always on. Resistance II and Night Vision.\n"
                            + "Skill 1 - Blue (Amethyst Shard, 20s cooldown): mobs within 8 blocks get Slowness IV and Glowing for 5s.\n"
                            + "Skill 2 - Infinity (Ender Eye, 30s cooldown): you get Resistance V for 5s.\n"
                            + "Ultimate - Hollow Purple (Nether Star, 120s cooldown): mobs within 10 blocks take heavy damage and get Weakness II for 10s.";
            case "ayanokoji" ->
                    "Passive - Observer: always on. Speed II and Night Vision.\n"
                            + "Skill 1 - Observe (Book, 20s cooldown): you get Invisibility and Speed III for 10s.\n"
                            + "Skill 2 - Manipulate (Fermented Spider Eye, 30s cooldown): mobs within 8 blocks get Weakness II and Slowness II for 10s.\n"
                            + "Ultimate - White Room (Echo Shard, 120s cooldown): mobs within 12 blocks get Blindness and Slowness III for 10s, and you get Strength II, Speed IV and Resistance I for 15s.";
            default -> "No skills yet.";
        };
    }
}