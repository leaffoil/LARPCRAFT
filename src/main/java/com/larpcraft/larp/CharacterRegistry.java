package com.larpcraft.larp;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class CharacterRegistry {

    private static final Map<String, LarpCharacter> CHARACTERS = new LinkedHashMap<>();

    static {
        add(new LarpCharacter(
                "gojo",
                "Satoru Gojo",
                "A confident sorcerer who bends space around him."
        ));
        add(new LarpCharacter(
                "ayanokoji",
                "Kiyotaka Ayanokoji",
                "A calm, calculating observer who stays one step ahead."
        ));
        add(new LarpCharacter(
                "goku",
                "Son Goku",
                "A cheerful Saiyan warrior who never backs down from a fight."
        ));
        add(new LarpCharacter(
                "yagami",
                "Light Yagami",
                "A brilliant student who holds the power of the Death Note."
        ));
        add(new LarpCharacter(
                "herobrine",
                "Herobrine",
                "A silent figure with white eyes who haunts every world."
        ));
        add(new LarpCharacter(
                "dio",
                "Dio Brando",
                "An immortal vampire who stops time itself."
        ));
        add(new LarpCharacter(
                "saitama",
                "Saitama",
                "A bored hero who ends every fight with one punch."
        ));
    }

    private static void add(LarpCharacter character) {
        CHARACTERS.put(character.id(), character);
    }

    public static Optional<LarpCharacter> get(String id) {
        return Optional.ofNullable(CHARACTERS.get(id.toLowerCase()));
    }

    public static Collection<LarpCharacter> all() {
        return CHARACTERS.values();
    }
}