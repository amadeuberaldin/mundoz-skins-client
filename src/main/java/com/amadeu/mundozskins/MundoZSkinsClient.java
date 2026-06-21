package com.amadeu.mundozskins;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

public class MundoZSkinsClient implements ClientModInitializer {

    public static final String MOD_ID = "mundoz_skins_client";

    private static int retryTicks = 0;
    private static int retryAttempts = 0;

    private static int imageRetryTicks = 0;
    private static int imageRetryAttempts = 0;

    @Override
    public void onInitializeClient() {

        PayloadTypeRegistry.serverboundPlay().register(SkinPayload.TYPE, SkinPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(SkinPayload.TYPE, SkinPayload.CODEC);

        PayloadTypeRegistry.serverboundPlay().register(SkinImagePayload.TYPE, SkinImagePayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(SkinImagePayload.TYPE, SkinImagePayload.CODEC);

        ClientPlayNetworking.registerGlobalReceiver(
                SkinPayload.TYPE,
                (payload, context) -> context.client().execute(() -> ClientSkinCache.put(payload))
        );

        ClientPlayNetworking.registerGlobalReceiver(
                SkinImagePayload.TYPE,
                (payload, context) -> context.client().execute(() -> ClientSkinCache.put(payload))
        );

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            SkinSender.reset();
            SkinImageSender.reset();

            retryTicks = 20;
            retryAttempts = 0;

            imageRetryTicks = 40;
            imageRetryAttempts = 0;

            System.out.println("[MundoZ Skins Client] Entrou no servidor. Agendando envio da própria skin.");
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            SkinSender.reset();
            SkinImageSender.reset();

            retryTicks = 0;
            retryAttempts = 0;

            imageRetryTicks = 0;
            imageRetryAttempts = 0;

            System.out.println("[MundoZ Skins Client] Desconectou. Estado de envio da skin resetado.");
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!SkinSender.hasSentOwnSkin()) {
                if (retryTicks > 0) {
                    retryTicks--;
                } else if (retryAttempts < 20) {
                    retryAttempts++;

                    boolean sent = SkinSender.sendOwnSkinToServer();

                    if (!sent) {
                        retryTicks = 20;
                    }
                }
            }

            if (!SkinImageSender.hasSent() && client.player != null) {
                if (imageRetryTicks > 0) {
                    imageRetryTicks--;
                } else if (imageRetryAttempts < 20) {
                    imageRetryAttempts++;

                    boolean sent = SkinImageSender.sendOwnSkinImage();

                    if (!sent) {
                        imageRetryTicks = 20;
                    }
                }
            }
        });

        System.out.println("[MundoZ Skins Client] Mod client-side carregado.");
    }
}
