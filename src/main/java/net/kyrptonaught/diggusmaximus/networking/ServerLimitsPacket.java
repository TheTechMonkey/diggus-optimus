package net.kyrptonaught.diggusmaximus.networking;

import net.kyrptonaught.diggusmaximus.ModConstants;
import net.kyrptonaught.diggusmaximus.client.DiggusMaximusClient;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

public record ServerLimitsPacket(int maxBlocks, int maxDistance, boolean canEdit) implements CustomPacketPayload {
    public static final Type<ServerLimitsPacket> TYPE = new Type<>(Identifier.fromNamespaceAndPath(ModConstants.MOD_ID, "server_limits"));
    public static final StreamCodec<FriendlyByteBuf, ServerLimitsPacket> CODEC = StreamCodec.of(ServerLimitsPacket::write, ServerLimitsPacket::read);

    private static ServerLimitsPacket read(FriendlyByteBuf buf) {
        return new ServerLimitsPacket(buf.readVarInt(), buf.readVarInt(), buf.readBoolean());
    }

    private static void write(FriendlyByteBuf buf, ServerLimitsPacket packet) {
        buf.writeVarInt(packet.maxBlocks());
        buf.writeVarInt(packet.maxDistance());
        buf.writeBoolean(packet.canEdit());
    }

    public void handleClient() {
        DiggusMaximusClient.updateServerLimits(maxBlocks, maxDistance, canEdit);
    }

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
