
package com.superheroes.mixin;

import com.superheroes.Mark3ArmorRegistry;
import com.superheroes.SuperheroesClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityModel.class)
public class PlayerModelMixin {

    @Inject(
        method = "setAngles",
        at = @At("TAIL")
    )
    private void superheroes$animateIronManFlight(
            LivingEntity entity,
            float limbAngle,
            float limbDistance,
            float animationProgress,
            float headYaw,
            float headPitch,
            CallbackInfo ci
    ) {
        MinecraftClient client = MinecraftClient.getInstance();

        // Solo animar al jugador local.
        if (client.player == null || entity != client.player) {
            return;
        }

        // Comprobar que lleva equipada la pechera Mark 3.
        if (!entity.getEquippedStack(EquipmentSlot.CHEST)
                .isOf(Mark3ArmorRegistry.MARK3_CHESTPLATE)) {
            return;
        }

        if (!SuperheroesClient.isFlightEnabled()) {
            return;
        }

        PlayerEntityModel<?> model =
                (PlayerEntityModel<?>)(Object)this;

        if (SuperheroesClient.isFastFlight()) {

            // Postura inclinada hacia delante.
            model.body.pitch = -0.55F;

            model.rightArm.pitch = -1.15F;
            model.leftArm.pitch = -1.15F;

            model.rightArm.roll = -0.12F;
            model.leftArm.roll = 0.12F;

            model.rightLeg.pitch = 0.65F;
            model.leftLeg.pitch = 0.65F;

        } else {

            // Postura vertical durante la suspensión.
            model.body.pitch = 0.0F;

            model.rightArm.pitch = -0.35F;
            model.leftArm.pitch = -0.35F;

            model.rightArm.roll = -0.08F;
            model.leftArm.roll = 0.08F;

            model.rightLeg.pitch = 0.12F;
            model.leftLeg.pitch = 0.12F;
        }
    }
}
