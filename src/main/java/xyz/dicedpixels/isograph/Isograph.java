package xyz.dicedpixels.isograph;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import xyz.dicedpixels.isograph.command.IsographCommand;
import xyz.dicedpixels.isograph.config.ConfigHolder;
import xyz.dicedpixels.isograph.feature.Keys;
import xyz.dicedpixels.isograph.feature.OverlayState;
import xyz.dicedpixels.isograph.feature.Overlays;

public final class Isograph implements ModInitializer {
    public static final String MOD_ID = "isograph";
    public static final KeyMapping.Category KEY_CATEGORY = KeyMapping.Category.register(createId("keys"));

    private static Identifier createId(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ConfigHolder.register();
        OverlayState.init(ConfigHolder.clientConfig);
        Overlays.init();
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, _) -> IsographCommand.register(dispatcher));
        Keys.init();
    }
}
