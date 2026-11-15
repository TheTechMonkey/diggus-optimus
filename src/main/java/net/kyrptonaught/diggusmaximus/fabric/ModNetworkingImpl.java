package net.kyrptonaught.diggusmaximus.fabric;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.kyrptonaught.diggusmaximus.config.ConfigHelper;
import net.kyrptonaught.diggusmaximus.networking.ExcavateFailedPacket;
import net.kyrptonaught.diggusmaximus.networking.ExcavatePacket;
import net.kyrptonaught.diggusmaximus.networking.RequestServerLimitsPacket;
import net.kyrptonaught.diggusmaximus.networking.ServerLimitsPacket;
import net.kyrptonaught.diggusmaximus.networking.UpdateServerLimitsPacket;
import net.minecraft.server.level.ServerPlayer;

public class ModNetworkingImpl {
    public static void sendFailedPacket(ServerPlayer player, ExcavateFailedPacket packet) {
        if (!ServerPlayNetworking.canSend(player, ExcavateFailedPacket.TYPE)) {
            return;
        }

        ServerPlayNetworking.send(player, packet);
    }

    public static void sendServerLimits(ServerPlayer player, ServerLimitsPacket packet) {
        if (ServerPlayNetworking.canSend(player, ServerLimitsPacket.TYPE)) {
            ServerPlayNetworking.send(player, packet);
        }
    }

    public static void registerPackets() {
        PayloadTypeRegistry.serverboundPlay().register(ExcavatePacket.TYPE, ExcavatePacket.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(RequestServerLimitsPacket.TYPE, RequestServerLimitsPacket.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(UpdateServerLimitsPacket.TYPE, UpdateServerLimitsPacket.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ExcavateFailedPacket.TYPE, ExcavateFailedPacket.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ServerLimitsPacket.TYPE, ServerLimitsPacket.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(ExcavatePacket.TYPE, (payload, context) -> {
            ExcavatePacket.handleServer(context.player(), payload);
        });

        ServerPlayNetworking.registerGlobalReceiver(RequestServerLimitsPacket.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            player.level().getServer().execute(() -> {
                var common = ConfigHelper.getConfig().common;
                sendCurrentLimits(player);
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(UpdateServerLimitsPacket.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            player.level().getServer().execute(() -> {
                var server = player.level().getServer();
                boolean operator = server.isSingleplayerOwner(player.nameAndId())
                    || server.getPlayerList().isOp(player.nameAndId());
                if (operator) {
                    var common = ConfigHelper.getConfig().common;
                    common.maxMinedBlocks = Math.max(1, Math.min(2048, payload.maxBlocks()));
                    common.maxMineDistance = Math.max(1, Math.min(128, payload.maxDistance()));
                    common.update();
                    ConfigHelper.save();
                    for (ServerPlayer onlinePlayer : server.getPlayerList().getPlayers()) {
                        sendCurrentLimits(onlinePlayer);
                    }
                } else {
                    sendCurrentLimits(player);
                }
            });
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            sendCurrentLimits(handler.getPlayer());
        });
    }

    private static void sendCurrentLimits(ServerPlayer player) {
        var server = player.level().getServer();
        var common = ConfigHelper.getConfig().common;
        boolean operator = server.isSingleplayerOwner(player.nameAndId())
            || server.getPlayerList().isOp(player.nameAndId());
        sendServerLimits(player, new ServerLimitsPacket(common.maxMinedBlocks, common.maxMineDistance, operator));
    }
}
