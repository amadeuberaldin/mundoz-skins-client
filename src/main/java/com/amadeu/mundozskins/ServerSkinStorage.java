package com.amadeu.mundozskins;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public class ServerSkinStorage {

    private static final String ROOT_FOLDER = "mundoz-skins/cache";

    public static void save(MinecraftServer server, SkinImagePayload payload) {
        try {
            Path dir = getCacheDir(server);
            Files.createDirectories(dir);

            String key = safeKey(payload.playerName());

            Files.write(dir.resolve(key + ".png"), payload.pngData());

            String json = "{\n"
                    + "  \"playerName\": \"" + escape(payload.playerName()) + "\",\n"
                    + "  \"model\": \"" + escape(payload.model()) + "\"\n"
                    + "}\n";

            Files.writeString(dir.resolve(key + ".json"), json, StandardCharsets.UTF_8);

            System.out.println("[MundoZ Skins Server] PNG skin salva em disco: "
                    + payload.playerName());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void loadAll(MinecraftServer server, Map<String, SkinImagePayload> cache) {
        try {
            Path dir = getCacheDir(server);

            if (!Files.isDirectory(dir)) {
                return;
            }

            try (var stream = Files.list(dir)) {
                stream.filter(path -> path.toString().endsWith(".png"))
                        .forEach(path -> loadOne(path, cache));
            }

            System.out.println("[MundoZ Skins Server] Skins PNG carregadas do disco: "
                    + cache.size());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void loadOne(Path pngPath, Map<String, SkinImagePayload> cache) {
        try {
            String fileName = pngPath.getFileName().toString();
            String key = fileName.substring(0, fileName.length() - ".png".length());

            Path jsonPath = pngPath.resolveSibling(key + ".json");

            if (!Files.exists(jsonPath)) {
                return;
            }

            String json = Files.readString(jsonPath, StandardCharsets.UTF_8);

            String playerName = readJsonValue(json, "playerName");
            String model = readJsonValue(json, "model");

            if (playerName == null || model == null) {
                return;
            }

            byte[] pngData = Files.readAllBytes(pngPath);

            SkinImagePayload payload = new SkinImagePayload(
                    playerName,
                    pngData,
                    model
            );

            cache.put(playerName.toLowerCase(), payload);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static Path getCacheDir(MinecraftServer server) {
        return server.getWorldPath(LevelResource.ROOT).resolve(ROOT_FOLDER);
    }

    private static String safeKey(String playerName) {
        return playerName.toLowerCase().replaceAll("[^a-z0-9_\\-]", "_");
    }

    private static String escape(String text) {
        return text.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static String readJsonValue(String json, String key) {
        String pattern = "\"" + key + "\"";
        int keyIndex = json.indexOf(pattern);

        if (keyIndex < 0) {
            return null;
        }

        int colon = json.indexOf(':', keyIndex);
        int firstQuote = json.indexOf('"', colon + 1);
        int secondQuote = json.indexOf('"', firstQuote + 1);

        if (colon < 0 || firstQuote < 0 || secondQuote < 0) {
            return null;
        }

        return json.substring(firstQuote + 1, secondQuote);
    }

    private ServerSkinStorage() {
    }
}
