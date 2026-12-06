package ru.ultraoutline.gui;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import ru.ultraoutline.config.OutlineConfig;

public class ConfigScreen extends Screen {

    private final Screen parent;
    private final OutlineConfig config;

    public ConfigScreen(Screen parent, OutlineConfig config) {
        super(Text.literal("UltraOutline"));
        this.parent = parent;
        this.config = config;
    }

    @Override
    public void close() {
        config.save();
        if (client != null) {
            client.setScreen(parent);
        }
    }
}
