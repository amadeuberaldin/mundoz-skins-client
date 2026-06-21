package com.amadeu.mundozskins;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SkinUrlParser {

    private static final Pattern URL_PATTERN =
            Pattern.compile("\"url\"\\s*:\\s*\"(https?://[^\"]+)\"");

    public static String extract(String textureValue) {

        try {

            String json = new String(
                    Base64.getDecoder().decode(textureValue),
                    StandardCharsets.UTF_8
            );

            Matcher matcher = URL_PATTERN.matcher(json);

            if (matcher.find()) {
                return matcher.group(1);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    private SkinUrlParser() {
    }
}
