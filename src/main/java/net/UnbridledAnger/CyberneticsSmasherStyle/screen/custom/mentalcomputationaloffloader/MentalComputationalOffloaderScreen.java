package net.UnbridledAnger.CyberneticsSmasherStyle.screen.custom.mentalcomputationaloffloader;

import com.mojang.blaze3d.systems.RenderSystem;
import net.UnbridledAnger.CyberneticsSmasherStyle.SmasherStyle;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class MentalComputationalOffloaderScreen extends AbstractContainerScreen<MentalComputationalOffloaderMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            SmasherStyle.MODID, "textures/gui/mental_computational_offloader.png");

    public MentalComputationalOffloaderScreen(MentalComputationalOffloaderMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 184;
        this.imageHeight = 163;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.pose().pushPose();
        graphics.pose().scale(0.80F, 0.80F, 1.0F);
        graphics.drawString(font,
                Component.translatable("gui.smasherstyle.mental_computational_offloader.title"),
                10, 8, 0xE6E6E6, false);
        graphics.pose().popPose();

        graphics.pose().pushPose();
        graphics.pose().scale(0.68F, 0.68F, 1.0F);
        graphics.drawString(font,
                Component.translatable("gui.smasherstyle.mental_computational_offloader.energy_slot"),
                188, 61, 0x303030, false);
        graphics.pose().popPose();

        graphics.drawString(font, playerInventoryTitle, 12, 70, 0x404040, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
