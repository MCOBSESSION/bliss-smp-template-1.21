package net.mcobsession.blisssmp.network;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.mcobsession.blisssmp.BlissSMP;

public record CooldownSyncPayload(String ability, int secondsRemaining) implements CustomPayload {
    public static final Id<CooldownSyncPayload> ID =
            new Id<>(Identifier.of(BlissSMP.MOD_ID, "cooldown_sync"));

    public static final PacketCodec<PacketByteBuf, CooldownSyncPayload> CODEC =
            PacketCodec.of(
                    (value, buf) -> {
                        buf.writeString(value.ability);
                        buf.writeInt(value.secondsRemaining);
                    },
                    buf -> new CooldownSyncPayload(buf.readString(), buf.readInt())
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}