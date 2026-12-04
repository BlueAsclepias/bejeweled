package net.blueasclepias.bejeweled.common.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.blueasclepias.bejeweled.common.registry.ModRecipes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import org.jetbrains.annotations.NotNull;

import java.io.Reader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static net.blueasclepias.bejeweled.Bejeweled.LOGGER;

/**
 * Datapack reload listener for Jeweler's Table recipes. Vanilla's {@code RecipeManager} only ever reads the
 * single highest-priority datapack's file for a given recipe id, so a datapack wanting to add new jewelry
 * options to, say, {@code bejeweled:jewelers_table/copper} would otherwise have to copy the mod's entire file.
 * This listener instead reads every datapack's layer for each {@code recipes/jewelers_table/<id>.json} (lowest
 * to highest priority, same order as vanilla tag files) and merges their {@code results} lists: a layer with
 * {@code "replace": false} appends its entries onto whatever earlier layers already contributed, while
 * {@code "replace": true} (the default when the key is absent) discards everything accumulated so far, exactly
 * like a tag file. The final merged JSON per id is handed to the normal {@link JewelersTableRecipeSerializer} to
 * build the actual recipe, and the result is published through {@link JewelersTableRecipeRegistry}.
 */
public class JewelersTableRecipeLoader extends SimplePreparableReloadListener<Map<ResourceLocation, JewelersTableRecipe>> {

    private static final String DIRECTORY = "recipes/jewelers_table";

    @Override
    protected Map<ResourceLocation, JewelersTableRecipe> prepare(
            @NotNull ResourceManager resourceManager,
            @NotNull ProfilerFiller profiler
    ) {
        Map<ResourceLocation, JewelersTableRecipe> recipes = new HashMap<>();

        for (Map.Entry<ResourceLocation, List<Resource>> entry :
                resourceManager.listResourceStacks(DIRECTORY, loc -> loc.getPath().endsWith(".json")).entrySet()) {
            ResourceLocation fileId = entry.getKey();
            ResourceLocation recipeId = toRecipeId(fileId);
            try {
                recipes.put(recipeId, mergeAndParse(recipeId, entry.getValue()));
            } catch (Exception e) {
                LOGGER.error("Failed to load jewelers table recipe {}: {}", recipeId, e.getMessage());
            }
        }

        return recipes;
    }

    @Override
    protected void apply(
            Map<ResourceLocation, JewelersTableRecipe> recipes,
            @NotNull ResourceManager resourceManager,
            @NotNull ProfilerFiller profiler
    ) {
        LOGGER.info("Reloading {} jewelers table recipes", recipes.size());
        JewelersTableRecipeRegistry.setRecipes(recipes);
    }

    /**
     * Combines every datapack's layer for a single recipe id into one merged JSON object, honoring each layer's
     * {@code replace} flag, then hands it to {@link JewelersTableRecipeSerializer#fromJson} to build the recipe.
     */
    private JewelersTableRecipe mergeAndParse(ResourceLocation recipeId, List<Resource> layers) throws Exception {
        JsonArray results = new JsonArray();
        JsonElement material = null;
        String group = "";

        for (Resource layer : layers) {
            try (Reader reader = layer.openAsReader()) {
                JsonObject json = GsonHelper.parse(reader);
                if (GsonHelper.getAsBoolean(json, "replace", true)) {
                    results = new JsonArray();
                }
                GsonHelper.getAsJsonArray(json, "results").forEach(results::add);
                if (json.has("material")) {
                    material = json.get("material");
                }
                if (json.has("group")) {
                    group = GsonHelper.getAsString(json, "group");
                }
            }
        }

        if (material == null) {
            throw new IllegalArgumentException("No layer declared a 'material'");
        }

        JsonObject merged = new JsonObject();
        merged.add("material", material);
        if (!group.isEmpty()) {
            merged.addProperty("group", group);
        }
        merged.add("results", results);
        return ModRecipes.JEWELERS_TABLE_SERIALIZER.get().fromJson(recipeId, merged);
    }

    private static ResourceLocation toRecipeId(ResourceLocation fileId) {
        String path = fileId.getPath();
        String trimmed = path.substring(DIRECTORY.length() + 1, path.length() - ".json".length());
        return ResourceLocation.fromNamespaceAndPath(fileId.getNamespace(), "jewelers_table/" + trimmed);
    }
}
