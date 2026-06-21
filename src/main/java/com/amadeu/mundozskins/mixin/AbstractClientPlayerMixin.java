package com.amadeu.mundozskins.mixin;

import com.amadeu.mundozskins.ClientSkinCache;
import com.amadeu.mundozskins.DynamicSkinTextureAsset;
import com.amadeu.mundozskins.SkinImagePayload;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerMixin {

    @Inject(method = "getSkin", at = @At("HEAD"), cancellable = true)
    private void mundozskins$overridePlayerSkin(
            CallbackInfoReturnable<PlayerSkin> cir
    ) {
        AbstractClientPlayer self = (AbstractClientPlayer) (Object) this;

        String playerName = self.getGameProfile().name();

        Identifier textureId = ClientSkinCache.getTexture(playerName);

        if (textureId == null) {
            return;
        }

        PlayerModelType modelType = PlayerModelType.WIDE;

        SkinImagePayload imagePayload = ClientSkinCache.getImage(playerName);

        if (imagePayload != null && "SLIM".equalsIgnoreCase(imagePayload.model())) {
            modelType = PlayerModelType.SLIM;
        }

        DynamicSkinTextureAsset bodyTexture =
                new DynamicSkinTextureAsset(textureId);

        PlayerSkin skin = PlayerSkin.insecure(
                bodyTexture,
                null,
                null,
                modelType
        );

        cir.setReturnValue(skin);
    }
}
