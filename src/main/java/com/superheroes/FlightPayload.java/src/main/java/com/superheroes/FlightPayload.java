package com.superheroes;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record FlightPayload() implements CustomPayload {

    public static final CustomPayload.Id<FlightPayload> ID =
            new CustomPayload.Id<>(
                    Identifier.of(SuperheroesMod.MOD_ID, "toggle_flight")
            );

    public static final PacketCodec<RegistryByteBuf, FlightPayload> CODEC =
            PacketCodec.unit(new FlightPayload());

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
