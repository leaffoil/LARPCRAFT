package com.larpcraft.larp;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class ActiveAbilities {

    private static final int TICKS_PER_SECOND = 20;
    private static final int COOLDOWN_SKILL_1 = 400;
    private static final int COOLDOWN_SKILL_2 = 600;
    private static final int COOLDOWN_ULTIMATE = 2400;

    private static final Map<String, Integer> LAST_USED = new HashMap<>();
    private static final List<ArrowRemoval> ARROWS = new ArrayList<>();

    public static void register() {
        UseItemCallback.EVENT.register((player, level, hand) -> {
            if (!(player instanceof ServerPlayer serverPlayer) || serverPlayer.isSpectator()) {
                return InteractionResult.PASS;
            }

            if (TimeStop.isFrozen(serverPlayer.getUUID())) {
                return InteractionResult.FAIL;
            }

            Optional<String> chosen = PlayerCharacters.get(serverPlayer.getUUID());
            if (chosen.isEmpty()) {
                return InteractionResult.PASS;
            }
            String characterId = chosen.get();

            ItemStack stack = serverPlayer.getItemInHand(hand);
            int slot = SkillItems.slotOf(characterId, stack);
            if (slot == 0) {
                return InteractionResult.PASS;
            }

            String key = serverPlayer.getUUID() + ":" + characterId + ":" + slot;
            int cooldown = cooldownTicks(slot);
            int now = PassiveAbilities.currentTick();
            Integer last = LAST_USED.get(key);
            if (last != null && now - last < cooldown) {
                int secondsLeft = (cooldown - (now - last)) / TICKS_PER_SECOND + 1;
                serverPlayer.sendSystemMessage(Component.literal("Skill on cooldown: " + secondsLeft + "s"));
                sound(level, serverPlayer, SoundEvents.DISPENSER_FAIL, 1.0f, 1.0f);
                return InteractionResult.FAIL;
            }

            boolean used = activate(serverPlayer, level, characterId, slot);
            if (!used) {
                return InteractionResult.FAIL;
            }

            LAST_USED.put(key, now);
            return InteractionResult.SUCCESS;
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> tickArrows());

        ServerPlayConnectionEvents.DISCONNECT.register((listener, server) -> {
            TimeStop.forget(listener.player);
            ComboHits.cancel(listener.player.getUUID());
            clearCooldowns(listener.player.getUUID());
            SkillBuffs.clear(listener.player.getUUID());
            PassiveAbilities.clearKnockbackResistance(listener.player);
        });
    }

    public static void clearCooldowns(UUID playerId) {
        String prefix = playerId + ":";
        LAST_USED.keySet().removeIf(key -> key.startsWith(prefix));
    }

    private static void tickArrows() {
        for (int i = ARROWS.size() - 1; i >= 0; i--) {
            ArrowRemoval removal = ARROWS.get(i);
            if (removal.arrow.isRemoved() || --removal.ticks <= 0) {
                removal.arrow.discard();
                ARROWS.remove(i);
            }
        }
    }

    private static final class ArrowRemoval {

        private final Arrow arrow;
        private int ticks;

        private ArrowRemoval(Arrow arrow, int ticks) {
            this.arrow = arrow;
            this.ticks = ticks;
        }
    }

    static int cooldownTicks(int slot) {
        return switch (slot) {
            case 1 -> COOLDOWN_SKILL_1;
            case 2 -> COOLDOWN_SKILL_2;
            default -> COOLDOWN_ULTIMATE;
        };
    }

    static String formatCooldown(int ticks) {
        return ticks / TICKS_PER_SECOND + "s";
    }

    private static boolean activate(ServerPlayer player, Level level, String characterId, int slot) {
        return switch (characterId) {
            case "gojo" -> gojo(player, level, slot);
            case "ayanokoji" -> ayanokoji(player, level, slot);
            case "goku" -> goku(player, level, slot);
            case "yagami" -> yagami(player, level, slot);
            case "herobrine" -> herobrine(player, level, slot);
            case "dio" -> dio(player, level, slot);
            case "saitama" -> saitama(player, level, slot);
            default -> false;
        };
    }

    private static boolean gojo(ServerPlayer player, Level level, int slot) {
        switch (slot) {
            case 1 -> {
                List<LivingEntity> targets = nearbyHostile(player, level, 8);
                if (!hasTargets(player, targets)) {
                    return false;
                }
                for (LivingEntity target : targets) {
                    target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 100, 3, false, true, true));
                    target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0, false, false, true));
                }
                sound(level, player, SoundEvents.AMETHYST_BLOCK_RESONATE, 1.0f, 0.7f);
                say(player, "Cursed Technique Lapse: Blue!");
            }
            case 2 -> {
                SkillBuffs.apply(player, new MobEffectInstance(MobEffects.RESISTANCE, 100, 4, false, true, true));
                sound(level, player, SoundEvents.BEACON_ACTIVATE, 1.0f, 1.5f);
                say(player, "Infinity!");
            }
            case 3 -> {
                List<LivingEntity> targets = nearbyHostile(player, level, 10);
                if (!hasTargets(player, targets)) {
                    return false;
                }
                for (LivingEntity target : targets) {
                    target.hurtServer(player.level(), target.damageSources().magic(), 24.0f);
                    target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 1, false, true, true));
                }
                sound(level, player, SoundEvents.WARDEN_SONIC_BOOM, 1.0f, 1.0f);
                say(player, "Hollow Purple!");
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    private static boolean ayanokoji(ServerPlayer player, Level level, int slot) {
        switch (slot) {
            case 1 -> {
                SkillBuffs.apply(player, new MobEffectInstance(MobEffects.INVISIBILITY, 200, 0, false, false, true));
                SkillBuffs.apply(player, new MobEffectInstance(MobEffects.SPEED, 200, 2, false, true, true));
                sound(level, player, SoundEvents.ENDERMAN_TELEPORT, 1.0f, 1.2f);
                say(player, "Observe...");
            }
            case 2 -> {
                List<LivingEntity> targets = nearbyHostile(player, level, 8);
                if (!hasTargets(player, targets)) {
                    return false;
                }
                for (LivingEntity target : targets) {
                    target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 1, false, true, true));
                    target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 200, 1, false, true, true));
                }
                sound(level, player, SoundEvents.EVOKER_CAST_SPELL, 1.0f, 0.9f);
                say(player, "Everything is going as planned.");
            }
            case 3 -> {
                for (LivingEntity target : nearbyHostile(player, level, 12)) {
                    target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 200, 0, false, true, true));
                    target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 200, 2, false, true, true));
                }
                SkillBuffs.apply(player, new MobEffectInstance(MobEffects.STRENGTH, 300, 1, false, true, true));
                SkillBuffs.apply(player, new MobEffectInstance(MobEffects.SPEED, 300, 3, false, true, true));
                SkillBuffs.apply(player, new MobEffectInstance(MobEffects.RESISTANCE, 300, 0, false, true, true));
                sound(level, player, SoundEvents.END_PORTAL_SPAWN, 1.0f, 1.0f);
                say(player, "Welcome to the White Room.");
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    private static boolean goku(ServerPlayer player, Level level, int slot) {
        switch (slot) {
            case 1 -> {
                List<LivingEntity> targets = nearbyHostile(player, level, 10);
                if (!hasTargets(player, targets)) {
                    return false;
                }
                for (LivingEntity target : targets) {
                    target.hurtServer(player.level(), target.damageSources().magic(), 12.0f);
                    target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1, false, true, true));
                }
                sound(level, player, SoundEvents.BLAZE_SHOOT, 1.0f, 0.6f);
                say(player, "Kame... hame... HA!");
            }
            case 2 -> {
                SkillBuffs.apply(player, new MobEffectInstance(MobEffects.STRENGTH, 200, 1, false, true, true));
                SkillBuffs.apply(player, new MobEffectInstance(MobEffects.SPEED, 200, 2, false, true, true));
                SkillBuffs.apply(player, new MobEffectInstance(MobEffects.HUNGER, 300, 2, false, true, true));
                sound(level, player, SoundEvents.FIRECHARGE_USE, 1.0f, 0.8f);
                say(player, "Kaioken!");
            }
            case 3 -> {
                SkillBuffs.apply(player, new MobEffectInstance(MobEffects.STRENGTH, 600, 2, false, true, true));
                SkillBuffs.apply(player, new MobEffectInstance(MobEffects.SPEED, 600, 2, false, true, true));
                SkillBuffs.apply(player, new MobEffectInstance(MobEffects.RESISTANCE, 600, 1, false, true, true));
                SkillBuffs.apply(player, new MobEffectInstance(MobEffects.REGENERATION, 600, 0, false, true, true));
                SkillBuffs.apply(player, new MobEffectInstance(MobEffects.JUMP_BOOST, 600, 1, false, true, true));
                SkillBuffs.apply(player, new MobEffectInstance(MobEffects.GLOWING, 600, 0, false, false, true));
                sound(level, player, SoundEvents.LIGHTNING_BOLT_THUNDER, 1.0f, 1.0f);
                say(player, "Super Saiyan!");
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    private static boolean yagami(ServerPlayer player, Level level, int slot) {
        switch (slot) {
            case 1 -> {
                LivingEntity target = nearestHostile(player, level, 15);
                if (target == null) {
                    say(player, "No targets in range");
                    return false;
                }
                target.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 2, false, true, true));
                sound(level, player, SoundEvents.BOOK_PAGE_TURN, 1.0f, 0.8f);
                say(player, "A name is written in the Death Note.");
            }
            case 2 -> {
                List<LivingEntity> targets = nearbyAll(player, level, 24);
                if (!hasTargets(player, targets)) {
                    return false;
                }
                for (LivingEntity target : targets) {
                    target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 300, 0, false, false, true));
                }
                sound(level, player, SoundEvents.BEACON_POWER_SELECT, 1.0f, 1.4f);
                say(player, "Shinigami Eyes.");
            }
            case 3 -> {
                for (LivingEntity target : nearbyHostile(player, level, 20)) {
                    target.addEffect(new MobEffectInstance(MobEffects.WITHER, 200, 1, false, true, true));
                    target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 1, false, true, true));
                    target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 200, 1, false, true, true));
                }
                SkillBuffs.apply(player, new MobEffectInstance(MobEffects.RESISTANCE, 200, 1, false, true, true));
                sound(level, player, SoundEvents.WITHER_AMBIENT, 1.0f, 0.8f);
                say(player, "I am the god of the new world.");
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    private static boolean herobrine(ServerPlayer player, Level level, int slot) {
        switch (slot) {
            case 1 -> {
                List<LivingEntity> targets = nearbyHostile(player, level, 12);
                if (!hasTargets(player, targets)) {
                    return false;
                }
                for (LivingEntity target : targets) {
                    target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 160, 0, false, true, true));
                    target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 160, 1, false, true, true));
                }
                sound(level, player, SoundEvents.ENDERMAN_STARE, 1.0f, 0.6f);
                say(player, "...");
            }
            case 2 -> {
                SkillBuffs.apply(player, new MobEffectInstance(MobEffects.INVISIBILITY, 160, 0, false, false, true));
                SkillBuffs.apply(player, new MobEffectInstance(MobEffects.SPEED, 160, 1, false, true, true));
                SkillBuffs.apply(player, new MobEffectInstance(MobEffects.SLOW_FALLING, 160, 0, false, true, true));
                sound(level, player, SoundEvents.PHANTOM_AMBIENT, 1.0f, 0.5f);
                say(player, "You vanish into the dark.");
            }
            case 3 -> {
                for (LivingEntity target : nearbyHostile(player, level, 16)) {
                    target.addEffect(new MobEffectInstance(MobEffects.WITHER, 120, 2, false, true, true));
                    target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 160, 1, false, true, true));
                    target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 160, 1, false, true, true));
                }
                SkillBuffs.apply(player, new MobEffectInstance(MobEffects.STRENGTH, 240, 1, false, true, true));
                SkillBuffs.apply(player, new MobEffectInstance(MobEffects.RESISTANCE, 240, 0, false, true, true));
                sound(level, player, SoundEvents.LIGHTNING_BOLT_THUNDER, 1.0f, 0.5f);
                say(player, "Herobrine is watching.");
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    private static boolean dio(ServerPlayer player, Level level, int slot) {
        switch (slot) {
            case 1 -> {
                ServerLevel serverLevel = player.level();
                Vec3 look = player.getLookAngle();
                for (int i = 0; i < 5; i++) {
                    Arrow arrow = new Arrow(serverLevel, player, new ItemStack(Items.ARROW), new ItemStack(Items.BOW));
                    arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
                    arrow.setBaseDamage(4.0);
                    arrow.setCritArrow(true);
                    arrow.shoot(look.x, look.y, look.z, 2.0f, 1.0f);
                    serverLevel.addFreshEntity(arrow);
                    ARROWS.add(new ArrowRemoval(arrow, 40));
                }
                sound(level, player, SoundEvents.ARROW_SHOOT, 1.0f, 1.2f);
                say(player, "Knife Throw!");
            }
            case 2 -> {
                LivingEntity target = nearestInFront(player, level, 4.0, 0.5);
                if (target == null) {
                    say(player, "No targets in front");
                    return false;
                }
                ComboHits.start(player, target, 8, 5, 2.0f, SoundEvents.PLAYER_ATTACK_STRONG, 1.0f);
                sound(level, player, SoundEvents.PLAYER_ATTACK_SWEEP, 1.0f, 1.0f);
                say(player, "MUDA MUDA MUDA!");
            }
            case 3 -> {
                TimeStop.start(player);
                sound(level, player, SoundEvents.BEACON_DEACTIVATE, 1.0f, 0.6f);
                say(player, "The World!");
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    private static boolean saitama(ServerPlayer player, Level level, int slot) {
        switch (slot) {
            case 1 -> {
                LivingEntity target = nearestInFront(player, level, 4.0, 0.5);
                if (target == null) {
                    say(player, "No targets in front");
                    return false;
                }
                ComboHits.start(player, target, 8, 4, 2.5f, SoundEvents.PLAYER_ATTACK_STRONG, 1.2f);
                sound(level, player, SoundEvents.PLAYER_ATTACK_SWEEP, 1.0f, 1.2f);
                say(player, "Consecutive Punches!");
            }
            case 2 -> {
                List<LivingEntity> targets = nearbyLiving(player, level, 6.0);
                if (!hasTargets(player, targets)) {
                    return false;
                }
                for (LivingEntity target : targets) {
                    target.hurtServer(player.level(), player.damageSources().playerAttack(player), 8.0f);
                    Vec3 push = target.position().subtract(player.position());
                    if (push.lengthSqr() > 1.0E-4) {
                        Vec3 horizontal = push.normalize().scale(1.2);
                        target.push(horizontal.x, 0.6, horizontal.z);
                    }
                }
                ServerLevel serverLevel = player.level();
                serverLevel.sendParticles(ParticleTypes.EXPLOSION, player.getX(), player.getY(), player.getZ(), 4, 1.5, 0.2, 1.5, 0.0);
                serverLevel.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY(), player.getZ(), 40, 2.5, 0.4, 2.5, 0.05);
                sound(level, player, SoundEvents.DRAGON_FIREBALL_EXPLODE, 1.0f, 0.8f);
                say(player, "Ground Slam!");
            }
            case 3 -> {
                List<LivingEntity> targets = lineTargets(player, level, 20.0, 3.0);
                if (!hasTargets(player, targets)) {
                    return false;
                }
                LivingEntity primary = null;
                double bestDistance = Double.MAX_VALUE;
                for (LivingEntity target : targets) {
                    double distance = player.distanceToSqr(target);
                    if (distance < bestDistance) {
                        bestDistance = distance;
                        primary = target;
                    }
                }
                Vec3 look = player.getLookAngle().normalize();
                for (LivingEntity target : targets) {
                    float damage = target == primary ? 30.0f : 20.0f;
                    target.damageCooldownTime = 0;
                    target.hurtServer(player.level(), player.damageSources().playerAttack(player), damage);
                    target.push(look.x * 3.0, 1.2, look.z * 3.0);
                }
                Vec3 origin = player.position();
                ServerLevel serverLevel = player.level();
                serverLevel.sendParticles(ParticleTypes.EXPLOSION_EMITTER, origin.x, origin.y + 1.0, origin.z, 1, 0.0, 0.0, 0.0, 0.0);
                for (int i = 1; i <= 10; i++) {
                    Vec3 point = origin.add(look.scale(i * 2.0));
                    serverLevel.sendParticles(ParticleTypes.EXPLOSION_EMITTER, point.x, point.y + 1.0, point.z, 1, 0.0, 0.0, 0.0, 0.0);
                    serverLevel.sendParticles(ParticleTypes.CRIT, point.x, point.y + 1.0, point.z, 20, 1.0, 1.0, 1.0, 0.3);
                }
                sound(level, player, SoundEvents.LIGHTNING_BOLT_THUNDER, 1.0f, 1.0f);
                say(player, "Serious Punch!");
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    private static boolean hasTargets(ServerPlayer player, List<LivingEntity> targets) {
        if (targets.isEmpty()) {
            say(player, "No targets in range");
            return false;
        }
        return true;
    }

    private static List<LivingEntity> nearbyHostile(ServerPlayer player, Level level, double radius) {
        double radiusSqr = radius * radius;
        return level.getEntitiesOfClass(
                LivingEntity.class,
                player.getBoundingBox().inflate(radius),
                entity -> entity != player && entity instanceof Enemy && player.distanceToSqr(entity) <= radiusSqr
        );
    }

    private static List<LivingEntity> nearbyAll(ServerPlayer player, Level level, double radius) {
        double radiusSqr = radius * radius;
        return level.getEntitiesOfClass(
                LivingEntity.class,
                player.getBoundingBox().inflate(radius),
                entity -> entity != player && player.distanceToSqr(entity) <= radiusSqr
        );
    }

    private static List<LivingEntity> nearbyLiving(ServerPlayer player, Level level, double radius) {
        double radiusSqr = radius * radius;
        return level.getEntitiesOfClass(
                LivingEntity.class,
                player.getBoundingBox().inflate(radius),
                entity -> entity != player
                        && entity.isAlive()
                        && !(entity instanceof Player other && other.isSpectator())
                        && player.distanceToSqr(entity) <= radiusSqr
        );
    }

    private static LivingEntity nearestInFront(ServerPlayer player, Level level, double radius, double minDot) {
        Vec3 look = player.getLookAngle();
        LivingEntity best = null;
        double bestDistance = Double.MAX_VALUE;
        for (LivingEntity entity : nearbyLiving(player, level, radius)) {
            Vec3 offset = entity.position().subtract(player.position());
            if (offset.lengthSqr() < 1.0E-4 || offset.normalize().dot(look) < minDot) {
                continue;
            }
            double distance = player.distanceToSqr(entity);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = entity;
            }
        }
        return best;
    }

    private static List<LivingEntity> lineTargets(ServerPlayer player, Level level, double length, double halfWidth) {
        Vec3 look = player.getLookAngle().normalize();
        Vec3 origin = player.position();
        List<LivingEntity> targets = new ArrayList<>();
        for (LivingEntity entity : nearbyLiving(player, level, length)) {
            Vec3 offset = entity.position().subtract(origin);
            double along = offset.dot(look);
            if (along <= 0.0 || along > length) {
                continue;
            }
            Vec3 perpendicular = offset.subtract(look.scale(along));
            if (perpendicular.length() <= halfWidth) {
                targets.add(entity);
            }
        }
        return targets;
    }

    private static LivingEntity nearestHostile(ServerPlayer player, Level level, double radius) {
        LivingEntity best = null;
        double bestDistance = Double.MAX_VALUE;
        for (LivingEntity entity : nearbyHostile(player, level, radius)) {
            double distance = player.distanceToSqr(entity);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = entity;
            }
        }
        return best;
    }

    private static void sound(Level level, ServerPlayer player, SoundEvent sound, float volume, float pitch) {
        level.playSound(null, player.blockPosition(), sound, SoundSource.PLAYERS, volume, pitch);
    }

    private static void say(ServerPlayer player, String text) {
        player.sendSystemMessage(Component.literal(text));
    }

    public static String describe(String characterId) {
        return switch (characterId) {
            case "gojo" -> "Passive: Six Eyes (always on)\n"
                    + "Skill 1 (Amethyst Shard): Blue\n"
                    + "Skill 2 (Ender Eye): Infinity\n"
                    + "Ultimate (Nether Star): Hollow Purple";
            case "ayanokoji" -> "Passive: Observer (always on)\n"
                    + "Skill 1 (Book): Observe\n"
                    + "Skill 2 (Fermented Spider Eye): Manipulate\n"
                    + "Ultimate (Echo Shard): White Room";
            case "goku" -> "Passive: Saiyan Blood (always on)\n"
                    + "Skill 1 (Blaze Powder): Kamehameha\n"
                    + "Skill 2 (Sugar): Kaioken\n"
                    + "Ultimate (Gold Ingot): Super Saiyan";
            case "yagami" -> "Passive: Kira's Intellect (always on)\n"
                    + "Skill 1 (Paper): Death Note\n"
                    + "Skill 2 (Clock): Shinigami Eyes\n"
                    + "Ultimate (Netherite Ingot): Judgment of the New World";
            case "herobrine" -> "Passive: Phantom Presence (always on)\n"
                    + "Skill 1 (Ghast Tear): Haunting Gaze\n"
                    + "Skill 2 (Phantom Membrane): Phantom Step\n"
                    + "Ultimate (Diamond): Wrath of Herobrine";
            case "dio" -> "Passive: Vampiric Agility (always on)\n"
                    + "Skill 1 (Iron Nugget): Knife Throw\n"
                    + "Skill 2 (Gold Nugget): Muda Rush\n"
                    + "Ultimate (Clock): The World";
            case "saitama" -> "Passive: One Punch Physiology (always on)\n"
                    + "Skill 1 (Iron Ingot): Consecutive Punches\n"
                    + "Skill 2 (Breeze Rod): Ground Slam\n"
                    + "Ultimate (Mace): Serious Punch";
            default -> "";
        };
    }
}