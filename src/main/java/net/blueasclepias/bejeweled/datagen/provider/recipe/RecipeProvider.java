package net.blueasclepias.bejeweled.datagen.provider.recipe;

import net.blueasclepias.bejeweled.common.data.jewel.definition.JewelMaterial;
import net.blueasclepias.bejeweled.common.data.jewel.definition.JewelType;
import net.blueasclepias.bejeweled.common.data.ore.registry.OreRegistry;
import net.blueasclepias.bejeweled.common.data.storage.registry.StorageBlockRegistry;
import net.blueasclepias.bejeweled.common.registry.ModBlocks;
import net.blueasclepias.bejeweled.common.registry.ModItems;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

import static net.blueasclepias.bejeweled.Bejeweled.MOD_ID;
import static net.blueasclepias.bejeweled.datagen.provider.recipe.JewelersTableRecipeBuilder.jewelersTable;

/**
 * Generates recipes from the mod's data-driven registries instead of hand-written JSON.
 * It emits 3x3 storage block compression and decompression pairs, smelting and blasting recipes for every registered
 * ore block to its configured drop item, the gem cutting table crafting recipe, and one Jeweler's Table recipe per
 * {@link JewelMaterial} offering all four {@link JewelType} jewel bases as selectable results.
 */
public class RecipeProvider extends net.minecraft.data.recipes.RecipeProvider {

    /**
     * Material cost of each jewel base, regardless of which {@link JewelMaterial} it's crafted from.
     */
    private static final Map<JewelType, Integer> JEWEL_TYPE_COSTS = new EnumMap<>(Map.of(
            JewelType.RING, 1,
            JewelType.BRACELET, 2,
            JewelType.AMULET, 2,
            JewelType.CIRCLET, 3
    ));

    public RecipeProvider(PackOutput output) {
        super(output);
    }

    /**
     * Builds the complete recipe set by iterating storage blocks and ore features from their registries, then adds the
     * fixed workstation crafting recipe.
     */
    @Override
    protected void buildRecipes(@NotNull Consumer<FinishedRecipe> consumer) {

        StorageBlockRegistry.all().forEach((id, block) -> {
            String blockPath = id.getPath();
            ResourceLocation ingredientPath = StorageBlockRegistry.getIngredient(id);
            String itemPath = ingredientPath.getPath();
            Item item = Objects.requireNonNull(ForgeRegistries.ITEMS.getValue(ingredientPath));
            if(item == Items.AIR)
                throw new IllegalStateException("No item for storage block recipe: " + itemPath);
            // ===== Compression (9 → 1) =====
            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, block)
                    .define('#', item)
                    .pattern("###")
                    .pattern("###")
                    .pattern("###")
                    .unlockedBy("has_" + itemPath, has(item))
                    .save(consumer);

            // ===== Decompression (1 → 9) =====
            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, item, 9)
                    .requires(block)
                    .unlockedBy("has_" + blockPath, has(block))
                    .save(consumer, ResourceLocation.fromNamespaceAndPath(
                            MOD_ID,
                            itemPath + "_from_" + blockPath
                    ));
        });

        // ===== Smelting =====
        OreRegistry.blocksByEntry().forEach((entry, block) -> {
            ResourceLocation id = entry.definition().drop();
            Item result = Objects.requireNonNull(ForgeRegistries.ITEMS.getValue(id));
            if(result == Items.AIR)
                throw new IllegalStateException("No item for storage block recipe: " + id);
            gemOreCooking(consumer,
                    result,
                    id.getPath(),
                    block.asItem()
            );
        });

        // ===== Workstation =====
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.GEM_CUTTING_TABLE.get())
                .define('s', Items.SHEARS)
                .define('g', Items.SPYGLASS)
                .define('w', ItemTags.PLANKS)
                .pattern("sg ")
                .pattern("ww ")
                .pattern("ww ")
                .unlockedBy("has_shears", has(Items.SHEARS))
                .unlockedBy("has_spyglass", has(Items.SPYGLASS))
                .save(consumer);

        // ===== Jeweler's Table =====
        Map<JewelType, Map<JewelMaterial, RegistryObject<Item>>> jewelryItems = ModItems.JEWELRY_ITEMS;
        for (JewelMaterial material : JewelMaterial.values()) {
            String materialPath = material.name().toLowerCase();
            TagKey<Item> ingotTag = ItemTags.create(
                    ResourceLocation.fromNamespaceAndPath("forge", "ingots/" + materialPath));
            JewelersTableRecipeBuilder builder = jewelersTable(Ingredient.of(ingotTag));
            for (JewelType type : JewelType.values()) {
                Item jewel = jewelryItems.get(type).get(material).get();
                builder.addResult(jewel, JEWEL_TYPE_COSTS.get(type));
            }
            builder.save(consumer, ResourceLocation.fromNamespaceAndPath(MOD_ID, "jewelers_table/" + materialPath));
        }
    }

    /**
     * Emits both furnace and blast furnace recipes for each supplied ore block.
     * Every recipe uses the ore itself as the unlock condition and awards the same result with 1.0 experience at the
     * standard 200-tick smelting or 100-tick blasting time.
     */
    private void gemOreCooking(
            Consumer<FinishedRecipe> consumer,
            ItemLike result,
            String path,
            ItemLike... ores
    ) {
        for(ItemLike ore : ores){
            Item itemIngredient = ore.asItem();
            String itemIngredientPath = Objects.requireNonNull(ForgeRegistries.ITEMS.getKey(itemIngredient)).getPath();
            SimpleCookingRecipeBuilder.smelting(
                            Ingredient.of(itemIngredient),
                            RecipeCategory.MISC,
                            result,
                            1.0f,
                            200)
                    .unlockedBy("has_" + path + "_ore", has(ore.asItem()))
                    .save(consumer, ResourceLocation.fromNamespaceAndPath(MOD_ID, path + "_from_smelting_" + itemIngredientPath));

            SimpleCookingRecipeBuilder.blasting(
                            Ingredient.of(itemIngredient),
                            RecipeCategory.MISC,
                            result,
                            1.0f,
                            100)
                    .unlockedBy("has_" + path + "_ore", has(ore.asItem()))
                    .save(consumer, ResourceLocation.fromNamespaceAndPath(MOD_ID, path + "_from_blasting_" + itemIngredientPath));
        }
    }

}
