package xyz.dicedpixels.isograph.feature;

import net.minecraft.client.Minecraft;
import xyz.dicedpixels.isograph.config.Colors;
import xyz.dicedpixels.isograph.config.ConfigHolder;

interface GridOverlay {
    int MAX_MARKER_CELLS = 16;

    // midpoint circle in the first octant
    // x advances each step, z steps down when the lowered point stays at least as close to the ideal circle as the
    // unlowered one
    // integer math keeps it block-exact
    private static void drawBlockyCircle(int centerX, double y, int centerZ, int spacingX) {
        var radius = spacingX / 2;
        var radiusSquare = radius * radius;
        var dx = 0;
        var dz = radius;
        for (; ; ) {
            var nextX = dx + 1;
            var nextZ = dz;
            var excess = nextX * nextX + nextZ * nextZ - radiusSquare;
            if (nextZ > 0 && (nextZ - 1) * (nextZ - 1) + nextX * nextX > radiusSquare - excess) {
                nextZ--;
            }
            // past the 45 degree diagonal the octant is done, close it by mirroring the last point
            if (nextZ < nextX) {
                drawCircleSegment(centerX, dx, dz, centerZ, dz, dx, y);
                break;
            }
            drawCircleSegment(centerX, dx, nextX, centerZ, dz, nextZ, y);
            dx = nextX;
            dz = nextZ;
        }
    }

    // mirror one octant step into all 8
    private static void drawCircleSegment(int centerX, double x1, double x2, int centerZ, double z1, double z2,
        double y) {
        Markers.drawLine(centerX + x1 + 0.5, centerZ + z1 + 0.5, centerX + x2 + 0.5, centerZ + z2 + 0.5, y, Colors.circle);
        Markers.drawLine(centerX - x1 + 0.5, centerZ + z1 + 0.5, centerX - x2 + 0.5, centerZ + z2 + 0.5, y, Colors.circle);
        Markers.drawLine(centerX + x1 + 0.5, centerZ - z1 + 0.5, centerX + x2 + 0.5, centerZ - z2 + 0.5, y, Colors.circle);
        Markers.drawLine(centerX - x1 + 0.5, centerZ - z1 + 0.5, centerX - x2 + 0.5, centerZ - z2 + 0.5, y, Colors.circle);
        Markers.drawLine(centerX + z1 + 0.5, centerZ + x1 + 0.5, centerX + z2 + 0.5, centerZ + x2 + 0.5, y, Colors.circle);
        Markers.drawLine(centerX - z1 + 0.5, centerZ + x1 + 0.5, centerX - z2 + 0.5, centerZ + x2 + 0.5, y, Colors.circle);
        Markers.drawLine(centerX + z1 + 0.5, centerZ - x1 + 0.5, centerX + z2 + 0.5, centerZ - x2 + 0.5, y, Colors.circle);
        Markers.drawLine(centerX - z1 + 0.5, centerZ - x1 + 0.5, centerX - z2 + 0.5, centerZ - x2 + 0.5, y, Colors.circle);
    }

    // line mode spans the full distance, not the snapped cell window, so lines always reach the window edge
    private static void drawLineGrid(int baseX, int baseZ, double y, int sizeX, int sizeZ, int spacingX, int spacingZ,
        int distance) {
        for (var x = baseX - sizeX; x <= baseX + sizeX; x += spacingX) {
            Markers.drawLine(x, baseZ - distance, x, baseZ + distance, y, Colors.line);
        }
        for (var z = baseZ - sizeZ; z <= baseZ + sizeZ; z += spacingZ) {
            Markers.drawLine(baseX - distance, z, baseX + distance, z, y, Colors.line);
        }
    }

    // 0.3..0.7 marks the grid block itself with a centered square instead of outlining a cell
    private static void drawSquare(int x, double y, int z) {
        Markers.drawLine(x + 0.3, z + 0.3, x + 0.7, z + 0.3, y, Colors.block);
        Markers.drawLine(x + 0.7, z + 0.3, x + 0.7, z + 0.7, y, Colors.block);
        Markers.drawLine(x + 0.7, z + 0.7, x + 0.3, z + 0.7, y, Colors.block);
        Markers.drawLine(x + 0.3, z + 0.7, x + 0.3, z + 0.3, y, Colors.block);
    }

    static void emit() {
        var minecraft = Minecraft.getInstance();
        var player = minecraft.player;
        if (player != null) {
            var spacingX = OverlayState.spacingX;
            var spacingZ = OverlayState.spacingZ;
            var distance = ConfigHolder.clientConfig.distance;
            var playerX = (int) Math.floor(player.getX());
            var playerZ = (int) Math.floor(player.getZ());
            // floorMod keeps the grid aligned for negative coordinates, where % would flip sign
            var shiftX = Math.floorMod(playerX, spacingX);
            var shiftZ = Math.floorMod(playerZ, spacingZ);
            // offsetX/offsetZ come from '/isograph here' and shift the grid so a line passes through the player
            var baseX = playerX - shiftX + OverlayState.offsetX;
            var baseZ = playerZ - shiftZ + OverlayState.offsetZ;
            // 2-cell minimum so the grid never collapses around the player
            var sizeX = Math.max(distance / spacingX * spacingX, 2 * spacingX);
            var sizeZ = Math.max(distance / spacingZ * spacingZ, 2 * spacingZ);
            // keep the player inside the window, past halfway across, shift the base one cell forward
            if (shiftX > sizeX / 2) {
                baseX += spacingX;
            }
            if (shiftZ > sizeZ / 2) {
                baseZ += spacingZ;
            }
            var markerSizeX = Math.min(sizeX, MAX_MARKER_CELLS * spacingX);
            var markerSizeZ = Math.min(sizeZ, MAX_MARKER_CELLS * spacingZ);
            var partialTicks = minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(true);
            var y = OverlayState.fixedY == OverlayState.FLOATING_Y ? lerp(partialTicks, player.yo, player.getY())
                : OverlayState.fixedY;
            // nudge the plane 0.05 off the reference Y so it does not z-fight with block faces
            y += player.getY() + player.getEyeHeight(player.getPose()) > y ? 0.05 : -0.05;
            switch (OverlayState.displayMode) {
                case CIRCLE -> {
                    for (var x = baseX - markerSizeX; x <= baseX + markerSizeX; x += spacingX) {
                        for (var z = baseZ - markerSizeZ; z <= baseZ + markerSizeZ; z += spacingZ) {
                            drawBlockyCircle(x, y, z, spacingX);
                        }
                    }
                }
                case RECTANGLE -> {
                    for (var x = baseX - markerSizeX; x <= baseX + markerSizeX; x += spacingX) {
                        for (var z = baseZ - markerSizeZ; z <= baseZ + markerSizeZ; z += spacingZ) {
                            drawSquare(x, y, z);
                        }
                    }
                }
                case LINES -> drawLineGrid(baseX, baseZ, y, sizeX, sizeZ, spacingX, spacingZ, distance);
            }
        }
    }

    static boolean isEnabled() {
        return OverlayState.overlay;
    }

    private static double lerp(double delta, double start, double end) {
        return start + delta * (end - start);
    }
}
