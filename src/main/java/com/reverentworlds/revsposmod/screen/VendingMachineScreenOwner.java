package com.reverentworlds.revsposmod.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class VendingMachineScreenOwner extends AbstractContainerScreen<VendingMachineScreenHandlerOwner> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath("revsposmod", "textures/gui/vending_machine_owner.png");

    private static final int TEXTURE_WIDTH = 512;
    private static final int TEXTURE_HEIGHT = 256;

    public VendingMachineScreenOwner(VendingMachineScreenHandlerOwner menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 512;
        this.imageHeight = 256;
    }

    //Scale to stop clipping when GUI < 3
    private float getGuiScaleFactor() {
        float padding = 16.0F;
        float scaleX = (this.width - padding) / (float) this.imageWidth;
        float scaleY = (this.height - padding) / (float) this.imageHeight;
        return Math.min(1.0F, Math.min(scaleX, scaleY));
    }

    private double toScaledX(double mouseX) {
        float scale = getGuiScaleFactor();
        if (scale >= 1.0F) return mouseX;
        double centerX = this.width / 2.0;
        return (mouseX - centerX) / scale + centerX;
    }

    private double toScaledY(double mouseY) {
        float scale = getGuiScaleFactor();
        if (scale >= 1.0F) return mouseY;
        double centerY = this.height / 2.0;
        return (mouseY - centerY) / scale + centerY;
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        guiGraphics.blit(
                TEXTURE,
                this.leftPos, this.topPos,
                0, 0,
                this.imageWidth, this.imageHeight,
                TEXTURE_WIDTH, TEXTURE_HEIGHT
        );
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        // Leave empty so vanilla labels don't overlap your artwork
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        float scale = getGuiScaleFactor();
        if (scale < 1.0F) {
            int centerX = this.width / 2;
            int centerY = this.height / 2;

            int scaledMouseX = Math.round((mouseX - centerX) / scale + centerX);
            int scaledMouseY = Math.round((mouseY - centerY) / scale + centerY);

            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(centerX, centerY, 0);
            guiGraphics.pose().scale(scale, scale, 1.0F);
            guiGraphics.pose().translate(-centerX, -centerY, 0);

            super.render(guiGraphics, scaledMouseX, scaledMouseY, partialTick);

            guiGraphics.pose().popPose();
            this.renderTooltip(guiGraphics, scaledMouseX, scaledMouseY);
        } else {
            super.render(guiGraphics, mouseX, mouseY, partialTick);
            this.renderTooltip(guiGraphics, mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return super.mouseClicked(toScaledX(mouseX), toScaledY(mouseY), button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        return super.mouseReleased(toScaledX(mouseX), toScaledY(mouseY), button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        float scale = getGuiScaleFactor();
        return super.mouseDragged(toScaledX(mouseX), toScaledY(mouseY), button, dragX / scale, dragY / scale);
    }
}