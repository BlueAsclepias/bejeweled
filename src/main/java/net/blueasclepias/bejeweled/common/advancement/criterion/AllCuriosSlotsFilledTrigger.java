package net.blueasclepias.bejeweled.common.advancement.criterion;

import com.google.gson.JsonObject;
import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import static net.blueasclepias.bejeweled.Bejeweled.MOD_ID;

/**
 * Fires whenever every one of a player's Curios slots is simultaneously occupied by a Bejeweled jewelry item.
 */
public class AllCuriosSlotsFilledTrigger extends SimpleCriterionTrigger<AllCuriosSlotsFilledTrigger.TriggerInstance> {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(MOD_ID, "all_curios_slots_filled");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    @Override
    public TriggerInstance createInstance(JsonObject json, ContextAwarePredicate playerPredicate, DeserializationContext context) {
        return new TriggerInstance(playerPredicate);
    }

    public void trigger(ServerPlayer player) {
        this.trigger(player, instance -> true);
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        public TriggerInstance(ContextAwarePredicate playerPredicate) {
            super(ID, playerPredicate);
        }

        public static TriggerInstance allSlotsFilled() {
            return new TriggerInstance(ContextAwarePredicate.ANY);
        }
    }
}
