package com.lingnc.silicacraft.pebble.recipe;

import com.lingnc.silicacraft.pebble.item.PebbleItemHelper;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Handles registration and cleanup of the custom Pebble crafting recipes that previously lived in the datapack.
 */
public final class PebbleRecipeRegistrar {

    private final JavaPlugin plugin;
    private final Set<NamespacedKey> registeredKeys = new LinkedHashSet<>();

    public PebbleRecipeRegistrar(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void registerRecipes() {
        registerRecipe(buildPebbleFromCobblestone());
        registerRecipe(buildCobblestoneFromPebbles());
        registerRecipe(buildGravelFromFlintAndPebbles());
        registerRecipe(buildSandFromGravelAndQuartz());
    }

    public void unregisterRecipes() {
        var server = plugin.getServer();
        for (NamespacedKey key : registeredKeys) {
            server.removeRecipe(key);
        }
        registeredKeys.clear();
    }

    private void registerRecipe(ShapelessRecipe recipe) {
        plugin.getServer().removeRecipe(recipe.getKey());
        plugin.getServer().addRecipe(recipe);
        registeredKeys.add(recipe.getKey());
    }

    private ShapelessRecipe buildPebbleFromCobblestone() {
        NamespacedKey key = new NamespacedKey(plugin, "pebble_from_cobblestone");
        ShapelessRecipe recipe = new ShapelessRecipe(key, PebbleItemHelper.createPebbleStack(4));
        recipe.addIngredient(Material.COBBLESTONE);
        return recipe;
    }

    private ShapelessRecipe buildCobblestoneFromPebbles() {
        NamespacedKey key = new NamespacedKey(plugin, "cobblestone_from_pebble");
        ShapelessRecipe recipe = new ShapelessRecipe(key, new ItemStack(Material.COBBLESTONE));
        RecipeChoice pebble = pebbleChoice();
        for (int i = 0; i < 4; i++) {
            recipe.addIngredient(pebble);
        }
        return recipe;
    }

    private ShapelessRecipe buildGravelFromFlintAndPebbles() {
        NamespacedKey key = new NamespacedKey(plugin, "gravel_from_flint_and_pebble");
        ShapelessRecipe recipe = new ShapelessRecipe(key, new ItemStack(Material.GRAVEL, 2));
        recipe.addIngredient(Material.FLINT);
        recipe.addIngredient(Material.FLINT);
        RecipeChoice pebble = pebbleChoice();
        recipe.addIngredient(pebble);
        recipe.addIngredient(pebble);
        return recipe;
    }

    private ShapelessRecipe buildSandFromGravelAndQuartz() {
        NamespacedKey key = new NamespacedKey(plugin, "sand_from_gravel_and_quartz");
        ShapelessRecipe recipe = new ShapelessRecipe(key, new ItemStack(Material.SAND, 4));
        recipe.addIngredient(Material.GRAVEL);
        recipe.addIngredient(Material.GRAVEL);
        recipe.addIngredient(Material.QUARTZ);
        recipe.addIngredient(Material.QUARTZ);
        return recipe;
    }

    private RecipeChoice pebbleChoice() {
        return new RecipeChoice.ExactChoice(PebbleItemHelper.createPebbleStack(1));
    }
}
