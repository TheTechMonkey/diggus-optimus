package net.kyrptonaught.diggusmaximus.fabric;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.kyrptonaught.diggusmaximus.networking.ExcavateFailedPacket;
import net.kyrptonaught.diggusmaximus.networking.ExcavatePacket;
import net.kyrptonaught.diggusmaximus.networking.RequestServerLimitsPacket;
import net.kyrptonaught.diggusmaximus.networking.ServerLimitsPacket;
import net.kyrptonaught.diggusmaximus.networking.UpdateServerLimitsPacket;

public class ModClientNetworkingImpl {
    public static void sendExcavatePacket(ExcavatePacket packet) {
        if (!ClientPlayNetworking.canSend(ExcavatePacket.TYPE)) {
            return;
        }

        ClientPlayNetworking.send(packet);
    }

    public static void requestServerLimits() {
        if (ClientPlayNetworking.canSend(RequestServerLimitsPacket.TYPE)) {
            ClientPlayNetworking.send(RequestServerLimitsPacket.INSTANCE);
        }
    }

    public static void updateServerLimits(UpdateServerLimitsPacket packet) {
        if (ClientPlayNetworking.canSend(UpdateServerLimitsPacket.TYPE)) {
            ClientPlayNetworking.send(packet);
        }
    }

    public static void registerPackets() {
        ClientPlayNetworking.registerGlobalReceiver(ExcavateFailedPacket.TYPE, (payload, context) -> {
            ExcavateFailedPacket.handleClient(context.player(), payload);
        });
        ClientPlayNetworking.registerGlobalReceiver(ServerLimitsPacket.TYPE, (payload, context) -> payload.handleClient());
    }
}
