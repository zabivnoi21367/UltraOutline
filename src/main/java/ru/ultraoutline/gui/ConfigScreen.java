package ru.ultraoutline.gui;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;
import ru.ultraoutline.config.OutlineConfig;

import java.util.function.DoubleConsumer;

public class ConfigScreen extends Screen {

    private final Screen parent;
    private final OutlineConfig config;

    public ConfigScreen(Screen parent, OutlineConfig config) {
        super(Text.literal("UltraOutline"));
        this.parent = parent;
        this.config = config;
    }

    @Override
    protected void init() {
        int center = width / 2;
        int startY = 65;

        addDrawableChild(ButtonWidget.builder(
                Text.literal("Outline: " + (config.enabled ? "ON" : "OFF")),
                button -> {
                    config.enabled = !config.enabled;
                    button.setMessage(Text.literal(
                            "Outline: " + (config.enabled ? "ON" : "OFF")
                    ));
                }
        ).dimensions(center - 100, 35, 200, 20).build());

        addSlider(center, startY, "Red", config.red / 255.0,
                value -> config.red = (int) Math.round(value * 255));

        addSlider(center, startY + 30, "Green", config.green / 255.0,
                value -> config.green = (int) Math.round(value * 255));

        addSlider(center, startY + 60, "Blue", config.blue / 255.0,
                value -> config.blue = (int) Math.round(value * 255));

        addSlider(center, startY + 90, "Thickness",
                (config.thickness - 0.5) / 5.5,
                value -> config.thickness = (float) (0.5 + value * 5.5));

        addSlider(center, startY + 120, "Opacity", config.opacity,
                value -> config.opacity = (float) value);

        addDrawableChild(ButtonWidget.builder(
                Text.literal("Reset settings"),
                button -> {
                    config.red = 0;
                    config.green = 220;
                    config.blue = 255;
                    config.thickness = 2.0f;
                    config.opacity = 1.0f;
                    config.enabled = true;
                    clearAndInit();
                }
        ).dimensions(center - 100, startY + 155, 200, 20).build());
    }

    private void addSlider(
            int center,
            int y,
            String name,
            double initialValue,
            DoubleConsumer callback
    ) {
        addDrawableChild(new SliderWidget(
                center - 100,
                y,
                200,
                20,
                Text.literal(name),
                Math.max(0, Math.min(1, initialValue))
        ) {
            @Override
            protected void updateMessage() {
                setMessage(Text.literal(name + ": " +
                        String.format("%.2f", value)));
            }

            @Override
            protected void applyValue() {
                callback.accept(value);
            }
        });
    }

    @Override
    public void render(
            net.minecraft.client.gui.DrawContext context,
            int mouseX,
            int mouseY,
            float delta
    ) {
        renderBackground(context, mouseX, mouseY, delta);

        context.drawCenteredTextWithShadow(
                textRenderer,
                Text.literal("ULTRA OUTLINE"),
                width / 2,
                15,
                0x00DDFF
        );

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        config.save();

        if (client != null) {
            client.setScreen(parent);
        }
    }
}
