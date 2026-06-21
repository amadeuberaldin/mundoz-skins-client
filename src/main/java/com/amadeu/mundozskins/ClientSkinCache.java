package com.amadeu.mundozskins;

import net.minecraft.resources.Identifier;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ClientSkinCache {

    private static final Map<String, SkinPayload> SKINS = new ConcurrentHashMap<>();
    private static final Map<String, SkinImagePayload> IMAGE_SKINS = new ConcurrentHashMap<>();
    private static final Map<String, Identifier> TEXTURES = new ConcurrentHashMap<>();

    public static void put(SkinPayload payload) {
        String key = payload.playerName().toLowerCase();

        SKINS.put(key, payload);

        System.out.println("[MundoZ Skins Client] SkinPayload recebido como fallback: "
                + payload.playerName());

        if (TEXTURES.containsKey(key)) {
            return;
        }

        String textureUrl = SkinUrlParser.extract(payload.textureValue());

        if (textureUrl != null) {
            Identifier textureId = SkinTextureStore.loadTexture(
                    payload.playerName(),
                    textureUrl
            );

            if (textureId != null) {
                TEXTURES.put(key, textureId);
                System.out.println("[MundoZ Skins Client] Fallback texture pronta/cacheada: "
                        + payload.playerName());
                SkinRefresh.refresh(payload.playerName());
            }
        }
    }

    public static void put(SkinImagePayload payload) {
        String key = payload.playerName().toLowerCase();

        IMAGE_SKINS.put(key, payload);

        System.out.println("[MundoZ Skins Client] PNG skin recebida/cacheada: "
                + payload.playerName()
                + " | bytes="
                + payload.pngData().length
                + " | model="
                + payload.model());

        Identifier textureId = SkinImageTextureStore.loadTexture(
                payload.playerName(),
                payload.pngData()
        );

        if (textureId != null) {
            TEXTURES.put(key, textureId);
            System.out.println("[MundoZ Skins Client] PNG texture pronta/cacheada: " + payload.playerName());
        }

        SkinRefresh.refresh(payload.playerName());
    }

    public static SkinPayload get(String playerName) {
        if (playerName == null) {
            return null;
        }

        return SKINS.get(playerName.toLowerCase());
    }

    public static SkinImagePayload getImage(String playerName) {
        if (playerName == null) {
            return null;
        }

        return IMAGE_SKINS.get(playerName.toLowerCase());
    }

    public static Identifier getTexture(String playerName) {
        if (playerName == null) {
            return null;
        }

        return TEXTURES.get(playerName.toLowerCase());
    }

    private ClientSkinCache() {
    }
}
