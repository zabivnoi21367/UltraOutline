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

    public int red = 0;
    public int green = 220;
    public int blue = 255;

    public float thickness = 2.0f;
    public float opacity = 1.0f;

    public static OutlineConfig load() {
        try {
            if (Files.exists(CONFIG_PATH)) {
                return GSON.fromJson(
                        Files.readString(CONFIG_PATH),
                        OutlineConfig.class
                );
            }
        } catch (Exception e) {
            System.err.println("[UltraOutline] Config load error: " + e.getMessage());
        }

        return new OutlineConfig();
    }

    public void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(this));
        } catch (IOException e) {
            System.err.println("[UltraOutline] Config save error: " + e.getMessage());
        }
    }

    public int getColor() {
        return (red << 16) | (green << 8) | blue;
    }
}
