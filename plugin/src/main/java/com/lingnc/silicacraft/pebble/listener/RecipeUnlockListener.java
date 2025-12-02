package com.lingnc.silicacraft.pebble.listener;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerRecipeDiscoverEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;

import java.util.EnumSet;
import java.util.Set;

/**
 * Cancels the vanilla recipe toast spam that fires whenever the Pebble (a clay ball) enters a player's inventory.
 */
public class RecipeUnlockListener implements Listener {

    private static final Set<Material> BLOCKED_RESULTS = EnumSet.of(
            Material.CLAY_BALL,
            Material.BRICK,
            Material.BRICKS,
            Material.BRICK_STAIRS,
            Material.BRICK_SLAB,
            Material.BRICK_WALL,
            Material.FLOWER_POT,
            Material.TERRACOTTA
    );

    @EventHandler
    public void onRecipeDiscover(PlayerRecipeDiscoverEvent event) {
        Recipe recipe = Bukkit.getRecipe(event.getRecipe());
        if (recipe == null) {
            return;
        }
        ItemStack result = recipe.getResult();
        if (result == null) {
            return;
        }
        if (BLOCKED_RESULTS.contains(result.getType())) {
            event.setCancelled(true);
        }
    }
}
