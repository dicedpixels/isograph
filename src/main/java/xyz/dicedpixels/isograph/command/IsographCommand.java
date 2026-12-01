package xyz.dicedpixels.isograph.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import xyz.dicedpixels.isograph.config.ClientConfig;
import xyz.dicedpixels.isograph.config.ClientConfig.DisplayMode;
import xyz.dicedpixels.isograph.config.ConfigHolder;
import xyz.dicedpixels.isograph.feature.OverlayState;
import xyz.dicedpixels.tessel.client.command.ClientMessages;
import xyz.dicedpixels.tessel.command.Arguments;

public final class IsographCommand {
    private IsographCommand() {
    }

    private static void align(Player player) {
        OverlayState.offsetX = Math.floorMod((int) Math.floor(player.getX()), OverlayState.spacingX);
        OverlayState.offsetZ = Math.floorMod((int) Math.floor(player.getZ()), OverlayState.spacingZ);
        OverlayState.overlay = true;
    }

    private static int alignHere(FabricClientCommandSource source) {
        align(source.getPlayer());
        ClientMessages.send(source, "commands.isograph.here", "Overlay centered around player.");
        return Command.SINGLE_SUCCESS;
    }

    public static void alignHere() {
        var player = Minecraft.getInstance().player;
        if (player != null) {
            align(player);
            ClientMessages.send("commands.isograph.here", "Overlay centered around player.");
        }
    }

    private static int fixY(FabricClientCommandSource source, int y) {
        fixY(y);
        if (y == OverlayState.FLOATING_Y) {
            ClientMessages.send(source, "commands.isograph.fixy.float", "Overlay height floating.");
        } else {
            ClientMessages.send(source, "commands.isograph.fixy.fixed", "Overlay fixed to height %.1f.", (double) y);
        }
        return Command.SINGLE_SUCCESS;
    }

    private static void fixY(int y) {
        OverlayState.fixedY = y;
    }

    private static void floatY() {
        OverlayState.fixedY = OverlayState.FLOATING_Y;
    }

    private static int hide(FabricClientCommandSource source) {
        OverlayState.overlay = false;
        ClientMessages.send(source, "commands.isograph.hidden", "Overlay hidden.");
        return Command.SINGLE_SUCCESS;
    }

    private static void normalizeOffsets() {
        OverlayState.offsetX = Math.floorMod(OverlayState.offsetX, OverlayState.spacingX);
        OverlayState.offsetZ = Math.floorMod(OverlayState.offsetZ, OverlayState.spacingZ);
    }

    private static void persistMode() {
        ConfigHolder.clientConfig.displayMode = OverlayState.displayMode;
        ConfigHolder.save();
    }

    private static void persistPattern() {
        ConfigHolder.clientConfig.spacingX = OverlayState.spacingX;
        ConfigHolder.clientConfig.spacingZ = OverlayState.spacingZ;
        normalizeOffsets();
        ConfigHolder.save();
    }

    public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
        dispatcher.register(ClientCommands.literal("isograph")
            .then(ClientCommands.literal("show").executes(context -> show(context.getSource())))
            .then(ClientCommands.literal("hide").executes(context -> hide(context.getSource()))).then(
                ClientCommands.literal("display")
                    .then(ClientCommands.literal("lines").executes(context -> showLines(context.getSource())))
                    .then(ClientCommands.literal("blocks").executes(context -> showBlocks(context.getSource())))
                    .then(ClientCommands.literal("circles").executes(context -> showCircles(context.getSource()))))
            .then(ClientCommands.literal("preset")
                .then(ClientCommands.literal("chunks").executes(context -> showChunks(context.getSource()))))
            .then(ClientCommands.literal("here").executes(context -> alignHere(context.getSource()))).then(
                Arguments.optionalArgument(ClientCommands.literal("fixy"), "y", IntegerArgumentType.integer(),
                    context -> fixY(context.getSource(), IntegerArgumentType.getInteger(context, "y")),
                    context -> toggleFixY(context.getSource()))).then(ClientCommands.literal("distance").then(
                ClientCommands.argument("distance",
                    IntegerArgumentType.integer(ClientConfig.MIN_DISTANCE, ClientConfig.MAX_DISTANCE)).executes(
                    context -> setDistance(context.getSource(), IntegerArgumentType.getInteger(context, "distance")))))
            .then(Arguments.optionalArgument(ClientCommands.argument("x",
                    IntegerArgumentType.integer(ClientConfig.MIN_SPACING, ClientConfig.MAX_SPACING)), "z",
                IntegerArgumentType.integer(ClientConfig.MIN_SPACING, ClientConfig.MAX_SPACING),
                context -> setPattern(context.getSource(), IntegerArgumentType.getInteger(context, "x"),
                    IntegerArgumentType.getInteger(context, "z")),
                context -> setPattern(context.getSource(), IntegerArgumentType.getInteger(context, "x"),
                    IntegerArgumentType.getInteger(context, "x")))));
    }

    private static int setDistance(FabricClientCommandSource source, int distance) {
        ConfigHolder.clientConfig.distance = distance;
        ConfigHolder.save();
        ClientMessages.send(source, "commands.isograph.distance", "Overlay distance is now %d blocks.", distance);
        return Command.SINGLE_SUCCESS;
    }

    private static int setPattern(FabricClientCommandSource source, int x, int z) {
        OverlayState.spacingX = x;
        OverlayState.spacingZ = z;
        OverlayState.overlay = true;
        persistPattern();
        ClientMessages.send(source, "commands.isograph.pattern", "Overlay set to %d X blocks, %d Z blocks.", x, z);
        return Command.SINGLE_SUCCESS;
    }

    private static int show(FabricClientCommandSource source) {
        OverlayState.overlay = true;
        ClientMessages.send(source, "commands.isograph.shown", "Overlay shown.");
        return Command.SINGLE_SUCCESS;
    }

    private static int showBlocks(FabricClientCommandSource source) {
        OverlayState.overlay = true;
        OverlayState.displayMode = DisplayMode.RECTANGLE;
        persistMode();
        ClientMessages.send(source, "commands.isograph.display.blocks", "Overlay showing blocks.");
        return Command.SINGLE_SUCCESS;
    }

    private static int showChunks(FabricClientCommandSource source) {
        OverlayState.displayMode = DisplayMode.LINES;
        OverlayState.offsetX = 0;
        OverlayState.offsetZ = 0;
        OverlayState.spacingX = 16;
        OverlayState.spacingZ = 16;
        OverlayState.overlay = true;
        persistMode();
        persistPattern();
        ClientMessages.send(source, "commands.isograph.preset.chunks", "Overlay showing chunk borders.");
        return Command.SINGLE_SUCCESS;
    }

    private static int showCircles(FabricClientCommandSource source) {
        OverlayState.overlay = true;
        OverlayState.displayMode = DisplayMode.CIRCLE;
        persistMode();
        ClientMessages.send(source, "commands.isograph.display.circles", "Overlay showing circles.");
        return Command.SINGLE_SUCCESS;
    }

    private static int showLines(FabricClientCommandSource source) {
        OverlayState.overlay = true;
        OverlayState.displayMode = DisplayMode.LINES;
        persistMode();
        ClientMessages.send(source, "commands.isograph.display.lines", "Overlay showing lines.");
        return Command.SINGLE_SUCCESS;
    }

    private static int toggleFixY(FabricClientCommandSource source) {
        if (OverlayState.fixedY == OverlayState.FLOATING_Y) {
            fixY(source, (int) Math.floor(source.getPlayer().getY()));
        } else {
            floatY();
            ClientMessages.send(source, "commands.isograph.fixy.float", "Overlay height floating.");
        }
        return Command.SINGLE_SUCCESS;
    }

    public static void toggleFixY() {
        var player = Minecraft.getInstance().player;
        if (player != null) {
            if (OverlayState.fixedY == OverlayState.FLOATING_Y) {
                var y = (int) Math.floor(player.getY());
                fixY(y);
                ClientMessages.send("commands.isograph.fixy.fixed", "Overlay fixed to height %.1f.", (double) y);
            } else {
                floatY();
                ClientMessages.send("commands.isograph.fixy.float", "Overlay height floating.");
            }
        }
    }

    public static void toggleOverlay() {
        OverlayState.overlay = !OverlayState.overlay;
    }
}
