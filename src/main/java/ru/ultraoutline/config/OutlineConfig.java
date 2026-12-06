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

    // Основные настройки
    public boolean enabled = true;

    // Цвет
    public float hue = 0.52f;
    public float brightness = 1.0f;
    public float darkness = 0.0f;

    // Радужный режим
    public boolean rainbow = false;
    public float rainbowSpeed = 1.0f;

    // Обводка
    public float thickness = 2.0f;
    public float opacity = 1.0f;
    public boolean throughBlocks = false;

    // Заливка
    public boolean fillEnabled = false;
    public float fillOpacity = 0.25f;

    // Старые RGB — для совместимости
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
        int color = java.awt.Color.HSBtoRGB(
                Math.max(0.0f, Math.min(1.0f, hue)),
                1.0f,
                Math.max(0.0f, Math.min(1.0f, brightness))
        );

        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;

        float factor = 1.0f - Math.max(
                0.0f,
                Math.min(1.0f, darkness)
        );

        r = Math.round(r * factor);
        g = Math.round(g * factor);
        b = Math.round(b * factor);

        return (r << 16) | (g << 8) | b;
    }
}
