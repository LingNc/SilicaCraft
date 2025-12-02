package com.lingnc.silicacraft.pebble.listener;

import com.lingnc.silicacraft.pebble.PebbleCraftPlugin;
import com.lingnc.silicacraft.pebble.item.PebbleItemHelper;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PebbleThrowListener implements Listener {

    private final PebbleCraftPlugin plugin;
    private final Map<UUID, Long> lastThrowTimes = new HashMap<>();

    public PebbleThrowListener(PebbleCraftPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onPebbleInteract(PlayerInteractEvent event) {
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        EquipmentSlot hand = event.getHand();
        if (hand == null) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack held = PebbleItemHelper.getItem(player, hand);
        if (!PebbleItemHelper.isPebble(held)) {
            return;
        }

        if (shouldDeferToBlockInteraction(event)) {
            return;
        }

        if (isOnCooldown(player)) {
            event.setCancelled(true);
            player.sendActionBar(Component.text("石子冷却中..."));
            return;
        }

        event.setCancelled(true);
        throwPebble(player, held, hand);
    }

    private void throwPebble(Player player, ItemStack sourceStack, EquipmentSlot slot) {
        PebbleItemHelper.consumeOne(player, slot);

        Snowball snowball = player.launchProjectile(Snowball.class);
        ItemStack displayItem = PebbleItemHelper.asSinglePebble(sourceStack);
        if (displayItem == null) {
            displayItem = PebbleItemHelper.createPebbleStack(1);
        }
        snowball.setItem(displayItem);
        snowball.addScoreboardTag(PebbleCraftPlugin.PROJECTILE_TAG);

        Vector direction = player.getEyeLocation().getDirection().normalize();
        snowball.setVelocity(direction.multiply(plugin.getThrowSpeed()));
        swingHand(player, slot);
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_SNOWBALL_THROW, SoundCategory.PLAYERS, 1.0f, 1.5f);
        markThrow(player);
    }

    private void swingHand(Player player, EquipmentSlot slot) {
        if (slot == EquipmentSlot.OFF_HAND) {
            player.swingOffHand();
        } else {
            player.swingMainHand();
        }
    }

    private boolean shouldDeferToBlockInteraction(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return false;
        }
        Block clicked = event.getClickedBlock();
        if (clicked == null) {
            return false;
        }
        if (event.getPlayer().isSneaking()) {
            return false;
        }
        Material type = clicked.getType();
        return type.isInteractable();
    }

    private boolean isOnCooldown(Player player) {
        double cooldown = plugin.getThrowCooldownSeconds();
        if (cooldown <= 0) {
            return false;
        }
        Long last = lastThrowTimes.get(player.getUniqueId());
        if (last == null) {
            return false;
        }
        long elapsed = System.nanoTime() - last;
        long required = (long) (cooldown * 1_000_000_000L);
        return elapsed < required;
    }

    private void markThrow(Player player) {
        double cooldown = plugin.getThrowCooldownSeconds();
        if (cooldown <= 0) {
            lastThrowTimes.remove(player.getUniqueId());
            return;
        }
        lastThrowTimes.put(player.getUniqueId(), System.nanoTime());
    }
}
