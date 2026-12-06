package ru.ultraoutline.gui;

import net.minecraft.client.gui.DrawContext;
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

        int left = center - 200;
        int right = center + 10;

        // Включение обводки
        addToggle(center - 100, 40, 200, "Обводка", config.enabled,
                value -> config.enabled = value);

        // Выбор цвета
        addSlider(left, 75, "Цвет",
                config.hue,
                value -> config.hue = (float) value);

        addSlider(right, 75, "Яркость",
                config.brightness,
                value -> config.brightness = (float) value);

        addSlider(left, 105, "Затемнение",
                config.darkness,
                value -> config.darkness = (float) value);

        addSlider(right, 105, "Толщина",
                (config.thickness - 0.5) / 5.5,
                value -> config.thickness = (float) (0.5 + value * 5.5));

        addSlider(left, 135, "Прозрачность",
                config.opacity,
                value -> config.opacity = (float) value);

        addSlider(right, 135, "Скорость радуги",
                (config.rainbowSpeed - 0.1) / 4.9,
                value -> config.rainbowSpeed = (float) (0.1 + value * 4.9));

        addSlider(left, 165, "Прозрачность заливки",
                config.fillOpacity,
                value -> config.fillOpacity = (float) value);

        // Переключатели
        addToggle(left, 205, 190, "Радужная обводка", config.rainbow,
                value -> config.rainbow = value);

        addToggle(right, 205, 190, "Заливка", config.fillEnabled,
                value -> config.fillEnabled = value);

        addToggle(left, 235, 400, "Обводка сквозь блоки",
                config.throughBlocks,
                value -> config.throughBlocks = value);

        // Сброс
        addDrawableChild(ButtonWidget.builder(
                Text.literal("Сбросить настройки"),
                button -> {
                    config.enabled = true;
                    config.hue = 0.52f;
                    config.brightness = 1.0f;
                    config.darkness = 0.0f;
                    config.rainbow = false;
                    config.rainbowSpeed = 1.0f;
                    config.thickness = 2.0f;
                    config.opacity = 1.0f;
                    config.throughBlocks = false;
                    config.fillEnabled = false;
                    config.fillOpacity = 0.25f;

                    clearAndInit();
                }
        ).dimensions(center - 100, 275, 200, 20).build());
    }

    private void addToggle(
            int x,
            int y,
            int buttonWidth,
            String name,
            boolean initial,
            java.util.function.Consumer<Boolean> callback
    ) {
        addDrawableChild(ButtonWidget.builder(
                Text.literal(name + ": " + (initial ? "ВКЛ" : "ВЫКЛ")),
                button -> {
                    boolean enabled = button.getMessage()
                            .getString().endsWith("ВЫКЛ");

                    callback.accept(enabled);

                    button.setMessage(Text.literal(
                            name + ": " + (enabled ? "ВКЛ" : "ВЫКЛ")
                    ));
                }
        ).dimensions(x, y, buttonWidth, 20).build());
    }

    private void addSlider(
            int x,
            int y,
String name,
            double initialValue,
            DoubleConsumer callback
    ) {
        addDrawableChild(new SliderWidget(
                x,
                y,
                190,
                20,
                Text.literal(name),
                Math.max(0, Math.min(1, initialValue))
        ) {
            @Override
            protected void updateMessage() {
                setMessage(Text.literal(
                        name + ": " + Math.round(value * 100) + "%"
                ));
            }

            @Override
            protected void applyValue() {
                callback.accept(value);
            }
        });
    }

    @Override
    public void render(
            DrawContext context,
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

        // Предпросмотр выбранного цвета
        int color = config.getColor();

        context.fill(
                width / 2 - 35,
                305,
                width / 2 + 35,
                315,
                0xFF000000 | color
        );

        context.drawCenteredTextWithShadow(
                textRenderer,
                Text.literal("Предпросмотр цвета"),
                width / 2,
                320,
                0xFFFFFF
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
