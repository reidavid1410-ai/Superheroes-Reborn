
package com.superheroes;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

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

    private static final Map<UUID, SimpleInventory> PLAYER_EQUIPMENT =
            new ConcurrentHashMap<>();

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
                    var player = context.player();

                    SimpleInventory equipmentInventory =
                            PLAYER_EQUIPMENT.computeIfAbsent(
                                    player.getUuid(),
                                    uuid -> new SimpleInventory(2)
                            );

                    player.openHandledScreen(
                            new SimpleNamedScreenHandlerFactory(
                                    (syncId, inventory, serverPlayer) ->
                                            new EquipmentScreenHandler(
                                                    syncId,
                                                    inventory,
                                                    equipmentInventory
                                            ),
                                    Text.literal("SUPERHEROES REBORN")
                            )
                    );
                }
        );
    }
}
