package net.blueasclepias.bejeweled.common.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * Reads/writes {@link JewelersTableRecipe}s. JSON shape:
 * <pre>{@code
 * {
 *   "material": {"tag": "forge:ingots/copper"},
 *   "results": [
 *     {"result": "bejeweled:copper_bracelet", "cost": 2},
 *     {"result": "bejeweled:copper_ring", "cost": 1}
 *   ]
 * }
 * }</pre>
 * {@code material} is a plain {@link Ingredient} (a single item or tag), and each {@code results} entry's
 * {@code result} is an item id string (like a Stonecutter recipe's result field) with an optional {@code count}
 * (default 1) for the output stack size.
 * <p>
 * This serializer itself always parses a single file's JSON in isolation and knows nothing about datapacks. The
 * {@code "replace"} boolean some files declare alongside {@code results} (defaulting to {@code true} when absent)
 * is handled earlier, by {@link JewelersTableRecipeLoader}, which merges every datapack's layer for a recipe id
 * into one combined JSON object before calling {@link #fromJson}: {@code "replace": false} appends a layer's
 * {@code results} onto lower-priority layers' entries instead of discarding them, letting datapacks add new
 * jewelry options without redeclaring the whole recipe.
 */
public class JewelersTableRecipeSerializer implements RecipeSerializer<JewelersTableRecipe> {

    @Override
    public @NotNull JewelersTableRecipe fromJson(@NotNull ResourceLocation id, @NotNull JsonObject json) {
        String group = GsonHelper.getAsString(json, "group", "");
        Ingredient material = Ingredient.fromJson(json.get("material"), false);
        List<JewelersTableRecipe.Result> results = readResults(GsonHelper.getAsJsonArray(json, "results"));
        return new JewelersTableRecipe(id, group, material, results);
    }

    @Override
    public JewelersTableRecipe fromNetwork(@NotNull ResourceLocation id, @NotNull FriendlyByteBuf buf) {
        String group = buf.readUtf();
        Ingredient material = Ingredient.fromNetwork(buf);
        int size = buf.readVarInt();
        List<JewelersTableRecipe.Result> results = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            results.add(new JewelersTableRecipe.Result(buf.readItem(), buf.readVarInt()));
        }
        return new JewelersTableRecipe(id, group, material, results);
    }

    @Override
    public void toNetwork(@NotNull FriendlyByteBuf buf, @NotNull JewelersTableRecipe recipe) {
        buf.writeUtf(recipe.getGroup());
        recipe.material().toNetwork(buf);
        buf.writeVarInt(recipe.results().size());
        for (JewelersTableRecipe.Result result : recipe.results()) {
            buf.writeItem(result.stack());
            buf.writeVarInt(result.cost());
        }
    }

    private static List<JewelersTableRecipe.Result> readResults(JsonArray array) {
        List<JewelersTableRecipe.Result> results = new ArrayList<>(array.size());
        for (int i = 0; i < array.size(); i++) {
            JsonObject entry = GsonHelper.convertToJsonObject(array.get(i), "results[" + i + "]");
            ResourceLocation itemId = ResourceLocation.parse(GsonHelper.getAsString(entry, "result"));
            Item item = BuiltInRegistries.ITEM.getOptional(itemId)
                    .orElseThrow(() -> new IllegalArgumentException("Unknown item '" + itemId + "'"));
            int count = GsonHelper.getAsInt(entry, "count", 1);
            int cost = GsonHelper.getAsInt(entry, "cost");
            results.add(new JewelersTableRecipe.Result(new ItemStack(item, count), cost));
        }
        return results;
    }
}
