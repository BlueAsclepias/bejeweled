package net.blueasclepias.bejeweled.common.container;

import com.google.common.collect.Lists;
import net.blueasclepias.bejeweled.common.recipe.JewelersTableRecipe;
import net.blueasclepias.bejeweled.common.registry.ModBlocks;
import net.blueasclepias.bejeweled.common.registry.ModMenus;
import net.blueasclepias.bejeweled.common.registry.ModRecipes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Container menu for the Jeweler's Table, a Stonecutter-style workstation: the player drops a single material into
 * the input slot, and every {@link JewelersTableRecipe.Result} of every matching {@link JewelersTableRecipe} is
 * offered as its own selectable {@link Option} - since one material can unlock several results that each cost a
 * different amount of it. Clicking an option previews its result in the output slot without consuming anything
 * yet. {@link #clickMenuButton} re-validates affordability server-side (since the client only grays out
 * unaffordable options as a UX hint), and taking the result consumes exactly the selected option's required
 * amount instead of a flat one.
 */
public class JewelersTableMenu extends AbstractContainerMenu {

    public static final int INPUT_SLOT = 0;
    public static final int RESULT_SLOT = 1;
    private static final int INV_SLOT_START = 2;
    private static final int INV_SLOT_END = 29;
    private static final int USE_ROW_SLOT_START = 29;
    private static final int USE_ROW_SLOT_END = 38;

    /** A single selectable option in the menu: the recipe it came from, and which of its results it refers to. */
    public record Option(JewelersTableRecipe recipe, JewelersTableRecipe.Result result) {
        public boolean isAffordable(ItemStack input) {
            return recipe.isAffordable(input, result);
        }
    }

    private final ContainerLevelAccess access;
    private final DataSlot selectedOptionIndex = DataSlot.standalone();
    private final Level level;
    private List<Option> options = Lists.newArrayList();
    private ItemStack input = ItemStack.EMPTY;
    long lastSoundTime;

    final Slot inputSlot;
    final Slot resultSlot;
    Runnable slotUpdateListener = () -> {};

    public final Container container = new SimpleContainer(1) {
        @Override
        public void setChanged() {
            super.setChanged();
            JewelersTableMenu.this.slotsChanged(this);
            JewelersTableMenu.this.slotUpdateListener.run();
        }
    };
    final ResultContainer resultContainer = new ResultContainer();

    public JewelersTableMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, ContainerLevelAccess.NULL);
    }

    public JewelersTableMenu(int containerId, Inventory playerInventory, final ContainerLevelAccess access) {
        super(ModMenus.JEWELERS_TABLE.get(), containerId);
        this.access = access;
        this.level = playerInventory.player.level();

        this.inputSlot = this.addSlot(new Slot(this.container, INPUT_SLOT, 20, 33));
        this.resultSlot = this.addSlot(new Slot(this.resultContainer, RESULT_SLOT, 143, 33) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return false;
            }

            @Override
            public void onTake(@NotNull Player player, @NotNull ItemStack stack) {
                stack.onCraftedBy(player.level(), player, stack.getCount());
                JewelersTableMenu.this.resultContainer.awardUsedRecipes(player, getRelevantItems());

                // Server-authoritative: re-check affordability right before consuming, since the client only grays
                // out unaffordable options as a UX hint and must never be trusted to enforce the actual cost.
                int selected = JewelersTableMenu.this.selectedOptionIndex.get();
                if (JewelersTableMenu.this.isValidOptionIndex(selected)) {
                    Option option = JewelersTableMenu.this.options.get(selected);
                    ItemStack currentInput = JewelersTableMenu.this.inputSlot.getItem();
                    if (option.isAffordable(currentInput)) {
                        JewelersTableMenu.this.inputSlot.remove(option.result().cost());
                    }
                }

                if (!JewelersTableMenu.this.inputSlot.getItem().isEmpty()) {
                    JewelersTableMenu.this.setupResultSlot();
                }

                access.execute((lvl, pos) -> {
                    long time = lvl.getGameTime();
                    if (JewelersTableMenu.this.lastSoundTime != time) {
                        // TODO: swap for a dedicated Jeweler's Table sound once one is provided.
                        lvl.playSound(null, pos, SoundEvents.UI_STONECUTTER_TAKE_RESULT, SoundSource.BLOCKS, 1.0F, 1.0F);
                        JewelersTableMenu.this.lastSoundTime = time;
                    }
                });

                super.onTake(player, stack);
            }

            private List<ItemStack> getRelevantItems() {
                return List.of(JewelersTableMenu.this.inputSlot.getItem());
            }
        });

        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }

        for (int col = 0; col < 9; ++col) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }

        this.addDataSlot(this.selectedOptionIndex);
    }

    public int getSelectedOptionIndex() {
        return this.selectedOptionIndex.get();
    }

    public List<Option> getOptions() {
        return this.options;
    }

    public int getNumOptions() {
        return this.options.size();
    }

    public boolean hasInputItem() {
        return this.inputSlot.hasItem() && !this.options.isEmpty();
    }

    /**
     * Whether the option at the given index can actually be crafted with the amount of input currently present.
     * Used by both the server-side click guard and the client screen's grayed-out rendering.
     */
    public boolean isOptionAffordable(int index) {
        return isValidOptionIndex(index) && options.get(index).isAffordable(inputSlot.getItem());
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return stillValid(this.access, player, ModBlocks.JEWELERS_TABLE.get());
    }

    @Override
    public boolean clickMenuButton(@NotNull Player player, int id) {
        if (this.isValidOptionIndex(id)) {
            this.selectedOptionIndex.set(id);
            this.setupResultSlot();
        }
        return true;
    }

    private boolean isValidOptionIndex(int index) {
        return index >= 0 && index < this.options.size();
    }

    @Override
    public void slotsChanged(@NotNull Container inventory) {
        ItemStack stack = this.inputSlot.getItem();
        if (!stack.is(this.input.getItem())) {
            this.input = stack.copy();
            this.setupOptionList(inventory, stack);
        } else if (this.isValidOptionIndex(this.selectedOptionIndex.get())
                && !this.options.get(this.selectedOptionIndex.get()).isAffordable(stack)) {
            // Same item type, but the remaining count no longer covers the selected option (e.g. partial
            // shift-click out of the input): drop the stale preview rather than let a cheaper take-out exploit
            // remain possible.
            this.resultSlot.set(ItemStack.EMPTY);
            this.broadcastChanges();
        }
    }

    private void setupOptionList(Container container, ItemStack stack) {
        this.options.clear();
        this.selectedOptionIndex.set(-1);
        this.resultSlot.set(ItemStack.EMPTY);
        if (!stack.isEmpty()) {
            List<JewelersTableRecipe> matching = this.level.getRecipeManager().getRecipesFor(
                    ModRecipes.JEWELERS_TABLE_TYPE.get(), container, this.level
            );
            for (JewelersTableRecipe recipe : matching) {
                for (JewelersTableRecipe.Result result : recipe.results()) {
                    this.options.add(new Option(recipe, result));
                }
            }
        }
    }

    void setupResultSlot() {
        if (!this.options.isEmpty() && this.isValidOptionIndex(this.selectedOptionIndex.get())) {
            Option option = this.options.get(this.selectedOptionIndex.get());
            ItemStack result = option.result().stack().copy();
            if (result.isItemEnabled(this.level.enabledFeatures())) {
                this.resultContainer.setRecipeUsed(option.recipe());
                this.resultSlot.set(result);
            } else {
                this.resultSlot.set(ItemStack.EMPTY);
            }
        } else {
            this.resultSlot.set(ItemStack.EMPTY);
        }
        this.broadcastChanges();
    }

    public void registerUpdateListener(Runnable listener) {
        this.slotUpdateListener = listener;
    }

    @Override
    public boolean canTakeItemForPickAll(@NotNull ItemStack stack, @NotNull Slot slot) {
        return slot.container != this.resultContainer && super.canTakeItemForPickAll(stack, slot);
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack slotStack = slot.getItem();
            Item item = slotStack.getItem();
            result = slotStack.copy();
            if (index == RESULT_SLOT) {
                item.onCraftedBy(slotStack, player.level(), player);
                if (!this.moveItemStackTo(slotStack, INV_SLOT_START, USE_ROW_SLOT_END, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(slotStack, result);
            } else if (index == INPUT_SLOT) {
                if (!this.moveItemStackTo(slotStack, INV_SLOT_START, USE_ROW_SLOT_END, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (this.level.getRecipeManager()
                    .getRecipeFor(ModRecipes.JEWELERS_TABLE_TYPE.get(), new SimpleContainer(slotStack), this.level)
                    .isPresent()) {
                if (!this.moveItemStackTo(slotStack, INPUT_SLOT, RESULT_SLOT, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (index >= INV_SLOT_START && index < INV_SLOT_END) {
                if (!this.moveItemStackTo(slotStack, USE_ROW_SLOT_START, USE_ROW_SLOT_END, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (index >= USE_ROW_SLOT_START && index < USE_ROW_SLOT_END
                    && !this.moveItemStackTo(slotStack, INV_SLOT_START, USE_ROW_SLOT_START, false)) {
                return ItemStack.EMPTY;
            }

            if (slotStack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }

            if (slotStack.getCount() == result.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTake(player, slotStack);
            this.broadcastChanges();
        }

        return result;
    }

    @Override
    public void removed(@NotNull Player player) {
        super.removed(player);
        this.resultContainer.removeItemNoUpdate(RESULT_SLOT);
        this.access.execute((lvl, pos) -> this.clearContainer(player, this.container));
    }
}
