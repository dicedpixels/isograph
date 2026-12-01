package xyz.dicedpixels.isograph.feature;

import static xyz.dicedpixels.tessel.client.input.Keys.create;
import static xyz.dicedpixels.tessel.client.input.Keys.register;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.KeyMapping;
import xyz.dicedpixels.isograph.Isograph;
import xyz.dicedpixels.isograph.command.IsographCommand;

public interface Keys {
    KeyMapping FIX_Y = create(Isograph.KEY_CATEGORY, "fixy");
    KeyMapping HERE = create(Isograph.KEY_CATEGORY, "here");
    KeyMapping SHOW_HIDE = create(Isograph.KEY_CATEGORY, "showhide");

    static void init() {
        register(SHOW_HIDE);
        register(HERE);
        register(FIX_Y);
        ClientTickEvents.END_CLIENT_TICK.register(_ -> process());
    }

    private static void process() {
        if (SHOW_HIDE.consumeClick()) {
            IsographCommand.toggleOverlay();
        }
        if (HERE.consumeClick()) {
            IsographCommand.alignHere();
        }
        if (FIX_Y.consumeClick()) {
            IsographCommand.toggleFixY();
        }
    }
}
