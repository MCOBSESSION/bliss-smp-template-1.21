package net.mcobsession.blisssmp.network;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.mcobsession.blisssmp.BlissSMP;

public record DashPayload() implements CustomPayload {
    public static final Id<DashPayload> ID =
            new Id<>(Identifier.of(BlissSMP.MOD_ID, "dash"));

    public static final PacketCodec<PacketByteBuf, DashPayload> CODEC =
            PacketCodec.of((value, buf) -> {}, buf -> new DashPayload());

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
