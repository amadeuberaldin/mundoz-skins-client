package com.amadeu.mundozskins;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.io.ByteArrayInputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class SkinImageTextureStore {

    private static final Map<String, Identifier> REGISTERED = new ConcurrentHashMap<>();

    public static Identifier loadTexture(String playerName, byte[] pngData) {
        try {
            String key = playerName.toLowerCase();

            Identifier old = REGISTERED.get(key);
            if (old != null) {
                Minecraft.getInstance().getTextureManager().release(old);
            }

            NativeImage image = NativeImage.read(new ByteArrayInputStream(pngData));

            Identifier textureId = Identifier.fromNamespaceAndPath(
                    "mundozskins",
                    "image/" + key
            );

            DynamicTexture dynamicTexture = new DynamicTexture(
                    () -> "MundoZ Image Skin " + playerName,
                    image
            );

            dynamicTexture.upload();

            Minecraft.getInstance().getTextureManager().register(textureId, dynamicTexture);

            REGISTERED.put(key, textureId);

            System.out.println("[MundoZ Skins Client] PNG skin registrada: "
                    + playerName + " | " + image.getWidth() + "x" + image.getHeight());

            return textureId;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private SkinImageTextureStore() {
    }
}
