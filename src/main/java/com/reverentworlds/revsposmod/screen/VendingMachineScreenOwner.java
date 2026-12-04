package com.reverentworlds.revsposmod.screen;

import com.reverentworlds.revsposmod.client.gui.KeypadSpriteSheet;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import java.util.ArrayList;
import java.util.List;

public class VendingMachineScreenOwner extends AbstractContainerScreen<VendingMachineScreenHandlerOwner> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath("revsposmod", "textures/gui/vending_machine_owner.png");

    private static final int TEXTURE_WIDTH = 512;
    private static final int TEXTURE_HEIGHT = 256;

    private final List<KeypadSpriteSheet> keypadButtons = new ArrayList<>();

    // For owner to code da vending machine
    private int clickCount = 0;
    private boolean priceCodingActivated = false;
    private boolean showPriceCodingBanner = false;
    private long priceCodingStartTime = 0L;
    private static final long PRICE_CODING_DISPLAY_MS = 3000L; // 3 seconds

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
        if (this.showPriceCodingBanner) {
            long elapsed = Util.getMillis() - this.priceCodingStartTime;

            if (elapsed < PRICE_CODING_DISPLAY_MS) {
                int boxLeft = this.leftPos + 420;
                int boxRight = this.leftPos + 475;
                int boxBottom = this.topPos + 91;
                int boxWidth = boxRight - boxLeft;

                Component message = Component.literal("Price Coding Activated");
                List<net.minecraft.util.FormattedCharSequence> lines = this.font.split(message, boxWidth);

                int lineHeight = this.font.lineHeight;
                int startY = boxBottom - (lines.size() * lineHeight);

                for (int i = 0; i < lines.size(); i++) {
                    guiGraphics.drawString(
                            this.font,
                            lines.get(i),
                            boxLeft,
                            startY + (i * lineHeight),
                            0x55FF55, // Bright green text color
                            false
                    );
                }
            } else {
                // Only hide the 3-second popup, priceCodingMode remains true
                this.showPriceCodingBanner = false;
            }
        }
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

    @Override
    protected void init() {
        super.init();
        this.keypadButtons.clear();

        // Make Keypad Buttons

        int startX = 418;    // X offset of Button 1 from GUI top-left
        int startY = 112;     // Y offset of Button 1 from GUI top-left
        int stepX = 22;      // Horizontal spacing between buttons
        int stepY = 19;      // Vertical spacing between buttons
        int btnWidth = 15;   // Button width in pixels
        int btnHeight = 15;  // Button height in pixels

        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 3; col++) {
                int id = (row * 3) + col + 1; // IDs 1 through 12
                int guiX = startX + (col * stepX);
                int guiY = startY + (row * stepY);

                KeypadSpriteSheet btn = new KeypadSpriteSheet(
                        id,
                        this.leftPos + guiX,
                        this.topPos + guiY,
                        btnWidth,
                        btnHeight,
                        TEXTURE,
                        guiX, // x coordinate on PNG
                        guiY, // y coordinate on PNG
                        512,  // Full PNG width
                        256,  // Full PNG height
                        this::onKeypadButtonPressed
                );

                this.keypadButtons.add(btn);
                this.addRenderableWidget(btn);
            }
        }
        // Make Dispense button: (415, 223) to (480, 243) | width 65, height 20
        int dispenseX = 415;
        int dispenseY = 223;
        int dispenseWidth = 65;
        int dispenseHeight = 20;

        KeypadSpriteSheet dispenseBtn = new KeypadSpriteSheet(
                13,
                this.leftPos + dispenseX,
                this.topPos + dispenseY,
                dispenseWidth,
                dispenseHeight,
                TEXTURE,
                dispenseX, // U coordinate on PNG
                dispenseY, // V coordinate on PNG
                TEXTURE_WIDTH,
                TEXTURE_HEIGHT,
                this::onKeypadButtonPressed
        );
        this.keypadButtons.add(dispenseBtn);
        this.addRenderableWidget(dispenseBtn);
    }

    private void onKeypadButtonPressed(int buttonId) {
        // Highlight the clicked button (1-12) on the client
        for (KeypadSpriteSheet btn : this.keypadButtons) {
            btn.setSelected(btn.getButtonId() == buttonId);
        }

        // Counter to turn on price coding mode when Dispense is pressed 3 times and no item is in the payment slot, or dispense items like a customer.
        boolean isPaymentSlotEmpty = !this.menu.getSlot(12).hasItem();
        if (buttonId == 13 && isPaymentSlotEmpty) {
            this.clickCount++;
            if (this.clickCount >= 3) {
                this.priceCodingActivated = true;
                this.showPriceCodingBanner = true;
                this.priceCodingStartTime = Util.getMillis();
                this.clickCount = 0; // Reset counter after triggering
            }
        } else {
            this.clickCount = 0;
            onDispensePressed();
        }

        // Send buttonId (1-12) to VendingMachineScreenHandlerOwner#clickMenuButton
        if (this.minecraft != null && this.minecraft.gameMode != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, buttonId);
        }
    }

    private void onDispensePressed() {
        if (this.minecraft != null && this.minecraft.gameMode != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 13);
        }
    }
}