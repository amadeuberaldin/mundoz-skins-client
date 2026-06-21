package com.amadeu.mundozskins;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import net.minecraft.client.Minecraft;

public class LauncherSkinTest {

    public static void test() {

        try {
            Minecraft mc = Minecraft.getInstance();
            GameProfile profile = mc.getGameProfile();

            System.out.println("[MundoZ Skins Client] ===== TESTE PROFILE =====");
            System.out.println("[MundoZ Skins Client] Nome launcher: " + profile.name());
            System.out.println("[MundoZ Skins Client] UUID launcher: " + profile.id());

            var textures = profile.properties().get("textures");

            System.out.println("[MundoZ Skins Client] Textures encontradas: " + textures.size());

            for (Property property : textures) {
                System.out.println("[MundoZ Skins Client] Texture name: " + property.name());
                System.out.println("[MundoZ Skins Client] Texture value tamanho: " + property.value().length());
                System.out.println("[MundoZ Skins Client] Texture tem assinatura: " + property.hasSignature());

                if (property.signature() != null) {
                    System.out.println("[MundoZ Skins Client] Texture signature tamanho: " + property.signature().length());
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
