package com.amadeu.mundozskins;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;

public class SkinSender {

    private static boolean sentOwnSkin = false;

    public static void reset() {
        sentOwnSkin = false;
    }

    public static boolean hasSentOwnSkin() {
        return sentOwnSkin;
    }

    public static boolean sendOwnSkinToServer() {

        try {
            Minecraft mc = Minecraft.getInstance();

            if (mc == null || mc.getConnection() == null) {
                return false;
            }

            GameProfile profile = mc.getGameProfile();

            if (profile == null || profile.name() == null) {
                return false;
            }

            var textures = profile.properties().get("textures");

            if (textures.isEmpty()) {
                System.out.println("[MundoZ Skins Client] Nenhuma texture encontrada ainda. Tentará novamente.");
                return false;
            }

            Property texture = textures.iterator().next();


            ClientPlayNetworking.send(new SkinPayload(
                    profile.name(),
                    texture.value(),
                    texture.hasSignature() ? texture.signature() : ""
            ));

            sentOwnSkin = true;

            System.out.println("[MundoZ Skins Client] Skin enviada ao servidor: " + profile.name());

            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private SkinSender() {
    }
}
