package xyz.dicedpixels.isograph.feature;

import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.phys.Vec3;
import xyz.dicedpixels.isograph.config.ConfigHolder;

final class Markers {
    private Markers() {
    }

    static void drawLine(double x1, double z1, double x2, double z2, double y, int color) {
        Gizmos.line(new Vec3(x1, y, z1), new Vec3(x2, y, z2), color, ConfigHolder.clientConfig.lineWidth);
    }
}
