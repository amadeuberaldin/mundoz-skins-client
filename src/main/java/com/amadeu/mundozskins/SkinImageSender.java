package com.amadeu.mundozskins;

import com.mojang.blaze3d.platform.NativeImage;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;

public class SkinImageSender {

    private static boolean sent = false;

    public static void reset() {
        sent = false;
    }

    public static boolean hasSent() {
        return sent;
    }

    public static boolean sendOwnSkinImage() {
        try {
            Minecraft mc = Minecraft.getInstance();
            LocalPlayer player = mc.player;

            if (mc == null || player == null) {
                return false;
            }

            PlayerSkin skin = player.getSkin();
            Identifier textureId = skin.body().texturePath();

            AbstractTexture texture = mc.getTextureManager().getTexture(textureId);

            NativeImage image = extractNativeImage(texture);

            if (image == null) {
                System.out.println("[MundoZ Skins Client] PNG sender: não conseguiu extrair NativeImage de "
                        + texture.getClass().getName());
                return false;
            }

            Path tempFile = Files.createTempFile("mundoz-own-skin-", ".png");

            image.writeToFile(tempFile);

            byte[] pngData = Files.readAllBytes(tempFile);

            Files.deleteIfExists(tempFile);

            ClientPlayNetworking.send(
                    new SkinImagePayload(
                            player.getGameProfile().name(),
                            pngData,
                            skin.model().name()
                    )
            );

            sent = true;

            System.out.println("[MundoZ Skins Client] PNG skin enviada: "
                    + player.getGameProfile().name()
                    + " | bytes="
                    + pngData.length
                    + " | source="
                    + texture.getClass().getName());

            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private static NativeImage extractNativeImage(AbstractTexture texture) {
        if (texture instanceof DynamicTexture dynamicTexture) {
            return dynamicTexture.getPixels();
        }

        NativeImage customSkinLoaderImage = extractCustomSkinLoaderImage(texture);

        if (customSkinLoaderImage != null) {
            return customSkinLoaderImage;
        }

        return null;
    }

    private static NativeImage extractCustomSkinLoaderImage(AbstractTexture texture) {
        try {
            Class<?> textureClass = texture.getClass();

            if (!textureClass.getName().equals("customskinloader.fake.texture.FakeHttpTexture$V2")) {
                return null;
            }

            Field imageField = textureClass.getDeclaredField("image");
            imageField.setAccessible(true);

            Object fakeNativeImage = imageField.get(texture);

            if (fakeNativeImage == null) {
                return null;
            }

            Method getImageMethod = fakeNativeImage.getClass().getMethod("getImage");

            Object nativeImage = getImageMethod.invoke(fakeNativeImage);

            if (nativeImage instanceof NativeImage image) {
                return image;
            }

        } catch (Exception e) {
            System.out.println("[MundoZ Skins Client] Falha ao ler imagem do CustomSkinLoader: "
                    + e.getClass().getSimpleName()
                    + ": "
                    + e.getMessage());
        }

        return null;
    }

    private SkinImageSender() {
    }
}
