package net.kyrptonaught.diggusmaximus.client;

import me.shedaniel.autoconfig.AutoConfigClient;
import me.shedaniel.clothconfig2.api.ConfigScreen;
import net.kyrptonaught.diggusmaximus.ModClientNetworking;
import net.kyrptonaught.diggusmaximus.config.ConfigHelper;
import net.kyrptonaught.diggusmaximus.config.ModConfig;
import net.minecraft.client.gui.screens.Screen;

public class ConfigClientHelper {
    public static Screen getConfigScreen(Screen parent) {
        Screen screen = AutoConfigClient.getConfigScreen(ModConfig.class, parent).get();
        if (screen instanceof ConfigScreen configScreen) {
            configScreen.setSavingRunnable(() -> {
                ConfigHelper.save();
                if (DiggusMaximusClient.canEditServerLimits()) {
                    var common = ConfigHelper.getConfig().common;
                    ModClientNetworking.updateServerLimits(common.maxMinedBlocks, common.maxMineDistance);
                } else {
                    ModClientNetworking.requestServerLimits();
                }
            });
        }
        ModClientNetworking.requestServerLimits();
        return screen;
    }
}
