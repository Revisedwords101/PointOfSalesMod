package com.reverentworlds.revsposmod.client.gui;

import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;

import java.util.function.IntConsumer;

public class KeypadSpriteSheet extends AbstractButton {
    private final int buttonId;
    private final ResourceLocation texture;
    private final int u;
    private final int v;
    private final int texWidth;
    private final int texHeight;
    private final IntConsumer onPress;

    private boolean isPressed = false;
    private boolean isSelected = false;

    private long selectionStartTime = 0L;
    private static final long FADE_DURATION_MS = 1500L; // 1.5 seconds
    private static final int MAX_SELECTED_ALPHA = 0x45; // Matches your original 0x4555FF55 alpha

    public KeypadSpriteSheet(int buttonId, int x, int y, int width, int height,
                             ResourceLocation texture, int u, int v,
                             int texWidth, int texHeight, IntConsumer onPress) {
        super(x, y, width, height, Component.literal(String.valueOf(buttonId)));
        this.buttonId = buttonId;
        this.texture = texture;
        this.u = u;
        this.v = v;
        this.texWidth = texWidth;
        this.texHeight = texHeight;
        this.onPress = onPress;
    }

    public int getButtonId() {
        return this.buttonId;
    }

    public void setSelected(boolean selected) {
        if (selected && !this.isSelected) {
            this.selectionStartTime = Util.getMillis();
        }
        this.isSelected = selected;
    }

    @Override
    public void onPress() {
        this.onPress.accept(this.buttonId);
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        this.isPressed = true;
        super.onClick(mouseX, mouseY);
    }

    @Override
    public void onRelease(double mouseX, double mouseY) {
        this.isPressed = false;
        super.onRelease(mouseX, mouseY);
    }

    @Override
    protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        // Draw the button sprites
        guiGraphics.blit(this.texture, this.getX(), this.getY(), this.u, this.v,
                this.width, this.height, this.texWidth, this.texHeight);

        int x1 = this.getX();
        int y1 = this.getY();
        int x2 = x1 + this.width;
        int y2 = y1 + this.height;

        if (!this.active) {
            guiGraphics.fill(x1, y1, x2, y2, 0x80000000); // Dark gray when disabled
        } else if (this.isPressed) {
            guiGraphics.fill(x1, y1, x2, y2, 0x50000000); // Darkened tint when clicked down
        } else if (this.isSelected) {
            long elapsed = Util.getMillis() - this.selectionStartTime;

            if (elapsed < FADE_DURATION_MS) {
                // Smoothly fade green via alpha from 0x45 (69) down to 0
                float progress = 1.0f - ((float) elapsed / FADE_DURATION_MS);
                int alpha = (int) (MAX_SELECTED_ALPHA * progress);
                int fadingGreen = FastColor.ARGB32.color(alpha, 0x55, 0xFF, 0x55);

                guiGraphics.fill(x1, y1, x2, y2, fadingGreen);
            } else {
                this.isSelected = false;
                this.isPressed = false;
                guiGraphics.fill(x1, y1, x2, y2, 0x80000000); // Dark gray when disabled
            }
        } else if (this.isHoveredOrFocused()) {
            guiGraphics.fill(x1, y1, x2, y2, 0x40FFFFFF); // Light white glow on hover
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        this.defaultButtonNarrationText(output);
    }
}
