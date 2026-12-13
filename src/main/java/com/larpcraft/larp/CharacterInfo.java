package com.larpcraft.larp;

public class CharacterInfo {

    public static String text(LarpCharacter character) {
        return character.displayName() + "\n"
                + character.description() + "\n"
                + skills(character.id());
    }

    private static String skills(String characterId) {
        String c1 = ActiveAbilities.formatCooldown(ActiveAbilities.cooldownTicks(1));
        String c2 = ActiveAbilities.formatCooldown(ActiveAbilities.cooldownTicks(2));
        String c3 = ActiveAbilities.formatCooldown(ActiveAbilities.cooldownTicks(3));
        return switch (characterId) {
            case "gojo" ->
                    "Passive - Six Eyes: always on. Resistance II and Night Vision.\n"
                            + "Skill 1 - Blue (Amethyst Shard, " + c1 + " cooldown): hostile mobs within 8 blocks get Slowness IV and Glowing for 5s.\n"
                            + "Skill 2 - Infinity (Ender Eye, " + c2 + " cooldown): you get Resistance V for 5s.\n"
                            + "Ultimate - Hollow Purple (Nether Star, " + c3 + " cooldown): hostile mobs within 10 blocks take heavy damage and get Weakness II for 10s.";
            case "ayanokoji" ->
                    "Passive - Observer: always on. Speed II and Night Vision.\n"
                            + "Skill 1 - Observe (Book, " + c1 + " cooldown): you get Invisibility and Speed III for 10s.\n"
                            + "Skill 2 - Manipulate (Fermented Spider Eye, " + c2 + " cooldown): hostile mobs within 8 blocks get Weakness II and Slowness II for 10s.\n"
                            + "Ultimate - White Room (Echo Shard, " + c3 + " cooldown): hostile mobs within 12 blocks get Blindness and Slowness III for 10s, and you get Strength II, Speed IV and Resistance I for 15s.";
            case "goku" ->
                    "Passive - Saiyan Blood: always on. Strength I and Jump Boost I.\n"
                            + "Skill 1 - Kamehameha (Blaze Powder, " + c1 + " cooldown): hostile mobs within 10 blocks take heavy damage (about 6 hearts) and get Slowness II for 3s.\n"
                            + "Skill 2 - Kaioken (Sugar, " + c2 + " cooldown): you get Strength II and Speed III for 10s, but also Hunger III for 15s.\n"
                            + "Ultimate - Super Saiyan (Gold Ingot, " + c3 + " cooldown): a 30s transformation with Strength III, Speed III, Resistance II, Regeneration I, Jump Boost II and a visible Glowing aura.";
            case "yagami" ->
                    "Passive - Kira's Intellect: always on. Night Vision and Haste I.\n"
                            + "Skill 1 - Death Note (Paper, " + c1 + " cooldown): the nearest hostile mob within 15 blocks gets Wither III for 5s.\n"
                            + "Skill 2 - Shinigami Eyes (Clock, " + c2 + " cooldown): every living thing within 24 blocks glows for 15s.\n"
                            + "Ultimate - Judgment of the New World (Netherite Ingot, " + c3 + " cooldown): hostile mobs within 20 blocks get Wither II, Weakness II and Slowness II for 10s, and you get Resistance II for 10s.";
            case "herobrine" ->
                    "Passive - Phantom Presence: always on. Night Vision and Slow Falling.\n"
                            + "Skill 1 - Haunting Gaze (Ghast Tear, " + c1 + " cooldown): hostile mobs within 12 blocks get Blindness and Slowness II for 8s.\n"
                            + "Skill 2 - Phantom Step (Phantom Membrane, " + c2 + " cooldown): you get Invisibility, Speed II and Slow Falling for 8s.\n"
                            + "Ultimate - Wrath of Herobrine (Diamond, " + c3 + " cooldown): hostile mobs within 16 blocks get Wither III for 6s plus Weakness II and Slowness II for 8s, and you get Strength II and Resistance I for 12s.";
            case "dio" ->
                    "Passive - Vampiric Agility: always on. Night Vision and Speed I.\n"
                            + "Skill 1 - Knife Throw (Iron Nugget, " + c1 + " cooldown): throws a volley of five fast knives in the direction you are looking, each dealing 4 damage.\n"
                            + "Skill 2 - Muda Rush (Gold Nugget, " + c2 + " cooldown): eight rapid hits on the nearest entity in front over about 2s.\n"
                            + "Ultimate - The World (Clock, " + c3 + " cooldown): freezes mobs and other players within 12 blocks for 5s while you stay free to move and attack.";
            case "saitama" ->
                    "Passive - One Punch Physiology: always on. Strength I, Resistance I and complete knockback resistance.\n"
                            + "Skill 1 - Consecutive Punches (Iron Ingot, " + c1 + " cooldown): eight fast hits on the nearest entity in front over about 1.5s.\n"
                            + "Skill 2 - Ground Slam (Breeze Rod, " + c2 + " cooldown): damages and knocks back all living things within 6 blocks, with a shockwave.\n"
                            + "Ultimate - Serious Punch (Mace, " + c3 + " cooldown): a massive hit on the nearest target in front that damages and launches everything in a 20-block line.";
            default -> "No skills yet.";
        };
    }
}