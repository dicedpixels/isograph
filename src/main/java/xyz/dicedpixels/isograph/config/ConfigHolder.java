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
        // write the file on first run or after a parse failure so users have something to edit
        if (Configs.load(clientConfig, CONFIG_FILE, ClientConfig::new) != Result.LOADED) {
            save();
        }
        // the file is hand-editable, so out-of-range numbers must be brought back before they reach the render thread
        clientConfig.spacingX = Math.clamp(clientConfig.spacingX, ClientConfig.MIN_SPACING, ClientConfig.MAX_SPACING);
        clientConfig.spacingZ = Math.clamp(clientConfig.spacingZ, ClientConfig.MIN_SPACING, ClientConfig.MAX_SPACING);
        clientConfig.distance = Math.clamp(clientConfig.distance, ClientConfig.MIN_DISTANCE, ClientConfig.MAX_DISTANCE);
        clientConfig.lineWidth =
            Math.clamp(clientConfig.lineWidth, ClientConfig.MIN_LINE_WIDTH, ClientConfig.MAX_LINE_WIDTH);
        Colors.load(clientConfig);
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
