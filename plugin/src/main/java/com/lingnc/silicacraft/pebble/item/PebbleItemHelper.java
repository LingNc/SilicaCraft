package com.lingnc.silicacraft.pebble.item;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.CustomModelData;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;

/**
 * Utility methods that encapsulate the rules used to identify and manage Pebble items.
 */
public final class PebbleItemHelper {

    private static final String PEBBLE_MODEL_KEY = "pebble";
    private static final int LEGACY_CUSTOM_MODEL_DATA = 191401;

    private PebbleItemHelper() {
    }

    public static boolean isPebble(ItemStack stack) {
        if (stack == null || stack.getType() != Material.CLAY_BALL) {
            return false;
        }
        CustomModelData component = stack.getData(DataComponentTypes.CUSTOM_MODEL_DATA);
        if (component != null && component.strings().contains(PEBBLE_MODEL_KEY)) {
            return true;
        }

        ItemMeta meta = stack.getItemMeta();
        return meta != null && meta.hasCustomModelData() && meta.getCustomModelData() == LEGACY_CUSTOM_MODEL_DATA;
    }

    public static ItemStack asSinglePebble(ItemStack stack) {
        if (!isPebble(stack)) {
            return null;
        }
        ItemStack single = stack.clone();
        single.setAmount(1);
        return single;
    }

    public static ItemStack createPebbleStack(int amount) {
        int safeAmount = Math.max(1, amount);
        ItemStack stack = new ItemStack(Material.CLAY_BALL, safeAmount);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            Component name = Component.text("石子").decoration(TextDecoration.ITALIC, false);
            meta.displayName(name);
            meta.setItemName("石子");
            stack.setItemMeta(meta);
        }
        stack.setData(DataComponentTypes.CUSTOM_MODEL_DATA, CustomModelData.customModelData().addString(PEBBLE_MODEL_KEY).build());
        stack.setAmount(safeAmount);
        return stack;
    }

    public static ItemStack getItem(Player player, EquipmentSlot slot) {
        PlayerInventory inventory = player.getInventory();
        return slot == EquipmentSlot.OFF_HAND ? inventory.getItemInOffHand() : inventory.getItemInMainHand();
    }

    public static void consumeOne(Player player, EquipmentSlot slot) {
        if (player.getGameMode() == GameMode.CREATIVE) {
            return;
        }

        PlayerInventory inventory = player.getInventory();
        ItemStack current = getItem(player, slot);
        if (current == null) {
            return;
        }

        ItemStack updated = current.clone();
        int newAmount = updated.getAmount() - 1;
        if (newAmount <= 0) {
            updated = null;
        } else {
            updated.setAmount(newAmount);
        }

        if (slot == EquipmentSlot.OFF_HAND) {
            inventory.setItemInOffHand(updated);
        } else {
            inventory.setItemInMainHand(updated);
        }
    }
}
