// ========== GroupBashPayload.java ==========
package net.mcobsession.blisssmp.network;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.mcobsession.blisssmp.BlissSMP;

public record GroupBashPayload() implements CustomPayload {
    public static final Id<GroupBashPayload> ID =
            new Id<>(Identifier.of(BlissSMP.MOD_ID, "group_bash"));

    public static final PacketCodec<PacketByteBuf, GroupBashPayload> CODEC =
            PacketCodec.of((value, buf) -> {}, buf -> new GroupBashPayload());

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}