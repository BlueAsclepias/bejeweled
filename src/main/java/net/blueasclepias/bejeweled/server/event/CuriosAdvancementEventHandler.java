package net.blueasclepias.bejeweled.server.event;

import net.blueasclepias.bejeweled.common.advancement.criterion.ModCriteriaTriggers;
import net.blueasclepias.bejeweled.common.tag.ModTags;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.event.CurioChangeEvent;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

import static net.blueasclepias.bejeweled.Bejeweled.MOD_ID;

/**
 * Grants the "all Curios slots filled with jewelry" advancement criterion whenever an equipment change leaves every
 * one of the player's Curios slots occupied by a Bejeweled jewelry item.
 */
@Mod.EventBusSubscriber(modid = MOD_ID)
public class CuriosAdvancementEventHandler {

    @SubscribeEvent
    public static void onCurioChange(CurioChangeEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        CuriosApi.getCuriosInventory(player).ifPresent(handler -> {
            if (isFullyJeweled(handler)) {
                ModCriteriaTriggers.ALL_CURIOS_SLOTS_FILLED.trigger(player);
            }
        });
    }

    private static boolean isFullyJeweled(ICuriosItemHandler handler) {
        for (ICurioStacksHandler stacksHandler : handler.getCurios().values()) {
            for (int i = 0; i < stacksHandler.getSlots(); i++) {
                ItemStack stack = stacksHandler.getStacks().getStackInSlot(i);
                if (!stack.is(ModTags.Items.JEWELRY)) return false;
            }
        }
        return true;
    }
}
