package com.larpcraft.larp;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class TimeStop {

    private static final int DURATION = 100;
    private static final double RADIUS = 12.0;
    private static final int SLOWNESS_AMPLIFIER = 6;
    private static final int MINING_FATIGUE_AMPLIFIER = 4;
    private static final String AI_TAG = "larpcraft_frozen_ai";
    private static final String NO_AI_TAG = "larpcraft_frozen_noai";
    private static final Identifier JUMP_MODIFIER = LARPCRAFT.id("time_stop_jump");

    private static final List<Mob> MOBS = new ArrayList<>();
    private static final Map<UUID, Anchor> PLAYERS = new HashMap<>();

    private static UUID owner;
    private static int remaining;

    private record Anchor(Vec3 position, float yaw, float pitch) {
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(TimeStop::tick);
        ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
            if (entity instanceof Mob mob) {
                restoreMob(mob);
            }
        });
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> block(player));
        AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) -> block(player));
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> block(player));
        UseEntityCallback.EVENT.register((player, level, hand, entity, hit) -> block(player));
    }

    public static boolean isFrozen(UUID playerId) {
        return PLAYERS.containsKey(playerId);
    }

    public static void start(ServerPlayer player) {
        stop(player.level().getServer());
        owner = player.getUUID();
        remaining = DURATION;
        freeze(player, player.level());
    }

    public static void stopIfOwner(ServerPlayer player) {
        if (owner != null && owner.equals(player.getUUID())) {
            stop(player.level().getServer());
        }
    }

    public static void forget(ServerPlayer player) {
        if (owner != null && owner.equals(player.getUUID())) {
            stop(player.level().getServer());
            return;
        }
        releasePlayer(player, false);
    }

    private static InteractionResult block(Player player) {
        return player instanceof ServerPlayer serverPlayer && isFrozen(serverPlayer.getUUID())
                ? InteractionResult.FAIL
                : InteractionResult.PASS;
    }

    private static void tick(MinecraftServer server) {
        if (owner == null) {
            return;
        }
        if (--remaining > 0) {
            return;
        }
        stop(server);
    }

    private static void stop(MinecraftServer server) {
        if (owner == null) {
            return;
        }
        for (Mob mob : MOBS) {
            if (!mob.isRemoved()) {
                restoreMob(mob);
            }
        }
        MOBS.clear();
        for (UUID playerId : new ArrayList<>(PLAYERS.keySet())) {
            ServerPlayer player = server.getPlayerList().getPlayer(playerId);
            if (player != null) {
                releasePlayer(player, true);
            }
        }
        PLAYERS.clear();
        owner = null;
        remaining = 0;
    }

    private static void freeze(ServerPlayer player, ServerLevel level) {
        double radiusSqr = RADIUS * RADIUS;
        for (LivingEntity entity : level.getEntitiesOfClass(
                LivingEntity.class,
                player.getBoundingBox().inflate(RADIUS),
                entity -> entity != player
                        && entity.isAlive()
                        && !(entity instanceof Player other && other.isSpectator())
                        && player.distanceToSqr(entity) <= radiusSqr)) {
            if (entity instanceof Mob mob) {
                freezeMob(mob);
            } else if (entity instanceof ServerPlayer target) {
                freezePlayer(target);
            }
        }
    }

    private static void freezeMob(Mob mob) {
        mob.addTag(mob.isNoAi() ? NO_AI_TAG : AI_TAG);
        mob.setNoAi(true);
        mob.setDeltaMovement(Vec3.ZERO);
        MOBS.add(mob);
    }

    private static void freezePlayer(ServerPlayer player) {
        PLAYERS.put(player.getUUID(), new Anchor(player.position(), player.getYRot(), player.getXRot()));
        SkillBuffs.apply(player, new MobEffectInstance(MobEffects.SLOWNESS, DURATION, SLOWNESS_AMPLIFIER, false, true, true));
        SkillBuffs.apply(player, new MobEffectInstance(MobEffects.MINING_FATIGUE, DURATION, MINING_FATIGUE_AMPLIFIER, false, true, true));
        AttributeInstance jump = player.getAttribute(Attributes.JUMP_STRENGTH);
        if (jump != null && !jump.hasModifier(JUMP_MODIFIER)) {
            jump.addTransientModifier(new AttributeModifier(JUMP_MODIFIER, -1.0, AttributeModifier.Operation.ADD_VALUE));
        }
    }

    private static void releasePlayer(ServerPlayer player, boolean teleport) {
        Anchor anchor = PLAYERS.remove(player.getUUID());
        if (anchor == null) {
            return;
        }
        SkillBuffs.remove(player, MobEffects.SLOWNESS);
        SkillBuffs.remove(player, MobEffects.MINING_FATIGUE);
        AttributeInstance jump = player.getAttribute(Attributes.JUMP_STRENGTH);
        if (jump != null) {
            jump.removeModifier(JUMP_MODIFIER);
        }
        if (teleport && !player.hasDisconnected() && player.connection != null) {
            player.connection.teleport(
                    anchor.position().x,
                    anchor.position().y,
                    anchor.position().z,
                    anchor.yaw(),
                    anchor.pitch());
        }
    }

    private static void restoreMob(Mob mob) {
        boolean wasNoAi;
        if (mob.entityTags().contains(NO_AI_TAG)) {
            wasNoAi = true;
        } else if (mob.entityTags().contains(AI_TAG)) {
            wasNoAi = false;
        } else {
            return;
        }
        mob.setNoAi(wasNoAi);
        mob.removeTag(NO_AI_TAG);
        mob.removeTag(AI_TAG);
    }
}
