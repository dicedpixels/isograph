package xyz.dicedpixels.isograph.config;

import java.nio.file.Path;
import xyz.dicedpixels.isograph.Isograph;
import xyz.dicedpixels.isograph.feature.OverlayState;
import xyz.dicedpixels.tessel.config.Configs;
import xyz.dicedpixels.tessel.config.Configs.Result;

public final class ConfigHolder {
    public static final ClientConfig clientConfig = new ClientConfig();
    private static final Path CONFIG_FILE = Configs.file(Isograph.MOD_ID);

    private ConfigHolder() {
    }

    public static void register() {
        // missing defaults never reach the clamps, so load into a separate instance first
        var loaded = new ClientConfig();
        var result = Configs.load(loaded, CONFIG_FILE, ClientConfig::new);
        if (result != Result.LOADED) {
            // write the file on first run or after a parse failure so users have something to edit
            save();
        }
        clientConfig.spacingX = loaded.spacingX;
        clientConfig.spacingZ = loaded.spacingZ;
        clientConfig.distance = loaded.distance;
        clientConfig.lineWidth = loaded.lineWidth;
        // the file is hand-editable, so out-of-range numbers must be brought back before they reach the render thread
        clientConfig.spacingX = Math.clamp(clientConfig.spacingX, ClientConfig.MIN_SPACING, ClientConfig.MAX_SPACING);
        clientConfig.spacingZ = Math.clamp(clientConfig.spacingZ, ClientConfig.MIN_SPACING, ClientConfig.MAX_SPACING);
        clientConfig.distance = Math.clamp(clientConfig.distance, ClientConfig.MIN_DISTANCE, ClientConfig.MAX_DISTANCE);
        clientConfig.lineWidth =
            Math.clamp(clientConfig.lineWidth, ClientConfig.MIN_LINE_WIDTH, ClientConfig.MAX_LINE_WIDTH);
        var spacingChanged = clientConfig.spacingX != loaded.spacingX || clientConfig.spacingZ != loaded.spacingZ;
        var distanceChanged = clientConfig.distance != loaded.distance;
        var lineWidthChanged = clientConfig.lineWidth != loaded.lineWidth;
        Colors.load(clientConfig);
        if (spacingChanged || distanceChanged || lineWidthChanged) {
            save();
        }
    }

    public static void reset() {
        Configs.reset(clientConfig, new ClientConfig());
        save();
        Colors.load(clientConfig);
        OverlayState.init(clientConfig);
    }

    public static void save() {
        Configs.save(clientConfig, CONFIG_FILE);
    }
}
