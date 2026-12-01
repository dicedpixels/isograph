package xyz.dicedpixels.isograph.config;

public class ClientConfig {
    public static final int MAX_DISTANCE = 256;
    public static final float MAX_LINE_WIDTH = 16.0F;
    public static final int MAX_SPACING = 256;
    public static final int MIN_DISTANCE = 1;
    public static final float MIN_LINE_WIDTH = 1.0F;
    public static final int MIN_SPACING = 1;
    public int blockColor = 0xFF8080FF;
    public int circleColor = 0xFF00E480;
    public DisplayMode displayMode = DisplayMode.RECTANGLE;
    public int distance = 30;
    public int lineColor = 0xFFFF8000;
    public float lineWidth = 3.0F;
    public int spacingX = 16;
    public int spacingZ = 16;

    public enum DisplayMode {
        RECTANGLE, LINES, CIRCLE
    }
}
