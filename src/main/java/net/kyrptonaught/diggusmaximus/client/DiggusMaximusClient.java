package net.kyrptonaught.diggusmaximus.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.kyrptonaught.diggusmaximus.ModClientNetworking;
import net.kyrptonaught.diggusmaximus.ModConstants;
import net.kyrptonaught.diggusmaximus.config.ConfigHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.kyrptonaught.diggusmaximus.client.screen.QuickSettingsScreen;
import net.kyrptonaught.diggusmaximus.excavate.Shape;

public class DiggusMaximusClient {
    public static final KeyMapping.Category KEY_CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(ModConstants.MOD_ID, "keys"));

    public static final KeyMapping EXCAVATE = new KeyMapping(ModConstants.KEY_EXCAVATE, InputConstants.KEY_GRAVE, KEY_CATEGORY);
    public static final KeyMapping CYCLE = new KeyMapping(ModConstants.KEY_CYCLE_SHAPE, InputConstants.UNKNOWN.getValue(), KEY_CATEGORY);
    public static final KeyMapping QUICK_MENU = new KeyMapping(ModConstants.KEY_QUICK_MENU, InputConstants.KEY_G, KEY_CATEGORY);
    private static int serverMaxBlocks = 2048;
    private static int serverMaxDistance = 128;
    private static boolean canEditServerLimits;

    public static void updateServerLimits(int maxBlocks, int maxDistance, boolean canEdit) {
        serverMaxBlocks = Math.max(1, maxBlocks);
        serverMaxDistance = Math.max(1, maxDistance);
        canEditServerLimits = canEdit;
        var common = ConfigHelper.getConfig().common;
        common.maxMinedBlocks = serverMaxBlocks;
        common.maxMineDistance = serverMaxDistance;
        ConfigHelper.save();
        var minecraft = Minecraft.getInstance();
        if (minecraft.gui.screen() instanceof QuickSettingsScreen quickSettings) {
            quickSettings.refreshLimits();
        }
    }

    public static int getServerMaxBlocks() {
        return serverMaxBlocks;
    }

    public static int getServerMaxDistance() {
        return serverMaxDistance;
    }

    public static boolean canEditServerLimits() {
        return Minecraft.getInstance().getConnection() == null || canEditServerLimits;
    }

    public static Shape findEnabledShape(Shape from, boolean backwards) {
        Shape candidate = from;
        for (int i = 0; i < Shape.values().length; i++) {
            candidate = backwards ? candidate.prev() : candidate.next();
            if (ConfigHelper.getConfig().client.isShapeEnabled(candidate)) {
                return candidate;
            }
        }
        return from;
    }

    public static void onClientTick(Minecraft mc) {
        var cycled = false;
        while (CYCLE.consumeClick()) {
            cycled = true;
        }

        var config = ConfigHelper.getConfig();
        if (mc.gui.screen() == null && QUICK_MENU.consumeClick()) {
            mc.gui.setScreen(new QuickSettingsScreen());
            ModClientNetworking.requestServerLimits();
            return;
        }
        if (cycled) {
            var shape = config.client.selectedShape;
            if (mc.player != null && mc.player.isShiftKeyDown()) {
                shape = findEnabledShape(shape, true);
            } else {
                shape = findEnabledShape(shape, false);
            }
            config.client.selectedShape = shape;
            ConfigHelper.save();
        }

        if (mc.player != null && (cycled || EXCAVATE.isDown())) {
            var shape = config.client.selectedShape;
            mc.player.sendOverlayMessage(Component.translatable(shape.getName()));
        }
    }
}
