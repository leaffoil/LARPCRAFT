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
                            + "Skill 1 - Blue (Amethyst Shard, 20s cooldown): hostile mobs within 8 blocks get Slowness IV and Glowing for 5s.\n"
                            + "Skill 2 - Infinity (Ender Eye, 30s cooldown): you get Resistance V for 5s.\n"
                            + "Ultimate - Hollow Purple (Nether Star, 120s cooldown): hostile mobs within 10 blocks take heavy damage and get Weakness II for 10s.";
            case "ayanokoji" ->
                    "Passive - Observer: always on. Speed II and Night Vision.\n"
                            + "Skill 1 - Observe (Book, 20s cooldown): you get Invisibility and Speed III for 10s.\n"
                            + "Skill 2 - Manipulate (Fermented Spider Eye, 30s cooldown): hostile mobs within 8 blocks get Weakness II and Slowness II for 10s.\n"
                            + "Ultimate - White Room (Echo Shard, 120s cooldown): hostile mobs within 12 blocks get Blindness and Slowness III for 10s, and you get Strength II, Speed IV and Resistance I for 15s.";
            case "goku" ->
                    "Passive - Saiyan Blood: always on. Strength I and Jump Boost I.\n"
                            + "Skill 1 - Kamehameha (Blaze Powder, 20s cooldown): hostile mobs within 10 blocks take heavy damage (about 6 hearts) and get Slowness II for 3s.\n"
                            + "Skill 2 - Kaioken (Sugar, 30s cooldown): you get Strength II and Speed III for 10s, but also Hunger III for 15s.\n"
                            + "Ultimate - Super Saiyan (Gold Ingot, 120s cooldown): a 30s transformation with Strength III, Speed III, Resistance II, Regeneration I, Jump Boost II and a visible Glowing aura.";
            case "yagami" ->
                    "Passive - Kira's Intellect: always on. Night Vision and Haste I.\n"
                            + "Skill 1 - Death Note (Paper, 20s cooldown): the nearest hostile mob within 15 blocks gets Wither III for 5s.\n"
                            + "Skill 2 - Shinigami Eyes (Clock, 30s cooldown): every living thing within 24 blocks glows for 15s.\n"
                            + "Ultimate - Judgment of the New World (Netherite Ingot, 120s cooldown): hostile mobs within 20 blocks get Wither II, Weakness II and Slowness II for 10s, and you get Resistance II for 10s.";
            case "herobrine" ->
                    "Passive - Phantom Presence: always on. Night Vision and Slow Falling.\n"
                            + "Skill 1 - Haunting Gaze (Ghast Tear, 20s cooldown): hostile mobs within 12 blocks get Blindness and Slowness II for 8s.\n"
                            + "Skill 2 - Phantom Step (Phantom Membrane, 30s cooldown): you get Invisibility, Speed II and Slow Falling for 8s.\n"
                            + "Ultimate - Wrath of Herobrine (Diamond, 120s cooldown): hostile mobs within 16 blocks get Wither III for 6s plus Weakness II and Slowness II for 8s, and you get Strength II and Resistance I for 12s.";
            default -> "No skills yet.";
        };
    }
}