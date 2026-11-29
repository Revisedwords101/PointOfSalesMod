package com.reverentworlds.revsposmod.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.reverentworlds.revsposmod.block.VendingMachineBlock;
import com.reverentworlds.revsposmod.client.model.VendingMachineModel;
import com.reverentworlds.revsposmod.entity.VendingMachineBlockEntity;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

public class VendingMachineRenderer implements BlockEntityRenderer<VendingMachineBlockEntity> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            "revsposmod", "textures/entity/vending_machine.png");

    private final VendingMachineModel model;

    public VendingMachineRenderer(BlockEntityRendererProvider.Context context) {
        this.model = new VendingMachineModel(context.bakeLayer(VendingMachineModel.LAYER_LOCATION));
    }

    @Override
    public void render(VendingMachineBlockEntity blockEntity, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        poseStack.pushPose();

        // Center and flip Blockbench coordinates
        poseStack.translate(0.5D, 1.5D, 0.5D);
        poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));

        int light = packedLight;
        if (blockEntity.getLevel() != null) {
            BlockPos pos = blockEntity.getBlockPos();
            int front = LevelRenderer.getLightColor(blockEntity.getLevel(), pos.relative(blockEntity.getBlockState().getValue(VendingMachineBlock.FACING)));
            int top = LevelRenderer.getLightColor(blockEntity.getLevel(), pos.above(2));
            light = Math.max(front, top);
        }

        VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        this.model.renderToBuffer(poseStack, vertexConsumer, packedLight, packedOverlay, -1);

        poseStack.popPose();
    }

    // Possible fix for 2-block high vending machine vanishing when bottom half is off screen
    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox(VendingMachineBlockEntity blockEntity) {
        net.minecraft.core.BlockPos pos = blockEntity.getBlockPos();
        return new net.minecraft.world.phys.AABB(
                pos.getX() - 0.5, pos.getY(), pos.getZ() - 0.5,
                pos.getX() + 1.5, pos.getY() + 2.5, pos.getZ() + 1.5
        );
    }
}