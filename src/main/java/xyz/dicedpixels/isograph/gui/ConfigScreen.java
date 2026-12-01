package xyz.dicedpixels.isograph.gui;

import java.util.Locale;
import java.util.function.IntConsumer;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.GridLayout.RowHelper;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import xyz.dicedpixels.isograph.Isograph;
import xyz.dicedpixels.isograph.config.ClientConfig;
import xyz.dicedpixels.isograph.config.ClientConfig.DisplayMode;
import xyz.dicedpixels.isograph.config.Colors;
import xyz.dicedpixels.isograph.config.ConfigHolder;
import xyz.dicedpixels.isograph.feature.OverlayState;
import xyz.dicedpixels.tessel.client.gui.AbstractConfigScreen;
import xyz.dicedpixels.tessel.client.gui.Buttons;
import xyz.dicedpixels.tessel.client.gui.ToggleButtons;
import xyz.dicedpixels.tessel.client.gui.editbox.FloatEditBox;
import xyz.dicedpixels.tessel.client.gui.editbox.HexColorEditBox;
import xyz.dicedpixels.tessel.client.gui.editbox.IntEditBox;

public class ConfigScreen extends AbstractConfigScreen<ConfigList> {
    public ConfigScreen(@Nullable Screen parent) {
        super(parent, Isograph.MOD_ID, Component.literal("Isograph"));
    }

    private static Component displayModeName(DisplayMode mode) {
        return Component.translatable("isograph.config.display_mode." + mode.name().toLowerCase(Locale.ROOT));
    }

    @Override
    protected void addButtons(RowHelper adder, ConfigList list) {
        adder.addChild(Buttons.createDone(this::onClose));
        adder.addChild(Buttons.createReset(this::reset));
    }

    private void addColorRow(ConfigList list, String key, int color, IntConsumer listener) {
        var tooltip = Tooltip.create(Component.translatable(key + ".tooltip"));
        var label = list.createLabel(key);
        label.setTooltip(tooltip);
        var box = HexColorEditBox.create(font, Component.translatable(key), color, listener);
        box.setTooltip(tooltip);
        list.addRow(label, box);
    }

    private void addIntRow(ConfigList list, String key, int value, int min, int max, IntConsumer listener) {
        list.addRow(list.createLabel(key),
            IntEditBox.create(font, Component.translatable(key), value, min, max, listener));
    }

    @Override
    protected ConfigList createList(int width, int height) {
        var list = new ConfigList(minecraft, width, height);
        var config = ConfigHolder.clientConfig;
        // overlay visibility is runtime-only, so the toggle reads OverlayState instead of the config
        list.addCategory("general");
        list.addRow(ToggleButtons.create(ConfigList.COLUMN_WIDTH, ConfigList.WIDGET_HEIGHT,
                Component.translatable("isograph.config.show_overlay"), OverlayState.overlay,
                value -> OverlayState.overlay = value),
            CycleButton.builder(ConfigScreen::displayModeName, config.displayMode).withValues(DisplayMode.values())
                .create(0, 0, ConfigList.COLUMN_WIDTH, ConfigList.WIDGET_HEIGHT,
                    Component.translatable("isograph.config.display_mode"), (_, mode) -> {
                        config.displayMode = mode;
                        OverlayState.init(config);
                        persist();
                    }));
        addIntRow(list, "isograph.config.distance", config.distance, ClientConfig.MIN_DISTANCE,
            ClientConfig.MAX_DISTANCE, value -> {
                config.distance = value;
                persist();
            });
        list.addCategory("appearance");
        addColorRow(list, "isograph.config.block_color", config.blockColor, color -> {
            config.blockColor = color;
            persist();
        });
        addColorRow(list, "isograph.config.line_color", config.lineColor, color -> {
            config.lineColor = color;
            persist();
        });
        addColorRow(list, "isograph.config.circle_color", config.circleColor, color -> {
            config.circleColor = color;
            persist();
        });
        list.addRow(list.createLabel("isograph.config.line_width"),
            FloatEditBox.create(font, Component.translatable("isograph.config.line_width"), config.lineWidth,
                ClientConfig.MIN_LINE_WIDTH, ClientConfig.MAX_LINE_WIDTH, value -> {
                    config.lineWidth = value;
                    persist();
                }));
        list.addCategory("spacing");
        addIntRow(list, "isograph.config.spacing_x", config.spacingX, ClientConfig.MIN_SPACING,
            ClientConfig.MAX_SPACING, value -> {
                config.spacingX = value;
                OverlayState.spacingX = value;
                persist();
            });
        addIntRow(list, "isograph.config.spacing_z", config.spacingZ, ClientConfig.MIN_SPACING,
            ClientConfig.MAX_SPACING, value -> {
                config.spacingZ = value;
                OverlayState.spacingZ = value;
                persist();
            });
        return list;
    }

    private void persist() {
        ConfigHolder.save();
        Colors.load(ConfigHolder.clientConfig);
    }

    private void reset() {
        ConfigHolder.reset();
        rebuildWidgets();
    }
}
