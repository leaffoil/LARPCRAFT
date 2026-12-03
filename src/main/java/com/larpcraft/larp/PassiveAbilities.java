package com.larpcraft.larp;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public class PassiveAbilities {

    private static final int DURATION = 300;
    private static final int REFRESH_INTERVAL = 100;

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
                player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, DURATION, 1, true, false, true));
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, DURATION, 0, true, false, true));
            }
            case "ayanokoji" -> {
                player.addEffect(new MobEffectInstance(MobEffects.SPEED, DURATION, 1, true, false, true));
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, DURATION, 0, true, false, true));
            }
            case "goku" -> {
                player.addEffect(new MobEffectInstance(MobEffects.STRENGTH, DURATION, 0, true, false, true));
                player.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, DURATION, 0, true, false, true));
            }
            case "yagami" -> {
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, DURATION, 0, true, false, true));
                player.addEffect(new MobEffectInstance(MobEffects.HASTE, DURATION, 0, true, false, true));
            }
            case "herobrine" -> {
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, DURATION, 0, true, false, true));
                player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, DURATION, 0, true, false, true));
            }
            default -> {
            }
        }
    }

    public static void clearPassives(ServerPlayer player) {
        player.removeEffect(MobEffects.RESISTANCE);
        player.removeEffect(MobEffects.SPEED);
        player.removeEffect(MobEffects.NIGHT_VISION);
        player.removeEffect(MobEffects.STRENGTH);
        player.removeEffect(MobEffects.JUMP_BOOST);
        player.removeEffect(MobEffects.HASTE);
        player.removeEffect(MobEffects.SLOW_FALLING);
    }
}