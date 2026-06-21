package com.amadeu.mundozskins;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SkinImagePayload(
        String playerName,
        byte[] pngData,
        String model
) implements CustomPacketPayload {

    public static final int MAX_PNG_SIZE = 262144;

    public static final Type<SkinImagePayload> TYPE =
            new Type<>(MundoZSkinPackets.SEND_SKIN_IMAGE);

    public static final StreamCodec<RegistryFriendlyByteBuf, SkinImagePayload> CODEC =
            StreamCodec.of(
                    SkinImagePayload::write,
                    SkinImagePayload::read
            );

    private static SkinImagePayload read(RegistryFriendlyByteBuf buf) {
        return new SkinImagePayload(
                buf.readUtf(),
                buf.readByteArray(MAX_PNG_SIZE),
                buf.readUtf()
        );
    }

    private static void write(RegistryFriendlyByteBuf buf, SkinImagePayload payload) {
        buf.writeUtf(payload.playerName());
        buf.writeByteArray(payload.pngData());
        buf.writeUtf(payload.model());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
