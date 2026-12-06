package ru.ultraoutline.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class OutlineConfig {

    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    private static final Path CONFIG_PATH =
            FabricLoader.getInstance()
                    .getConfigDir()
                    .resolve("ultraoutline.json");

    public boolean enabled = true;

    public float hue = 0.52f;
    public float brightness = 0.0f;
    public float darkness = 0.0f;

    public boolean rainbow = false;
    public float rainbowSpeed = 1.0f;

    public float thickness = 2.0f;
    public float opacity = 1.0f;
    public boolean throughBlocks = false;

    public boolean fillEnabled = false;
    public float fillOpacity = 0.25f;

    public int red = 0;
    public int green = 220;
    public int blue = 255;

    public static OutlineConfig load() {
        try {
            if (Files.exists(CONFIG_PATH)) {
                OutlineConfig config = GSON.fromJson(
                        Files.readString(CONFIG_PATH),
                        OutlineConfig.class
                );

                return config != null ? config : new OutlineConfig();
            }
        } catch (Exception e) {
            System.err.println(
                    "[UltraOutline] Config load error: " + e.getMessage()
            );
        }

        return new OutlineConfig();
    }

    public void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(this));
        } catch (IOException e) {
            System.err.println(
                    "[UltraOutline] Config save error: " + e.getMessage()
            );
        }
    }

    public int getColor() {
        int rgb = java.awt.Color.HSBtoRGB(
                clamp(hue),
                1.0f,
                1.0f
        );

        return adjustColor(rgb);
    }

    public int adjustColor(int rgb) {
        float light = clamp(brightness);
        float dark = clamp(darkness);

        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;

        r = Math.round(r + (255 - r) * light);
        g = Math.round(g + (255 - g) * light);
        b = Math.round(b + (255 - b) * light);

        float factor = 1.0f - dark;

        r = Math.round(r * factor);
        g = Math.round(g * factor);
        b = Math.round(b * factor);

        return (r << 16) | (g << 8) | b;
    }

    private static float clamp(float value) {
        return Math.max(0.0f, Math.min(1.0f, value));
    }
}
