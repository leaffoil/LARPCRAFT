package com.larpcraft.larp;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class PassiveAbilities {

    private static final int DURATION = 300;
    private static final int REFRESH_INTERVAL = 100;
    private static final Identifier KNOCKBACK_MODIFIER = LARPCRAFT.id("saitama_knockback");

    private static int tickCounter = 0;

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            tickCounter++;
            if (tickCounter % REFRESH_INTERVAL != 0) {
                return;
            }
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                PlayerCharacters.get(player.getUUID()).ifPresent(id -> apply(player, id));
            }
        });
    }

    public static int currentTick() {
        return tickCounter;
    }

    public static void apply(ServerPlayer player, String characterId) {
        switch (characterId) {
            case "gojo" -> {
                applyPassive(player, new MobEffectInstance(MobEffects.RESISTANCE, DURATION, 1, true, false, true));
                applyPassive(player, new MobEffectInstance(MobEffects.NIGHT_VISION, DURATION, 0, true, false, true));
            }
            case "ayanokoji" -> {
                applyPassive(player, new MobEffectInstance(MobEffects.SPEED, DURATION, 1, true, false, true));
                applyPassive(player, new MobEffectInstance(MobEffects.NIGHT_VISION, DURATION, 0, true, false, true));
            }
            case "goku" -> {
                applyPassive(player, new MobEffectInstance(MobEffects.STRENGTH, DURATION, 0, true, false, true));
                applyPassive(player, new MobEffectInstance(MobEffects.JUMP_BOOST, DURATION, 0, true, false, true));
            }
            case "yagami" -> {
                applyPassive(player, new MobEffectInstance(MobEffects.NIGHT_VISION, DURATION, 0, true, false, true));
                applyPassive(player, new MobEffectInstance(MobEffects.HASTE, DURATION, 0, true, false, true));
            }
            case "herobrine" -> {
                applyPassive(player, new MobEffectInstance(MobEffects.NIGHT_VISION, DURATION, 0, true, false, true));
                applyPassive(player, new MobEffectInstance(MobEffects.SLOW_FALLING, DURATION, 0, true, false, true));
            }
            case "dio" -> {
                applyPassive(player, new MobEffectInstance(MobEffects.NIGHT_VISION, DURATION, 0, true, false, true));
                applyPassive(player, new MobEffectInstance(MobEffects.SPEED, DURATION, 0, true, false, true));
            }
            case "saitama" -> {
                applyPassive(player, new MobEffectInstance(MobEffects.STRENGTH, DURATION, 0, true, false, true));
                applyPassive(player, new MobEffectInstance(MobEffects.RESISTANCE, DURATION, 0, true, false, true));
                applyKnockbackResistance(player);
            }
            default -> {
            }
        }
    }

    private static void applyPassive(ServerPlayer player, MobEffectInstance effect) {
        MobEffectInstance current = player.getEffect(effect.getEffect());
        if (current == null || current.isAmbient() && !current.isVisible()) {
            player.addEffect(effect);
        }
    }

    private static void applyKnockbackResistance(ServerPlayer player) {
        AttributeInstance knockback = player.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        if (knockback != null && !knockback.hasModifier(KNOCKBACK_MODIFIER)) {
            knockback.addTransientModifier(new AttributeModifier(KNOCKBACK_MODIFIER, 1.0, AttributeModifier.Operation.ADD_VALUE));
        }
    }

    public static void clearKnockbackResistance(ServerPlayer player) {
        AttributeInstance knockback = player.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        if (knockback != null) {
            knockback.removeModifier(KNOCKBACK_MODIFIER);
        }
    }

    public static void clearPassives(ServerPlayer player) {
        clearKnockbackResistance(player);
        clearIfModApplied(player, MobEffects.RESISTANCE);
        clearIfModApplied(player, MobEffects.SPEED);
        clearIfModApplied(player, MobEffects.NIGHT_VISION);
        clearIfModApplied(player, MobEffects.STRENGTH);
        clearIfModApplied(player, MobEffects.JUMP_BOOST);
        clearIfModApplied(player, MobEffects.HASTE);
        clearIfModApplied(player, MobEffects.SLOW_FALLING);
    }

    private static void clearIfModApplied(ServerPlayer player, Holder<MobEffect> effect) {
        MobEffectInstance instance = player.getEffect(effect);
        if (instance != null && instance.isAmbient() && !instance.isVisible()) {
            player.removeEffect(effect);
        }
    }
}