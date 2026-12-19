package com.superheroes.swing;

import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public final class SwingNetworking {
    private SwingNetworking() {
    }

    public record StartPayload(
            int swingId, BlockPos block,
            double x, double y, double z, double ropeLength
    ) implements CustomPayload {
        public static final CustomPayload.Id<StartPayload> ID =
                new CustomPayload.Id<>(
                        Identifier.of("superheroes_reborn", "web_swing_start")
                );

        public static final PacketCodec<RegistryByteBuf, StartPayload> CODEC =
                PacketCodec.of(
                        (payload, buf) -> {
                            buf.writeInt(payload.swingId());
                            buf.writeInt(payload.block().getX());
                            buf.writeInt(payload.block().getY());
                            buf.writeInt(payload.block().getZ());
                            buf.writeDouble(payload.x());
                            buf.writeDouble(payload.y());
                            buf.writeDouble(payload.z());
                            buf.writeDouble(payload.ropeLength());
                        },
                        buf -> new StartPayload(
                                buf.readInt(),
                                new BlockPos(
                                        buf.readInt(),
                                        buf.readInt(),
                                        buf.readInt()
                                ),
                                buf.readDouble(),
                                buf.readDouble(),
                                buf.readDouble(),
                                buf.readDouble()
                        )
                );

        @Override
        public CustomPayload.Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public record StopPayload(int swingId) implements CustomPayload {
        public static final CustomPayload.Id<StopPayload> ID =
                new CustomPayload.Id<>(
                        Identifier.of("superheroes_reborn", "web_swing_stop")
                );

        public static final PacketCodec<RegistryByteBuf, StopPayload> CODEC =
                PacketCodec.of(
                        (payload, buf) -> buf.writeInt(payload.swingId()),
                        buf -> new StopPayload(buf.readInt())
                );

        @Override
        public CustomPayload.Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public record StatePayload(
            UUID playerId, boolean active, int swingId,
            double x, double y, double z, double ropeLength
    ) implements CustomPayload {
        public static final CustomPayload.Id<StatePayload> ID =
                new CustomPayload.Id<>(
                        Identifier.of("superheroes_reborn", "web_swing_state")
                );

        public static final PacketCodec<RegistryByteBuf, StatePayload> CODEC =
                PacketCodec.of(
                        (payload, buf) -> {
                            buf.writeUuid(payload.playerId());
                            buf.writeBoolean(payload.active());
                            buf.writeInt(payload.swingId());
                            buf.writeDouble(payload.x());
                            buf.writeDouble(payload.y());
                            buf.writeDouble(payload.z());
                            buf.writeDouble(payload.ropeLength());
                        },
                        buf -> new StatePayload(
                                buf.readUuid(),
                                buf.readBoolean(),
                                buf.readInt(),
                                buf.readDouble(),
                                buf.readDouble(),
                                buf.readDouble(),
                                buf.readDouble()
                        )
                );

        @Override
        public CustomPayload.Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public static void initialize() {
        PayloadTypeRegistry.playC2S().register(
                StartPayload.ID, StartPayload.CODEC
        );
        PayloadTypeRegistry.playC2S().register(
                StopPayload.ID, StopPayload.CODEC
        );
        PayloadTypeRegistry.playS2C().register(
                StatePayload.ID, StatePayload.CODEC
        );

        ServerPlayNetworking.registerGlobalReceiver(
                StartPayload.ID,
                (payload, context) -> context.server().execute(
                        () -> WebSwingServer.handleStart(
                                context.player(), payload
                        )
                )
        );

        ServerPlayNetworking.registerGlobalReceiver(
                StopPayload.ID,
                (payload, context) -> context.server().execute(
                        () -> WebSwingServer.handleStop(
                                context.player(), payload.swingId()
                        )
                )
        );
    }
}
