package net.blueasclepias.bejeweled.common.recipe;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Runtime registry of the Jeweler's Table recipes that were successfully merged for the current datapack state.
 * Populated by {@link JewelersTableRecipeLoader}, which replaces the whole registry on each reload via
 * {@link #setRecipes(Map)} after combining every datapack's contribution to each recipe id according to that
 * file's {@code replace} flag. The menu queries {@link #getRecipesFor} instead of the vanilla
 * {@code RecipeManager}, since the vanilla manager only ever sees the single highest-priority datapack's file for
 * a given id and cannot perform that merge itself.
 */
public final class JewelersTableRecipeRegistry {

    private static Map<ResourceLocation, JewelersTableRecipe> RECIPES = new HashMap<>();

    public static void setRecipes(Map<ResourceLocation, JewelersTableRecipe> recipes) {
        RECIPES = recipes;
    }

    public static Map<ResourceLocation, JewelersTableRecipe> getAll() {
        return RECIPES;
    }

    /**
     * Returns every merged recipe whose material ingredient matches the given input stack, mirroring
     * {@code RecipeManager.getRecipesFor} for this custom recipe type.
     */
    public static List<JewelersTableRecipe> getRecipesFor(ItemStack input) {
        List<JewelersTableRecipe> matching = new ArrayList<>();
        for (JewelersTableRecipe recipe : RECIPES.values()) {
            if (recipe.material().test(input)) {
                matching.add(recipe);
            }
        }
        return matching;
    }
}
