package net.blueasclepias.bejeweled.datagen.provider.lang;

import net.blueasclepias.bejeweled.common.registry.ModItems;
import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.LanguageProvider;

import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import static net.blueasclepias.bejeweled.Bejeweled.MOD_ID;

/**
 * Provides language translations for the mod.
 */
public class LangProvider extends LanguageProvider {

    public LangProvider(PackOutput output) {
        super(output, MOD_ID, "en_us");
    }

    @Override
    protected void addTranslations() {
        // Tooltips & Titles
        add("creativetab.bejeweled.bejeweled", "Bejeweled");
        add("tooltip.bejeweled.raw_gemstone", "Can be cut at the Gem Cutting Table");
        add("tooltip.bejeweled.raw_bead", "Can be polished with a Grindstone");
        add("tooltip.bejeweled.processed_gem_category", "Processed Gems");
        add("tooltip.bejeweled.grade", "Grade: ");
        add("tooltip.bejeweled.type", "Type: ");
        add("tooltip.bejeweled.material", "Material: ");
        add("tooltip.bejeweled.jewelers_table_cost", "Cost: %s");
        add("container.bejeweled.gem_cutting_table", "Gem Cutting Table");
        add("container.bejeweled.gem_cutting", "Gem Cutting");
        add("container.bejeweled.jewelers_table", "Jeweler's Table");

        // Jewel Type
        add("jeweltype.bejeweled.amulet", "Amulet");
        add("jeweltype.bejeweled.bracelet", "Bracelet");
        add("jeweltype.bejeweled.circlet", "Circlet");
        add("jeweltype.bejeweled.ring", "Ring");

        // Jewel Materials
        add("material.bejeweled.copper", "Copper");
        add("material.bejeweled.silver", "Silver");
        add("material.bejeweled.bronze", "Bronze");
        add("material.bejeweled.iron", "Iron");
        add("material.bejeweled.gold", "Gold");
        add("material.bejeweled.steel", "Steel");
        add("material.bejeweled.netherite", "Netherite");

        // Gem Grades
        add("grade.bejeweled.superb", "Superb");
        add("grade.bejeweled.adequate", "Adequate");
        add("grade.bejeweled.basic", "Basic");
        add("grade.bejeweled.crummy", "Crummy");
        add("grade.bejeweled.defective", "Defective");

        add("item.bejeweled.jewel_name", "%s %s %s %s");
        add("item.bejeweled.gem_name", "%s %s");

        // Advancements
        addAdvancement("appraiser", "Appraiser", "Obtain a rough gem");
        addAdvancement("gemcutter_bread_and_butter", "Gemcutter Bread And Butter", "Craft and place the Gem Cutting Table");
        addAdvancement("ooh_shiny", "Ooh! Shiny!", "Obtain a cut gem");
        addAdvancement("superb", "Superb!", "Obtain a Superb gem or a Superb slotted piece of jewelry");
        addAdvancement("infinity_stones", "Infinity Stones", "Have a cut ruby, sapphire, emerald, garnet, amethyst, and topaz in your inventory");
        addAdvancement("extra_steps", "Extra Steps", "Obtain a rough diamond, amethyst, or emerald");
        addAdvancement("expanding_my_options", "Expanding My Options", "Craft and place the Jeweler's Table");
        addAdvancement("diamonds_and_pearls", "Diamonds and Pearls", "Input a rough gem into the Jeweler's Table");
        addAdvancement("one_ring_to_rule_them_all", "One Ring To Rule Them All", "Obtain a gold ring");
        addAdvancement("how_do_i_look", "How Do I Look?", "Wear a piece of jewelry");
        addAdvancement("cover_me_in_jewels", "Cover Me In Jewels", "Have all six jewelry slots occupied by Bejeweled items");

        ModItems.ITEMS.getEntries().forEach(item -> {
            String path = Objects.requireNonNull(item.getId()).getPath();
            add(item.get(), NAME_OVERRIDES.getOrDefault(path, formatName(path)));
        });
    }

    private void addAdvancement(String id, String title, String description) {
        add("advancements.bejeweled." + id + ".title", title);
        add("advancements.bejeweled." + id + ".description", description);
    }

    // Auto-generated names that need special-casing (e.g. possessives) instead of plain underscore-splitting.
    private static final Map<String, String> NAME_OVERRIDES = Map.of(
            "jewelers_table", "Jeweler's Table"
    );

    private static final Set<String> LOWERCASE = Set.of("of", "and", "the");

    private static String formatName(String id) {
        return Arrays.stream(id.split("_"))
                .map(s -> LOWERCASE.contains(s)
                        ? s
                        : s.substring(0, 1).toUpperCase() + s.substring(1))
                .collect(Collectors.joining(" "));
    }


}
