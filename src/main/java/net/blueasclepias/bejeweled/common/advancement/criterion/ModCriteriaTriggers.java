package net.blueasclepias.bejeweled.common.advancement.criterion;

import net.minecraft.advancements.CriteriaTriggers;

/**
 * Registers the mod's custom advancement criterion triggers.
 */
public class ModCriteriaTriggers {

    public static final RawGemInputTrigger JEWELER_GEM_INPUT =
            CriteriaTriggers.register(new RawGemInputTrigger());

    public static final AllCuriosSlotsFilledTrigger ALL_CURIOS_SLOTS_FILLED =
            CriteriaTriggers.register(new AllCuriosSlotsFilledTrigger());

    /**
     * Forces this class to load so the triggers above register themselves.
     */
    public static void register() {
    }
}
