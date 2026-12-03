package net.blueasclepias.bejeweled.common.recipe;

import net.blueasclepias.bejeweled.common.registry.ModBlocks;
import net.blueasclepias.bejeweled.common.registry.ModRecipes;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Recipe crafted at the Jeweler's Table: a single {@code material} ingredient (an item or a tag) unlocks a whole
 * list of possible {@link Result}s, each requiring a different {@code cost} of that material. Unlike a
 * Stonecutter recipe, which maps one ingredient to exactly one result, every entry in {@link #results()} becomes
 * its own selectable option in the menu; {@link #matches} only tests the material type so the recipe shows up at
 * all, while {@link #isAffordable} additionally checks a specific result's cost, which is what the menu/screen
 * use to gray out options the player can't currently afford.
 */
public class JewelersTableRecipe implements Recipe<Container> {

    /**
     * One selectable output of a {@link JewelersTableRecipe}: the item produced and how much of the recipe's
     * material (its {@code cost}) is required to craft it.
     */
    public record Result(ItemStack stack, int cost) {
    }

    private final ResourceLocation id;
    private final String group;
    private final Ingredient material;
    private final List<Result> results;

    public JewelersTableRecipe(
            ResourceLocation id,
            String group,
            Ingredient material,
            List<Result> results
    ) {
        this.id = id;
        this.group = group;
        this.material = material;
        this.results = results;
    }

    public @NotNull Ingredient material() {
        return material;
    }

    public @NotNull List<Result> results() {
        return results;
    }

    @Override
    public boolean matches(@NotNull Container container, @NotNull Level level) {
        return material.test(container.getItem(0));
    }

    /**
     * Whether the given input stack both matches this recipe's material and has enough of it to afford the given
     * result's cost right now.
     */
    public boolean isAffordable(@NotNull ItemStack input, @NotNull Result result) {
        return material.test(input) && input.getCount() >= result.cost();
    }

    @Override
    public @NotNull ItemStack assemble(@NotNull Container container, @NotNull RegistryAccess registryAccess) {
        return getResultItem(registryAccess).copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    /**
     * Returns the first result as a representative item (e.g. for recipe-book-style lookups). The menu never
     * relies on this: it resolves the actual crafted item from whichever specific {@link Result} the player
     * selected.
     */
    @Override
    public @NotNull ItemStack getResultItem(@NotNull RegistryAccess registryAccess) {
        return results.isEmpty() ? ItemStack.EMPTY : results.get(0).stack();
    }

    @Override
    public @NotNull NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> list = NonNullList.create();
        list.add(material);
        return list;
    }

    @Override
    public @NotNull ResourceLocation getId() {
        return id;
    }

    @Override
    public @NotNull RecipeSerializer<?> getSerializer() {
        return ModRecipes.JEWELERS_TABLE_SERIALIZER.get();
    }

    @Override
    public @NotNull RecipeType<?> getType() {
        return ModRecipes.JEWELERS_TABLE_TYPE.get();
    }

    @Override
    public @NotNull String getGroup() {
        return group;
    }

    @Override
    public @NotNull ItemStack getToastSymbol() {
        return new ItemStack(ModBlocks.JEWELERS_TABLE.get());
    }
}
