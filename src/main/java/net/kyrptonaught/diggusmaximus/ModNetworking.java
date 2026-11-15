package net.kyrptonaught.diggusmaximus;

import net.kyrptonaught.diggusmaximus.fabric.ModNetworkingImpl;
import net.kyrptonaught.diggusmaximus.networking.ExcavateFailedPacket;
import net.kyrptonaught.diggusmaximus.networking.ExcavatePacket;
import net.kyrptonaught.diggusmaximus.networking.ServerLimitsPacket;
import net.minecraft.server.level.ServerPlayer;

public class ModNetworking {
    public static void sendFailedPacket(ServerPlayer player, ExcavateFailedPacket packet) {
        ModNetworkingImpl.sendFailedPacket(player, packet);
    }

    public static void sendServerLimits(ServerPlayer player, ServerLimitsPacket packet) {
        ModNetworkingImpl.sendServerLimits(player, packet);
    }

    public static void registerPackets() {
        ModNetworkingImpl.registerPackets();
    }
}
