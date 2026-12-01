package xyz.dicedpixels.isograph.feature;

import xyz.dicedpixels.isograph.config.ClientConfig;
import xyz.dicedpixels.isograph.config.ClientConfig.DisplayMode;

public final class OverlayState {
    // outside every legal build height (the overworld floor is -64), so it doubles as the floating sentinel
    public static final int FLOATING_Y = Integer.MIN_VALUE;
    public static DisplayMode displayMode = DisplayMode.RECTANGLE;
    public static int fixedY = FLOATING_Y;
    public static int offsetX;
    public static int offsetZ;
    public static boolean overlay;
    public static int spacingX = 16;
    public static int spacingZ = 16;

    private OverlayState() {
    }

    public static void init(ClientConfig config) {
        displayMode = config.displayMode;
        spacingX = config.spacingX;
        spacingZ = config.spacingZ;
    }
}
