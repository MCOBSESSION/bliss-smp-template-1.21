package net.mcobsession.blisssmp.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record AbilityUsePayload() implements CustomPayload {

    public static final CustomPayload.Id<AbilityUsePayload> ID =
            new CustomPayload.Id<>(Identifier.of("blisssmp", "ability_use"));

    public static final PacketCodec<RegistryByteBuf, AbilityUsePayload> CODEC =
            PacketCodec.of((value, buf) -> {}, buf -> new AbilityUsePayload());

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}