package com.larpcraft.larp;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

public class SkillBuffs {

    private record Applied(int amplifier, int duration, int tick) {
    }

    private static final Map<UUID, Map<Holder<MobEffect>, Applied>> APPLIED = new HashMap<>();

    public static void apply(ServerPlayer player, MobEffectInstance effect) {
        if (!player.addEffect(effect)) {
            return;
        }
        MobEffectInstance current = player.getEffect(effect.getEffect());
        if (current == null) {
            return;
        }
        APPLIED.computeIfAbsent(player.getUUID(), id -> new HashMap<>())
                .put(effect.getEffect(), new Applied(current.getAmplifier(), current.getDuration(), PassiveAbilities.currentTick()));
    }

    public static void clear(ServerPlayer player) {
        Map<Holder<MobEffect>, Applied> applied = APPLIED.remove(player.getUUID());
        if (applied == null) {
            return;
        }
        int now = PassiveAbilities.currentTick();
        applied.forEach((effect, record) -> {
            MobEffectInstance current = player.getEffect(effect);
            if (current == null || current.isAmbient() && !current.isVisible()) {
                return;
            }
            int remaining = record.duration() - (now - record.tick());
            if (current.getAmplifier() == record.amplifier() && Math.abs(current.getDuration() - remaining) <= 20) {
                player.removeEffect(effect);
            }
        });
    }

    public static void clear(UUID playerId) {
        APPLIED.remove(playerId);
    }

    public static void remove(ServerPlayer player, Holder<MobEffect> effect) {
        Map<Holder<MobEffect>, Applied> applied = APPLIED.get(player.getUUID());
        if (applied == null) {
            return;
        }
        Applied record = applied.remove(effect);
        if (record == null) {
            return;
        }
        MobEffectInstance current = player.getEffect(effect);
        if (current == null || current.isAmbient() && !current.isVisible()) {
            return;
        }
        int now = PassiveAbilities.currentTick();
        int remaining = record.duration() - (now - record.tick());
        if (current.getAmplifier() == record.amplifier() && Math.abs(current.getDuration() - remaining) <= 20) {
            player.removeEffect(effect);
        }
    }
}
