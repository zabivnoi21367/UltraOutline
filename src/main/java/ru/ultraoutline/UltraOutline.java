package ru.ultraoutline;

import com.mojang.blaze3d.platform.InputUtil;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import ru.ultraoutline.config.OutlineConfig;
import ru.ultraoutline.gui.ConfigScreen;
import ru.ultraoutline.render.OutlineRenderer;

public class UltraOutline implements ClientModInitializer {

    public static final String MOD_ID = "ultraoutline";

    public static OutlineConfig CONFIG;

    private static KeyBinding openMenuKey;

    @Override
    public void onInitializeClient() {

        CONFIG = OutlineConfig.load();

        KeyBinding.Category category = KeyBinding.Category.create(
                Identifier.of(MOD_ID, "main")
        );

        openMenuKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding(
                        "key.ultraoutline.open",
                        InputUtil.Type.KEYSYM,
                        GLFW.GLFW_KEY_RIGHT_CONTROL,
                        category
                )
        );

        OutlineRenderer.register(CONFIG);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                if (client.currentScreen instanceof ConfigScreen) {
                    client.setScreen(null);
                } else if (client.currentScreen == null) {
                    client.setScreen(
                            new ConfigScreen(null, CONFIG)
                    );
                }
            }
        });

        System.out.println("[UltraOutline] Initialized successfully!");
    }
}
