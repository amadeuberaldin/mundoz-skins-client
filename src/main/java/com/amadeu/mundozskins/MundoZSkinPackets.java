package com.amadeu.mundozskins;

import net.minecraft.resources.Identifier;

public class MundoZSkinPackets {

    public static final Identifier SEND_SKIN = Identifier.fromNamespaceAndPath(
            MundoZSkinsClient.MOD_ID,
            "send_skin"
    );

    public static final Identifier SEND_SKIN_IMAGE = Identifier.fromNamespaceAndPath(
            MundoZSkinsClient.MOD_ID,
            "send_skin_image"
    );

    public static final Identifier SYNC_SKIN = Identifier.fromNamespaceAndPath(
            MundoZSkinsClient.MOD_ID,
            "sync_skin"
    );

    private MundoZSkinPackets() {
    }
}
