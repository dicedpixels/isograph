package xyz.dicedpixels.isograph.config;

public final class Colors {
    public static int block;
    public static int circle;
    public static int line;

    private Colors() {
    }

    public static void load(ClientConfig config) {
        block = config.blockColor;
        line = config.lineColor;
        circle = config.circleColor;
    }
}
