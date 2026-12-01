package xyz.dicedpixels.isograph.gui;

import net.minecraft.client.Minecraft;
import xyz.dicedpixels.isograph.Isograph;
import xyz.dicedpixels.tessel.client.gui.AbstractConfigList;

public class ConfigList extends AbstractConfigList {
    private static final int ITEM_HEIGHT = 22;
    private static final int LIST_Y = 10;

    ConfigList(Minecraft minecraft, int width, int height) {
        super(Isograph.MOD_ID, minecraft, width, height, LIST_Y, ITEM_HEIGHT);
    }
}
