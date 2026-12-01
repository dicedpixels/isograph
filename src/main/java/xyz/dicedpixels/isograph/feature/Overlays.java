package xyz.dicedpixels.isograph.feature;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;

public interface Overlays {
    private static void emit() {
        if (GridOverlay.isEnabled()) {
            GridOverlay.emit();
        }
    }

    static void init() {
        LevelRenderEvents.BEFORE_GIZMOS.register(_ -> emit());
    }
}
