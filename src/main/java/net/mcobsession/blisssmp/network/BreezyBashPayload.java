// ========== BreezyBashPayload.java ==========
package net.mcobsession.blisssmp.network;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.mcobsession.blisssmp.BlissSMP;

public record BreezyBashPayload(int entityId) implements CustomPayload {
    public static final Id<BreezyBashPayload> ID =
            new Id<>(Identifier.of(BlissSMP.MOD_ID, "breezy_bash"));

    public static final PacketCodec<PacketByteBuf, BreezyBashPayload> CODEC =
            PacketCodec.of(
                    (value, buf) -> buf.writeInt(value.entityId),
                    buf -> new BreezyBashPayload(buf.readInt())
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
