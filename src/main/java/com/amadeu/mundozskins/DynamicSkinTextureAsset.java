package com.amadeu.mundozskins;

import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;

public record DynamicSkinTextureAsset(Identifier id) implements ClientAsset.Texture {

    @Override
    public Identifier texturePath() {
        return id;
    }
}
