package com.amadeu.mundozskins;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SkinPayload(
        String playerName,
        String textureValue,
        String textureSignature
) implements CustomPacketPayload {

    public static final Type<SkinPayload> TYPE =
            new Type<>(MundoZSkinPackets.SEND_SKIN);

    public static final StreamCodec<RegistryFriendlyByteBuf, SkinPayload> CODEC =
            StreamCodec.of(
                    SkinPayload::write,
                    SkinPayload::read
            );

    private static SkinPayload read(RegistryFriendlyByteBuf buf) {

        return new SkinPayload(
                buf.readUtf(),
                buf.readUtf(),
                buf.readUtf()
        );
    }

    private static void write(RegistryFriendlyByteBuf buf, SkinPayload payload) {

        buf.writeUtf(payload.playerName());
        buf.writeUtf(payload.textureValue());
        buf.writeUtf(payload.textureSignature());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
