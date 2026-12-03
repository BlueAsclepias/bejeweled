package net.blueasclepias.bejeweled.common.registry;

import net.blueasclepias.bejeweled.common.recipe.JewelersTableRecipe;
import net.blueasclepias.bejeweled.common.recipe.JewelersTableRecipeSerializer;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import static net.blueasclepias.bejeweled.Bejeweled.MOD_ID;

/**
 * Register Mod Recipe Types and Serializers
 */
public class ModRecipes {

    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, MOD_ID);

    public static final DeferredRegister<RecipeType<?>> TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, MOD_ID);

    public static final RegistryObject<RecipeType<JewelersTableRecipe>> JEWELERS_TABLE_TYPE =
            TYPES.register("jewelers_table", () -> RecipeType.simple(
                    ResourceLocation.fromNamespaceAndPath(MOD_ID, "jewelers_table")
            ));

    public static final RegistryObject<JewelersTableRecipeSerializer> JEWELERS_TABLE_SERIALIZER =
            SERIALIZERS.register("jewelers_table", JewelersTableRecipeSerializer::new);

    public static void register(IEventBus bus) {
        SERIALIZERS.register(bus);
        TYPES.register(bus);
    }
}


