package net.blueasclepias.bejeweled.datagen.provider.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.blueasclepias.bejeweled.common.recipe.JewelersTableRecipe;
import net.blueasclepias.bejeweled.common.registry.ModRecipes;
import net.minecraft.advancements.CriterionTriggerInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Datagen builder for {@link JewelersTableRecipe}s: a single {@code material} ingredient (an item or a tag) paired
 * with a list of selectable results, each with its own {@code cost} (how much of the material it consumes). Unlike
 * most vanilla recipes, Jeweler's Table recipes aren't tied to the recipe book, so {@link #unlockedBy} is a no-op.
 */
public class JewelersTableRecipeBuilder implements RecipeBuilder {

    private record ResultEntry(ItemStack stack, int cost) {
    }

    private final Ingredient material;
    private final List<ResultEntry> results = new ArrayList<>();
    private String group = "";

    private JewelersTableRecipeBuilder(Ingredient material) {
        this.material = material;
    }

    public static JewelersTableRecipeBuilder jewelersTable(Ingredient material) {
        return new JewelersTableRecipeBuilder(material);
    }

    public JewelersTableRecipeBuilder addResult(ItemLike result, int cost) {
        return addResult(result, 1, cost);
    }

    public JewelersTableRecipeBuilder addResult(ItemLike result, int count, int cost) {
        this.results.add(new ResultEntry(new ItemStack(result, count), cost));
        return this;
    }

    @Override
    public JewelersTableRecipeBuilder unlockedBy(String criterionName, CriterionTriggerInstance criterionTrigger) {
        return this;
    }

    @Override
    public JewelersTableRecipeBuilder group(@Nullable String groupName) {
        this.group = groupName == null ? "" : groupName;
        return this;
    }

    @Override
    public @NotNull Item getResult() {
        return results.isEmpty() ? Items.AIR : results.get(0).stack().getItem();
    }

    @Override
    public void save(@NotNull Consumer<FinishedRecipe> consumer, @NotNull ResourceLocation id) {
        if (results.isEmpty()) {
            throw new IllegalStateException("No results for jewelers table recipe " + id);
        }
        consumer.accept(new Result(id, group, material, List.copyOf(results)));
    }

    private record Result(
            ResourceLocation id,
            String group,
            Ingredient material,
            List<ResultEntry> results
    ) implements FinishedRecipe {

        @Override
        public void serializeRecipeData(@NotNull JsonObject json) {
            if (!group.isEmpty()) {
                json.addProperty("group", group);
            }
            json.add("material", material.toJson());
            JsonArray array = new JsonArray();
            for (ResultEntry entry : results) {
                JsonObject object = new JsonObject();
                object.addProperty("result", BuiltInRegistries.ITEM.getKey(entry.stack().getItem()).toString());
                if (entry.stack().getCount() != 1) {
                    object.addProperty("count", entry.stack().getCount());
                }
                object.addProperty("cost", entry.cost());
                array.add(object);
            }
            json.add("results", array);
        }

        @Override
        public @NotNull ResourceLocation getId() {
            return id;
        }

        @Override
        public @NotNull RecipeSerializer<?> getType() {
            return ModRecipes.JEWELERS_TABLE_SERIALIZER.get();
        }

        @Override
        public @Nullable JsonObject serializeAdvancement() {
            return null;
        }

        @Override
        public @Nullable ResourceLocation getAdvancementId() {
            return null;
        }
    }
}
