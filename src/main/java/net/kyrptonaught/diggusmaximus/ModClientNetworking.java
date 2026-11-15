package net.kyrptonaught.diggusmaximus;

import net.kyrptonaught.diggusmaximus.fabric.ModClientNetworkingImpl;
import net.kyrptonaught.diggusmaximus.networking.ExcavatePacket;
import net.kyrptonaught.diggusmaximus.networking.UpdateServerLimitsPacket;

public class ModClientNetworking {
    public static void sendExcavatePacket(ExcavatePacket packet) {
        ModClientNetworkingImpl.sendExcavatePacket(packet);
    }

    public static void requestServerLimits() {
        ModClientNetworkingImpl.requestServerLimits();
    }

    public static void updateServerLimits(int maxBlocks, int maxDistance) {
        ModClientNetworkingImpl.updateServerLimits(new UpdateServerLimitsPacket(maxBlocks, maxDistance));
    }

    public static void registerPackets() {
        ModClientNetworkingImpl.registerPackets();
    }
}
