package net.blueasclepias.bejeweled.common.advancement.criterion;

import com.google.gson.JsonObject;
import net.minecraft.advancements.critereon.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import static net.blueasclepias.bejeweled.Bejeweled.MOD_ID;

/**
 * Fires whenever a player places a matching raw gem into the Gem Cutting Table input slot.
 */
public class RawGemInputTrigger extends SimpleCriterionTrigger<RawGemInputTrigger.TriggerInstance> {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(MOD_ID, "raw_gem_input");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    @Override
    public TriggerInstance createInstance(JsonObject json, ContextAwarePredicate playerPredicate, DeserializationContext context) {
        return new TriggerInstance(playerPredicate, ItemPredicate.fromJson(json.get("item")));
    }

    public void trigger(ServerPlayer player, ItemStack stack) {
        this.trigger(player, instance -> instance.matches(stack));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final ItemPredicate item;

        public TriggerInstance(ContextAwarePredicate playerPredicate, ItemPredicate item) {
            super(ID, playerPredicate);
            this.item = item;
        }

        public static TriggerInstance inputItem(ItemPredicate item) {
            return new TriggerInstance(ContextAwarePredicate.ANY, item);
        }

        public boolean matches(ItemStack stack) {
            return this.item.matches(stack);
        }

        @Override
        public JsonObject serializeToJson(SerializationContext context) {
            JsonObject json = super.serializeToJson(context);
            json.add("item", this.item.serializeToJson());
            return json;
        }
    }
}
