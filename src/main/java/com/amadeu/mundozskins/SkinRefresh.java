package com.amadeu.mundozskins;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;

import java.util.UUID;

public class SkinRefresh {

    public static void refresh(String playerName) {
        try {
            Minecraft mc = Minecraft.getInstance();

            if (mc == null || mc.getSkinManager() == null) {
                return;
            }

            GameProfile fakeProfile = new GameProfile(
                    UUID.nameUUIDFromBytes(("OfflinePlayer:" + playerName).getBytes()),
                    playerName
            );

            mc.getSkinManager().createLookup(fakeProfile, false).get();

            System.out.println("[MundoZ Skins Client] Refresh solicitado para: " + playerName);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private SkinRefresh() {
    }
}
