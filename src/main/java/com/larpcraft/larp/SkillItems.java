package com.larpcraft.larp;

import java.util.List;
import java.util.Map;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class SkillItems {

    private record Def(Item item, String name) {
    }

    private static final Map<String, List<Def>> ITEMS = Map.of(
            "gojo", List.of(
                    new Def(Items.AMETHYST_SHARD, "Blue"),
                    new Def(Items.ENDER_EYE, "Infinity"),
                    new Def(Items.NETHER_STAR, "Hollow Purple")
            ),
            "ayanokoji", List.of(
                    new Def(Items.BOOK, "Observe"),
                    new Def(Items.FERMENTED_SPIDER_EYE, "Manipulate"),
                    new Def(Items.ECHO_SHARD, "White Room")
            ),
            "goku", List.of(
                    new Def(Items.BLAZE_POWDER, "Kamehameha"),
                    new Def(Items.SUGAR, "Kaioken"),
                    new Def(Items.GOLD_INGOT, "Super Saiyan")
            ),
            "yagami", List.of(
                    new Def(Items.PAPER, "Death Note"),
                    new Def(Items.CLOCK, "Shinigami Eyes"),
                    new Def(Items.NETHERITE_INGOT, "Judgment of the New World")
            ),
            "herobrine", List.of(
                    new Def(Items.GHAST_TEAR, "Haunting Gaze"),
                    new Def(Items.PHANTOM_MEMBRANE, "Phantom Step"),
                    new Def(Items.DIAMOND, "Wrath of Herobrine")
            ),
            "dio", List.of(
                    new Def(Items.IRON_NUGGET, "Knife Throw"),
                    new Def(Items.GOLD_NUGGET, "Muda Rush"),
                    new Def(Items.CLOCK, "The World")
            ),
            "saitama", List.of(
                    new Def(Items.IRON_INGOT, "Consecutive Punches"),
                    new Def(Items.BREEZE_ROD, "Ground Slam"),
                    new Def(Items.MACE, "Serious Punch")
            )
    );

    public static int slotOf(String characterId, ItemStack stack) {
        List<Def> defs = ITEMS.get(characterId);
        if (defs == null) {
            return 0;
        }
        for (int i = 0; i < defs.size(); i++) {
            if (matches(defs.get(i), stack)) {
                return i + 1;
            }
        }
        return 0;
    }

    public static boolean isSkillItem(ItemStack stack) {
        for (List<Def> defs : ITEMS.values()) {
            for (Def def : defs) {
                if (matches(def, stack)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static void give(ServerPlayer player, String characterId) {
        List<Def> defs = ITEMS.get(characterId);
        if (defs == null) {
            return;
        }
        for (Def def : defs) {
            ItemStack stack = new ItemStack(def.item());
            stack.set(DataComponents.ITEM_NAME, Component.literal(def.name()));
            boolean added = player.getInventory().add(stack);
            if (!added) {
                player.sendSystemMessage(Component.literal("Inventory full, could not give: " + def.name()));
            }
        }
    }

    public static void removeAll(ServerPlayer player) {
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (isSkillItem(inventory.getItem(i))) {
                inventory.setItem(i, ItemStack.EMPTY);
            }
        }
    }

    private static boolean matches(Def def, ItemStack stack) {
        if (!stack.is(def.item())) {
            return false;
        }
        Component name = stack.get(DataComponents.ITEM_NAME);
        return name != null && name.getString().equals(def.name());
    }
}