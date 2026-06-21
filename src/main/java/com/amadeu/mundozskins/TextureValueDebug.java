package com.amadeu.mundozskins;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class TextureValueDebug {

    public static void print(String textureValue) {
        try {
            String json = new String(
                    Base64.getDecoder().decode(textureValue),
                    StandardCharsets.UTF_8
            );

            System.out.println("[MundoZ Skins Client] Texture JSON: " + json);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private TextureValueDebug() {
    }
}
