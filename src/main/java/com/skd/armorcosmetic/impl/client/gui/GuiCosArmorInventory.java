package com.skd.armorcosmetic.impl.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.armorcosmetic.ArmorCosmetic;
import com.skd.armorcosmetic.impl.ModConfigs;
import com.skd.armorcosmetic.impl.ModObjects;
import com.skd.armorcosmetic.impl.inventory.ContainerCosArmor;
import com.skd.armorcosmetic.impl.inventory.InventoryCosArmor;
import com.skd.armorcosmetic.impl.network.ModPayloads;
import com.skd.armorcosmetic.impl.network.payload.PayloadSetSkinArmor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeUpdateListener;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class GuiCosArmorInventory extends EffectRenderingInventoryScreen<ContainerCosArmor> implements RecipeUpdateListener {

    public static final ResourceLocation TEXTURE = new ResourceLocation(ArmorCosmetic.MODID, "textures/gui/cosarmorinventory.png");
    private static final ResourceLocation RECIPE_BUTTON_LOCATION = new ResourceLocation("textures/gui/recipe_button.png");
    private final RecipeBookComponent recipeBookComponent = new CosmeticRecipeBook();
    public float oldMouseX;
    public float oldMouseY;
    private boolean useMousePos;
    private boolean buttonClicked;
    private boolean widthTooNarrow;

    public GuiCosArmorInventory(ContainerCosArmor container, Inventory invPlayer, Component displayName) {
        super(container, invPlayer, Component.translatable("container.crafting"));
        titleLabelX = 97;
    }

    @Override
    protected void init() {
        super.init();
        widthTooNarrow = width < 379;
        recipeBookComponent.init(width, height, minecraft, widthTooNarrow, menu);
        leftPos = recipeBookComponent.updateScreenPosition(width, imageWidth);
        if (!ModConfigs.CosArmorDisableRecipeBook.get()) {
            addRenderableWidget(new ImageButton(leftPos + 5, height / 2 - 49, 20, 18, 0, 0, 19, RECIPE_BUTTON_LOCATION, b -> {
                recipeBookComponent.toggleVisibility();
                leftPos = recipeBookComponent.updateScreenPosition(width, imageWidth);
                ((ImageButton) b).setPosition(leftPos + 5, height / 2 - 49);
            }));
        }
        addWidget(recipeBookComponent);
        InventoryCosArmor invCosArmor = ModObjects.invMan.getCosArmorInventoryClient(minecraft.player.getUUID());
        for (int i = 0; i < 4; i++) {
            int j = 3 - i;
            addRenderableWidget(new GuiCosArmorToggleButton(leftPos + 97 + 18 * i, topPos + 61, 5, 5, Component.empty(), invCosArmor.isSkinArmor(j) ? 1 : 0, button -> {
                InventoryCosArmor inv = ModObjects.invMan.getCosArmorInventoryClient(minecraft.player.getUUID());
                inv.setSkinArmor(j, !inv.isSkinArmor(j));
                ((GuiCosArmorToggleButton) button).setState(inv.isSkinArmor(j) ? 1 : 0);
                ModPayloads.sendToServer(new PayloadSetSkinArmor(j, inv.isSkinArmor(j)));
            }, "cos.gui.tooltip.skin.off", "cos.gui.tooltip.skin.on"));
        }
        smoothTransition();
    }

    @Override
    public void containerTick() {
        super.containerTick();
        recipeBookComponent.tick();
    }

    @Override
    protected void renderLabels(PoseStack poseStack, int mouseX, int mouseY) {
        font.draw(poseStack, title, titleLabelX, titleLabelY, 4210752);
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(poseStack);
        if (recipeBookComponent.isVisible() && widthTooNarrow) {
            renderBg(poseStack, partialTick, mouseX, mouseY);
            recipeBookComponent.render(poseStack, mouseX, mouseY, partialTick);
        } else {
            super.render(poseStack, mouseX, mouseY, partialTick);
            recipeBookComponent.render(poseStack, mouseX, mouseY, partialTick);
            recipeBookComponent.renderGhostRecipe(poseStack, leftPos, topPos, false, partialTick);
        }
        renderTooltip(poseStack, mouseX, mouseY);
        recipeBookComponent.renderTooltip(poseStack, leftPos, topPos, mouseX, mouseY);
        oldMouseX = (float) mouseX;
        oldMouseY = (float) mouseY;
    }

    @Override
    protected void renderBg(PoseStack poseStack, float partialTick, int mouseX, int mouseY) {
        int i = leftPos;
        int j = topPos;
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, TEXTURE);
        this.blit(poseStack, i, j, 0, 0, imageWidth, imageHeight);
        if (useMousePos) {
            oldMouseX = (float) mouseX;
            oldMouseY = (float) mouseY;
            useMousePos = false;
        }
        InventoryScreen.renderEntityInInventory(i + 51, j + 75, 30, (float) (i + 51) - oldMouseX, (float) (j + 75 - 50) - oldMouseY, minecraft.player);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (recipeBookComponent.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        return widthTooNarrow && recipeBookComponent.isVisible() ? true : super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (buttonClicked) {
            buttonClicked = false;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int left, int top, int button) {
        boolean flag = mouseX < left || mouseY < top || mouseX >= left + imageWidth || mouseY >= top + imageHeight;
        return flag && recipeBookComponent.hasClickedOutside(mouseX, mouseY, left, top, imageWidth, imageHeight, button);
    }

    @Override
    protected boolean isHovering(int x, int y, int width, int height, double mouseX, double mouseY) {
        return !widthTooNarrow || !recipeBookComponent.isVisible() ? super.isHovering(x, y, width, height, mouseX, mouseY) : false;
    }

    @Override
    public void recipesUpdated() {
        recipeBookComponent.recipesUpdated();
    }

    @Override
    public RecipeBookComponent getRecipeBookComponent() {
        return recipeBookComponent;
    }

    private void smoothTransition() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof InventoryScreen) {
            oldMouseX = InventoryScreenAccess.getXMouse((InventoryScreen) mc.screen);
            oldMouseY = InventoryScreenAccess.getYMouse((InventoryScreen) mc.screen);
        } else if (mc.screen instanceof CreativeModeInventoryScreen) {
            useMousePos = true;
        }
    }

    /**
     * The open/closed state of the recipe book is shared with the normal inventory. When the book is disabled here it
     * stays hidden without touching that state, so the normal inventory keeps it the way the player left it.
     */
    private static class CosmeticRecipeBook extends RecipeBookComponent {

        @Override
        public boolean isVisible() {
            return !ModConfigs.CosArmorDisableRecipeBook.get() && super.isVisible();
        }

        @Override
        public void tick() {
            if (!ModConfigs.CosArmorDisableRecipeBook.get()) {
                super.tick();
            }
        }

        @Override
        public NarrationPriority narrationPriority() {
            return isVisible() ? super.narrationPriority() : NarrationPriority.NONE;
        }
    }

}
