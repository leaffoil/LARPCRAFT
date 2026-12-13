package com.larpcraft.larp;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;

public class ComboHits {

    private static final List<Combo> COMBOS = new ArrayList<>();

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> tick());
    }

    public static void start(ServerPlayer player, LivingEntity target, int hits, int interval, float damage, SoundEvent sound, float pitch) {
        Combo combo = new Combo(player, target, hits, interval, damage, sound, pitch);
        COMBOS.add(combo);
        combo.hit();
    }

    public static void cancel(UUID playerId) {
        COMBOS.removeIf(combo -> combo.player.getUUID().equals(playerId));
    }

    private static void tick() {
        for (int i = COMBOS.size() - 1; i >= 0; i--) {
            if (!COMBOS.get(i).tick()) {
                COMBOS.remove(i);
            }
        }
    }

    private static final class Combo {

        private final ServerPlayer player;
        private final LivingEntity target;
        private final int interval;
        private final float damage;
        private final SoundEvent sound;
        private final float pitch;
        private int remaining;
        private int delay;

        private Combo(ServerPlayer player, LivingEntity target, int hits, int interval, float damage, SoundEvent sound, float pitch) {
            this.player = player;
            this.target = target;
            this.remaining = hits;
            this.interval = interval;
            this.damage = damage;
            this.sound = sound;
            this.pitch = pitch;
        }

        private boolean tick() {
            if (player.hasDisconnected() || player.isRemoved() || target.isRemoved() || !target.isAlive()) {
                return false;
            }
            if (--delay > 0) {
                return true;
            }
            hit();
            return remaining > 0;
        }

        private void hit() {
            target.damageCooldownTime = 0;
            target.hurtServer(player.level(), player.damageSources().playerAttack(player), damage);
            player.level().playSound(null, target.blockPosition(), sound, SoundSource.PLAYERS, 1.0f, pitch);
            remaining--;
            delay = interval;
        }
    }
}
