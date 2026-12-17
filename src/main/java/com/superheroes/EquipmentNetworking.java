
package com.superheroes;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class EquipmentNetworking {

    public record OpenEquipmentPayload() implements CustomPayload {

        public static final Id<OpenEquipmentPayload> ID =
                new Id<>(Identifier.of(
                        SuperheroesMod.MOD_ID,
                        "open_equipment"
                ));

        public static final PacketCodec<RegistryByteBuf, OpenEquipmentPayload> CODEC =
                PacketCodec.unit(new OpenEquipmentPayload());

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public static void initialize() {

        PayloadTypeRegistry.playC2S().register(
                OpenEquipmentPayload.ID,
                OpenEquipmentPayload.CODEC
        );

        ServerPlayNetworking.registerGlobalReceiver(
                OpenEquipmentPayload.ID,
                (payload, context) -> {
                    context.player().openHandledScreen(
                            new SimpleNamedScreenHandlerFactory(
                                    (syncId, inventory, player) ->
                                            new EquipmentScreenHandler(
                                                    syncId,
                                                    inventory,
                                                    new SimpleInventory(2)
                                            ),
                                    Text.literal("SUPERHEROES REBORN")
                            )
                    );
                }
        );
    }
}
