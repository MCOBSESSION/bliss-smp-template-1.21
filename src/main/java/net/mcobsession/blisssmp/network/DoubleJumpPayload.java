
// ========== DoubleJumpPayload.java ==========
package net.mcobsession.blisssmp.network;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.mcobsession.blisssmp.BlissSMP;

public record DoubleJumpPayload() implements CustomPayload {
    public static final Id<DoubleJumpPayload> ID =
            new Id<>(Identifier.of(BlissSMP.MOD_ID, "double_jump"));

    public static final PacketCodec<PacketByteBuf, DoubleJumpPayload> CODEC =
            PacketCodec.of((value, buf) -> {}, buf -> new DoubleJumpPayload());

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}