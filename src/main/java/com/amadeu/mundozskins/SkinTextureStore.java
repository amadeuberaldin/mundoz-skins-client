package com.amadeu.mundozskins;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class SkinTextureStore {

    private static final Map<String, Identifier> REGISTERED = new ConcurrentHashMap<>();

    public static Identifier loadTexture(String playerName, String textureUrl) {

        try {

            Identifier existing = REGISTERED.get(playerName.toLowerCase());

            if (existing != null) {
                return existing;
            }

            System.out.println("[MundoZ Skins Client] Baixando skin: " + textureUrl);

            InputStream inputStream = java.net.URI
                    .create(textureUrl)
                    .toURL()
                    .openStream();

            NativeImage image = NativeImage.read(inputStream);

            Identifier textureId = Identifier.fromNamespaceAndPath(
                    "mundozskins",
                    "dynamic/" + playerName.toLowerCase());

            DynamicTexture dynamicTexture = new DynamicTexture(
                    () -> "MundoZ Skin " + playerName,
                    image);

            dynamicTexture.upload();

            Minecraft.getInstance()
                    .getTextureManager()
                    .register(textureId, dynamicTexture);

            REGISTERED.put(playerName.toLowerCase(), textureId);

            System.out.println("[MundoZ Skins Client] Texture registrada: " + textureId);

            return textureId;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private SkinTextureStore() {
    }
}
