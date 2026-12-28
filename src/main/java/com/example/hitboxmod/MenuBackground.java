package com.example.hitboxmod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class MenuBackground {
    public static final Identifier ID = Identifier.of("hitboxmod", "textures/gui/menu_bg_dynamic");
    private static boolean loaded = false;

    public static void ensureLoaded() {
        if (loaded) return;
        try {
            InputStream in = MenuBackground.class.getClassLoader()
                    .getResourceAsStream("assets/hitboxmod/bg.b64");
            if (in == null) return;
            String b64 = new String(in.readAllBytes(), StandardCharsets.UTF_8).trim();
            in.close();
            byte[] bytes = Base64.getDecoder().decode(b64);
            NativeImage image = NativeImage.read(new ByteArrayInputStream(bytes));
            NativeImageBackedTexture texture = new NativeImageBackedTexture(image);
            MinecraftClient.getInstance().getTextureManager().registerTexture(ID, texture);
            loaded = true;
        } catch (Throwable t) {
            loaded = false;
        }
    }
}
