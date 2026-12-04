package net.blueasclepias.bejeweled.common.screen;

import net.blueasclepias.bejeweled.common.container.JewelersTableMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

import static net.blueasclepias.bejeweled.Bejeweled.MOD_ID;

/**
 * Client-side screen for the Jeweler's Table, ported 1:1 from vanilla's {@code StonecutterScreen}: a scrollable
 * 4x3 grid of selectable result icons starting at (52, 14) relative to the screen, with a scrollbar at (119, 15)
 * when there are more than 12 matching options. The additions over vanilla are a fourth button sprite state for
 * options the player can't currently afford (see {@link JewelersTableMenu#isOptionAffordable}), which are rendered
 * grayed out and ignore clicks entirely, a matching {@code unaffordable.png} overlay drawn on top of those
 * buttons' item icons, and a cost tooltip line colored green or red depending on affordability.
 */
public class JewelersTableScreen extends AbstractContainerScreen<JewelersTableMenu> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath("minecraft", "textures/gui/container/stonecutter.png");
    private static final ResourceLocation UNAFFORDABLE_OVERLAY =
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "textures/gui/unaffordable.png");

    private static final int SCROLLER_WIDTH = 12;
    private static final int SCROLLER_HEIGHT = 15;
    private static final int RECIPES_COLUMNS = 4;
    private static final int RECIPES_ROWS = 3;
    private static final int SCROLLER_FULL_HEIGHT = 54;
    private static final int RECIPES_X = 52;
    private static final int RECIPES_Y = 14;

    private float scrollOffs;
    private boolean scrolling;
    private int startIndex;
    private boolean displayRecipes;

    public JewelersTableScreen(JewelersTableMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        menu.registerUpdateListener(this::containerChanged);
        --this.titleLabelY;
    }

    @Override
    public void render(GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
        super.render(gui, mouseX, mouseY, partialTick);
        this.renderTooltip(gui, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics gui, float partialTick, int mouseX, int mouseY) {
        this.renderBackground(gui);
        int i = this.leftPos;
        int j = this.topPos;
        gui.blit(TEXTURE, i, j, 0, 0, this.imageWidth, this.imageHeight);

        int k = (int) (41.0F * this.scrollOffs);
        gui.blit(TEXTURE, i + 119, j + 15 + k, 176 + (this.isScrollBarActive() ? 0 : SCROLLER_WIDTH), 0, SCROLLER_WIDTH, SCROLLER_HEIGHT);

        int l = this.leftPos + RECIPES_X;
        int i1 = this.topPos + RECIPES_Y;
        int j1 = this.startIndex + RECIPES_COLUMNS * RECIPES_ROWS;
        this.renderButtons(gui, mouseX, mouseY, l, i1, j1);
        this.renderRecipes(gui, l, i1, j1);
    }

    @Override
    protected void renderTooltip(GuiGraphics gui, int x, int y) {
        super.renderTooltip(gui, x, y);
        if (this.displayRecipes) {
            int i = this.leftPos + RECIPES_X;
            int j = this.topPos + RECIPES_Y;
            int k = this.startIndex + RECIPES_COLUMNS * RECIPES_ROWS;
            List<JewelersTableMenu.Option> list = this.menu.getOptions();

            for (int l = this.startIndex; l < k && l < this.menu.getNumOptions(); ++l) {
                int i1 = l - this.startIndex;
                int j1 = i + i1 % RECIPES_COLUMNS * 16;
                int k1 = j + i1 / RECIPES_COLUMNS * 18 + 2;
                if (x >= j1 && x < j1 + 16 && y >= k1 && y < k1 + 18) {
                    JewelersTableMenu.Option option = list.get(l);
                    ItemStack stack = option.result().stack();
                    List<Component> tooltip = new ArrayList<>(Screen.getTooltipFromItem(this.minecraft, stack));
                    ChatFormatting costColor = this.menu.isOptionAffordable(l) ? ChatFormatting.GREEN : ChatFormatting.RED;
                    tooltip.add(Component.translatable("tooltip.bejeweled.jewelers_table_cost", option.result().cost())
                            .withStyle(costColor));
                    gui.renderTooltip(this.font, tooltip, stack.getTooltipImage(), stack, x, y);
                }
            }
        }
    }

    private void renderButtons(GuiGraphics gui, int mouseX, int mouseY, int x, int y, int lastVisibleIndex) {
        for (int i = this.startIndex; i < lastVisibleIndex && i < this.menu.getNumOptions(); ++i) {
            int j = i - this.startIndex;
            int k = x + j % RECIPES_COLUMNS * 16;
            int row = j / RECIPES_COLUMNS;
            int y1 = y + row * 18 + 2;

            // Sprite sheet rows below the background: 0=normal, 1=selected, 2=hover, 3=disabled.
            int spriteY = this.imageHeight;
            if (!this.menu.isOptionAffordable(i)) {
                spriteY += 54;
            } else if (i == this.menu.getSelectedOptionIndex()) {
                spriteY += 18;
            } else if (mouseX >= k && mouseY >= y1 && mouseX < k + 16 && mouseY < y1 + 18) {
                spriteY += 36;
            }

            gui.blit(TEXTURE, k, y1 - 1, 0, spriteY, 16, 18);
        }
    }

    private void renderRecipes(GuiGraphics gui, int x, int y, int startIndex) {
        List<JewelersTableMenu.Option> list = this.menu.getOptions();

        for (int i = this.startIndex; i < startIndex && i < this.menu.getNumOptions(); ++i) {
            int j = i - this.startIndex;
            int k = x + j % RECIPES_COLUMNS * 16;
            int row = j / RECIPES_COLUMNS;
            int y1 = y + row * 18 + 2;
            gui.renderItem(list.get(i).result().stack(), k, y1);
            if (!this.menu.isOptionAffordable(i)) {
                gui.blit(UNAFFORDABLE_OVERLAY, k, y1, 0, 0, 16, 16, 16, 16);
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        this.scrolling = false;
        if (this.displayRecipes) {
            int i = this.leftPos + RECIPES_X;
            int j = this.topPos + RECIPES_Y;
            int k = this.startIndex + RECIPES_COLUMNS * RECIPES_ROWS;

            for (int l = this.startIndex; l < k; ++l) {
                int i1 = l - this.startIndex;
                double d0 = mouseX - (i + i1 % RECIPES_COLUMNS * 16);
                double d1 = mouseY - (j + i1 / RECIPES_COLUMNS * 18);
                if (d0 >= 0.0D && d1 >= 0.0D && d0 < 16.0D && d1 < 18.0D
                        && this.menu.isOptionAffordable(l)
                        && this.menu.clickMenuButton(this.minecraft.player, l)) {
                    Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_STONECUTTER_SELECT_RECIPE, 1.0F));
                    this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, l);
                    return true;
                }
            }

            i = this.leftPos + 119;
            j = this.topPos + 9;
            if (mouseX >= i && mouseX < i + 12 && mouseY >= j && mouseY < j + 54) {
                this.scrolling = true;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (this.scrolling && this.isScrollBarActive()) {
            int i = this.topPos + RECIPES_Y;
            int j = i + SCROLLER_FULL_HEIGHT;
            this.scrollOffs = ((float) mouseY - i - 7.5F) / (j - i - 15.0F);
            this.scrollOffs = Mth.clamp(this.scrollOffs, 0.0F, 1.0F);
            this.startIndex = (int) (this.scrollOffs * this.getOffscreenRows() + 0.5D) * RECIPES_COLUMNS;
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (this.isScrollBarActive()) {
            int i = this.getOffscreenRows();
            float f = (float) delta / i;
            this.scrollOffs = Mth.clamp(this.scrollOffs - f, 0.0F, 1.0F);
            this.startIndex = (int) (this.scrollOffs * i + 0.5D) * RECIPES_COLUMNS;
        }
        return true;
    }

    private boolean isScrollBarActive() {
        return this.displayRecipes && this.menu.getNumOptions() > RECIPES_COLUMNS * RECIPES_ROWS;
    }

    protected int getOffscreenRows() {
        return (this.menu.getNumOptions() + RECIPES_COLUMNS - 1) / RECIPES_COLUMNS - RECIPES_ROWS;
    }

    private void containerChanged() {
        this.displayRecipes = this.menu.hasInputItem();
        if (!this.displayRecipes) {
            this.scrollOffs = 0.0F;
            this.startIndex = 0;
        }
    }
}
