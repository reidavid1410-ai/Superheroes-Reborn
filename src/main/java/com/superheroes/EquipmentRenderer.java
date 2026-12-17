package com.superheroes;

import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;

public class EquipmentRenderer extends LivingEntityFeatureRenderer<
        PlayerEntityRenderState,
        PlayerEntityModel
> {

    public EquipmentRenderer(
            FeatureRendererContext<
                    PlayerEntityRenderState,
                    PlayerEntityModel
            > context
    ) {
        super(context);
    }

    @Override
    public void render(
            net.minecraft.client.util.math.MatrixStack matrices,
            net.minecraft.client.render.VertexConsumerProvider vertexConsumers,
            int light,
            PlayerEntityRenderState state,
            float limbAngle,
            float limbDistance
    ) {
        // Aquí dibujaremos el reactor ARC y los lanzatelarañas.
    }
}
