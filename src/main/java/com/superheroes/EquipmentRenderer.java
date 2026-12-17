
package com.superheroes;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;

public class EquipmentRenderer extends FeatureRenderer<
        AbstractClientPlayerEntity,
        PlayerEntityModel<AbstractClientPlayerEntity>
> {

    public EquipmentRenderer(
            FeatureRendererContext<
                    AbstractClientPlayerEntity,
                    PlayerEntityModel<AbstractClientPlayerEntity>
            > context
    ) {
        super(context);
    }

    @Override
    public void render(
            MatrixStack matrices,
            VertexConsumerProvider vertexConsumers,
            int light,
            AbstractClientPlayerEntity player,
            float limbAngle,
            float limbDistance,
            float tickDelta,
            float animationProgress,
            float headYaw,
            float headPitch
    ) {
        PlayerEntityModel<AbstractClientPlayerEntity> model =
                getContextModel();

        if (EquipmentVisuals.hasArcReactor(player.getUuid())) {
            renderAttachedItem(
                    player,
                    new ItemStack(ModItems.ARC_REACTOR),
                    model.body,
                    matrices,
                    vertexConsumers,
                    light,
                    0.0F, 0.15F, -0.14F,
                    0.35F
            );
        }

        if (EquipmentVisuals.hasWebShooters(player.getUuid())) {
            renderAttachedItem(
                    player,
                    new ItemStack(ModItems.WEB_SHOOTERS),
                    model.rightArm,
                    matrices,
                    vertexConsumers,
                    light,
                    0.0F, 0.55F, -0.04F,
                    0.20F
            );

            renderAttachedItem(
                    player,
                    new ItemStack(ModItems.WEB_SHOOTERS),
                    model.leftArm,
                    matrices,
                    vertexConsumers,
                    light,
                    0.0F, 0.55F, -0.04F,
                    0.20F
            );
        }
    }

    private void renderAttachedItem(
            AbstractClientPlayerEntity player,
            ItemStack stack,
            ModelPart part,
            MatrixStack matrices,
            VertexConsumerProvider vertexConsumers,
            int light,
            float x,
            float y,
            float z,
            float scale
    ) {
        matrices.push();

        part.rotate(matrices);
        matrices.translate(x, y, z);
        matrices.scale(scale, scale, scale);

        ItemRenderer renderer =
                MinecraftClient.getInstance().getItemRenderer();

        renderer.renderItem(
                player,
                stack,
                ModelTransformationMode.FIXED,
                false,
                matrices,
                vertexConsumers,
                player.getWorld(),
                light,
                OverlayTexture.DEFAULT_UV,
                player.getId()
        );

        matrices.pop();
    }
}
