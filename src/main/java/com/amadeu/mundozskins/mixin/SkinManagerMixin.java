package com.amadeu.mundozskins.mixin;

import com.amadeu.mundozskins.SkinSender;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.SkinManager;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Supplier;

@Mixin(SkinManager.class)
public abstract class SkinManagerMixin {

    @Inject(method = "createLookup", at = @At("HEAD"))
    private void mundozskins$sendOwnSkinWhenLookupHappens(
            GameProfile profile,
            boolean requireSecure,
            CallbackInfoReturnable<Supplier<PlayerSkin>> cir) {

        if (profile == null || profile.name() == null) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();

        if (mc != null
                && mc.getGameProfile() != null
                && !SkinSender.hasSentOwnSkin()
                && profile.name().equalsIgnoreCase(mc.getGameProfile().name())) {

            SkinSender.sendOwnSkinToServer();
        }
    }
}
