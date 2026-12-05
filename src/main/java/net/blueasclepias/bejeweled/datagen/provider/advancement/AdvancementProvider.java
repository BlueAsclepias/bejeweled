package net.blueasclepias.bejeweled.datagen.provider.advancement;

import net.blueasclepias.bejeweled.common.advancement.criterion.AllCuriosSlotsFilledTrigger;
import net.blueasclepias.bejeweled.common.advancement.criterion.RawGemInputTrigger;
import net.blueasclepias.bejeweled.common.data.gem.state.GemState;
import net.blueasclepias.bejeweled.common.data.jewel.definition.JewelMaterial;
import net.blueasclepias.bejeweled.common.data.jewel.definition.JewelType;
import net.blueasclepias.bejeweled.common.registry.ModBlocks;
import net.blueasclepias.bejeweled.common.registry.ModItems;
import net.blueasclepias.bejeweled.common.tag.ModTags;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.CriterionTriggerInstance;
import net.minecraft.advancements.FrameType;
import net.minecraft.advancements.RequirementsStrategy;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.ItemUsedOnLocationTrigger;
import net.minecraft.advancements.critereon.LocationPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.common.data.ForgeAdvancementProvider;
import top.theillusivec4.curios.api.CuriosTriggers;
import top.theillusivec4.curios.api.SlotPredicate;

import java.util.function.Consumer;

import static net.blueasclepias.bejeweled.Bejeweled.MOD_ID;

/**
 * Generates the mod's advancement tree.
 * Advancements are declared here with {@link Advancement.Builder}; each one should call
 * {@code .save(saver, id, existingFileHelper)} to write itself out.
 */
public class AdvancementProvider implements ForgeAdvancementProvider.AdvancementGenerator {

    private static final String[] JEWELRY_SLOTS = {"ring", "bracelet", "necklace", "head"};

    @Override
    public void generate(HolderLookup.Provider registries, Consumer<Advancement> saver, ExistingFileHelper existingFileHelper) {
        Advancement appraiser = Advancement.Builder.advancement()
                .display(
                        ModItems.RAW_GEM_ITEMS.get("ruby").get(),
                        title("appraiser"),
                        description("appraiser"),
                        ResourceLocation.fromNamespaceAndPath(MOD_ID, "textures/block/gem_cutting_table.png"),
                        FrameType.TASK,
                        true, true, false
                )
                .addCriterion("obtained_raw_gem", InventoryChangeTrigger.TriggerInstance.hasItems(
                        ItemPredicate.Builder.item().of(ModTags.Items.RAW_GEMS).build()
                ))
                .save(saver, id("appraiser"), existingFileHelper);

        Advancement gemcutterBreadAndButter = Advancement.Builder.advancement()
                .parent(appraiser)
                .display(
                        ModItems.GEM_CUTTING_TABLE.get(),
                        title("gemcutter_bread_and_butter"),
                        description("gemcutter_bread_and_butter"),
                        null,
                        FrameType.TASK,
                        true, true, false
                )
                .addCriterion("placed_gem_cutting_table", ItemUsedOnLocationTrigger.TriggerInstance.placedBlock(ModBlocks.GEM_CUTTING_TABLE.get()))
                .save(saver, id("gemcutter_bread_and_butter"), existingFileHelper);

        Advancement oohShiny = Advancement.Builder.advancement()
                .parent(gemcutterBreadAndButter)
                .display(
                        ModItems.GEM_ITEM.get(),
                        title("ooh_shiny"),
                        description("ooh_shiny"),
                        null,
                        FrameType.TASK,
                        true, true, false
                )
                .addCriterion("obtained_cut_gem", InventoryChangeTrigger.TriggerInstance.hasItems(
                        ItemPredicate.Builder.item().of(ModItems.GEM_ITEM.get()).build()
                ))
                .save(saver, id("ooh_shiny"), existingFileHelper);

        Advancement.Builder.advancement()
                .parent(oohShiny)
                .display(
                        ModItems.GEM_ITEM.get(),
                        title("superb"),
                        description("superb"),
                        null,
                        FrameType.GOAL,
                        true, true, false
                )
                .addCriterion("superb_gem", InventoryChangeTrigger.TriggerInstance.hasItems(
                        ItemPredicate.Builder.item().of(ModItems.GEM_ITEM.get()).hasNbt(gradeTag("S")).build()
                ))
                .addCriterion("superb_jewelry", InventoryChangeTrigger.TriggerInstance.hasItems(
                        ItemPredicate.Builder.item().of(ModTags.Items.JEWELRY).hasNbt(gradeTag("S")).build()
                ))
                .requirements(RequirementsStrategy.OR)
                .save(saver, id("superb"), existingFileHelper);

        Advancement.Builder.advancement()
                .parent(oohShiny)
                .display(
                        ModItems.GEM_ITEM.get(),
                        title("infinity_stones"),
                        description("infinity_stones"),
                        null,
                        FrameType.CHALLENGE,
                        true, true, false
                )
                .addCriterion("has_all_cut_gems", InventoryChangeTrigger.TriggerInstance.hasItems(
                        cutGemPredicate("bejeweled", "ruby"),
                        cutGemPredicate("bejeweled", "sapphire"),
                        cutGemPredicate("minecraft", "emerald"),
                        cutGemPredicate("bejeweled", "garnet"),
                        cutGemPredicate("minecraft", "amethyst_shard"),
                        cutGemPredicate("bejeweled", "topaz")
                ))
                .save(saver, id("infinity_stones"), existingFileHelper);

        Advancement.Builder.advancement()
                .parent(appraiser)
                .display(
                        Items.DIAMOND,
                        title("extra_steps"),
                        description("extra_steps"),
                        null,
                        FrameType.TASK,
                        true, true, false
                )
                .addCriterion("obtained_vanilla_rough_gem", InventoryChangeTrigger.TriggerInstance.hasItems(
                        ItemPredicate.Builder.item().of(Items.DIAMOND, Items.AMETHYST_SHARD, Items.EMERALD).build()
                ))
                .save(saver, id("extra_steps"), existingFileHelper);

        Advancement expandingMyOptions = Advancement.Builder.advancement()
                .parent(appraiser)
                .display(
                        ModItems.JEWELERS_TABLE.get(),
                        title("expanding_my_options"),
                        description("expanding_my_options"),
                        null,
                        FrameType.TASK,
                        true, true, false
                )
                .addCriterion("placed_jewelers_table", ItemUsedOnLocationTrigger.TriggerInstance.placedBlock(ModBlocks.JEWELERS_TABLE.get()))
                .save(saver, id("expanding_my_options"), existingFileHelper);

        Advancement diamondsAndPearls = Advancement.Builder.advancement()
                .parent(expandingMyOptions)
                .display(
                        ModItems.RAW_GEM_ITEMS.get("ruby").get(),
                        title("diamonds_and_pearls"),
                        description("diamonds_and_pearls"),
                        null,
                        FrameType.TASK,
                        true, true, false
                )
                .addCriterion("input_rough_gem", RawGemInputTrigger.TriggerInstance.inputItem(
                        ItemPredicate.Builder.item().of(ModTags.Items.RAW_GEMS).build()
                ))
                .save(saver, id("diamonds_and_pearls"), existingFileHelper);

        Advancement.Builder.advancement()
                .parent(diamondsAndPearls)
                .display(
                        ModItems.JEWELRY_ITEMS.get(JewelType.RING).get(JewelMaterial.GOLD).get(),
                        title("one_ring_to_rule_them_all"),
                        description("one_ring_to_rule_them_all"),
                        null,
                        FrameType.GOAL,
                        true, true, false
                )
                .addCriterion("obtained_gold_ring", InventoryChangeTrigger.TriggerInstance.hasItems(
                        ItemPredicate.Builder.item().of(ModItems.JEWELRY_ITEMS.get(JewelType.RING).get(JewelMaterial.GOLD).get()).build()
                ))
                .save(saver, id("one_ring_to_rule_them_all"), existingFileHelper);

        Advancement howDoILook = Advancement.Builder.advancement()
                .parent(diamondsAndPearls)
                .display(
                        ModItems.JEWELRY_ITEMS.get(JewelType.AMULET).get(JewelMaterial.GOLD).get(),
                        title("how_do_i_look"),
                        description("how_do_i_look"),
                        null,
                        FrameType.TASK,
                        true, true, false
                )
                .addCriterion("wore_jewelry", wornJewelryCriterion())
                .save(saver, id("how_do_i_look"), existingFileHelper);

        Advancement.Builder.advancement()
                .parent(howDoILook)
                .display(
                        ModItems.SOCKETED_JEWELRY_ITEMS.get(JewelType.RING).get(),
                        title("cover_me_in_jewels"),
                        description("cover_me_in_jewels"),
                        null,
                        FrameType.CHALLENGE,
                        true, true, false
                )
                .addCriterion("all_slots_filled", AllCuriosSlotsFilledTrigger.TriggerInstance.allSlotsFilled())
                .save(saver, id("cover_me_in_jewels"), existingFileHelper);
    }

    private static CriterionTriggerInstance wornJewelryCriterion() {
        return CuriosTriggers.equip()
                .withItem(ItemPredicate.Builder.item().of(ModTags.Items.JEWELRY))
                .withLocation(LocationPredicate.Builder.location())
                .withSlot(SlotPredicate.Builder.slot().of(JEWELRY_SLOTS))
                .build();
    }

    private static CompoundTag gradeTag(String grade) {
        CompoundTag inner = new CompoundTag();
        inner.putString(GemState.GRADE, grade);
        CompoundTag root = new CompoundTag();
        root.put(GemState.ROOT, inner);
        return root;
    }

    private static ItemPredicate cutGemPredicate(String namespace, String gemPath) {
        CompoundTag inner = new CompoundTag();
        inner.putString(GemState.GEM, namespace + ":" + gemPath);
        CompoundTag root = new CompoundTag();
        root.put(GemState.ROOT, inner);
        return ItemPredicate.Builder.item().of(ModItems.GEM_ITEM.get()).hasNbt(root).build();
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    private static Component title(String id) {
        return Component.translatable("advancements." + MOD_ID + "." + id + ".title");
    }

    private static Component description(String id) {
        return Component.translatable("advancements." + MOD_ID + "." + id + ".description");
    }
}
