package com.amadeu.mundozskins;

import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class MundoZSkinsServer implements DedicatedServerModInitializer {

    private static final Map<String, SkinPayload> SKIN_CACHE = new ConcurrentHashMap<>();
    private static final Map<String, SkinImagePayload> IMAGE_SKIN_CACHE = new ConcurrentHashMap<>();

    @Override
    public void onInitializeServer() {

        PayloadTypeRegistry.serverboundPlay().register(SkinPayload.TYPE, SkinPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(SkinPayload.TYPE, SkinPayload.CODEC);

        PayloadTypeRegistry.serverboundPlay().register(SkinImagePayload.TYPE, SkinImagePayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(SkinImagePayload.TYPE, SkinImagePayload.CODEC);

        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            ServerSkinStorage.loadAll(server, IMAGE_SKIN_CACHE);
        });

        ServerPlayNetworking.registerGlobalReceiver(
                SkinPayload.TYPE,
                (payload, context) -> {
                    SKIN_CACHE.put(payload.playerName().toLowerCase(), payload);

                    context.server().execute(() -> {
                        for (ServerPlayer target : context.server().getPlayerList().getPlayers()) {
                            if (ServerPlayNetworking.canSend(target, SkinPayload.TYPE)) {
                                ServerPlayNetworking.send(target, payload);
                            }
                        }
                    });
                }
        );

        ServerPlayNetworking.registerGlobalReceiver(
                SkinImagePayload.TYPE,
                (payload, context) -> {
                    IMAGE_SKIN_CACHE.put(payload.playerName().toLowerCase(), payload);

                    System.out.println("[MundoZ Skins Server] PNG skin recebida de: "
                            + payload.playerName()
                            + " | bytes="
                            + payload.pngData().length
                            + " | model="
                            + payload.model());

                    context.server().execute(() -> {
                        ServerSkinStorage.save(context.server(), payload);

                        for (ServerPlayer target : context.server().getPlayerList().getPlayers()) {
                            if (ServerPlayNetworking.canSend(target, SkinImagePayload.TYPE)) {
                                ServerPlayNetworking.send(target, payload);
                            }
                        }
                    });
                }
        );

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer joinedPlayer = handler.player;

            server.execute(() -> {
                for (SkinPayload cachedPayload : SKIN_CACHE.values()) {
                    if (ServerPlayNetworking.canSend(joinedPlayer, SkinPayload.TYPE)) {
                        ServerPlayNetworking.send(joinedPlayer, cachedPayload);
                    }
                }

                for (SkinImagePayload cachedPayload : IMAGE_SKIN_CACHE.values()) {
                    if (ServerPlayNetworking.canSend(joinedPlayer, SkinImagePayload.TYPE)) {
                        ServerPlayNetworking.send(joinedPlayer, cachedPayload);
                    }
                }
            });
        });

        System.out.println("[MundoZ Skins Server] Mod server-side carregado.");
    }
}
