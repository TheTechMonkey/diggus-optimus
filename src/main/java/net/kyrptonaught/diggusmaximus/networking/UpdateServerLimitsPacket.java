package net.kyrptonaught.diggusmaximus.networking;

import net.kyrptonaught.diggusmaximus.ModConstants;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

/** Operator request to change the server-enforced excavation limits. */
public record UpdateServerLimitsPacket(int maxBlocks, int maxDistance) implements CustomPacketPayload {
    public static final Type<UpdateServerLimitsPacket> TYPE = new Type<>(
        Identifier.fromNamespaceAndPath(ModConstants.MOD_ID, "update_server_limits"));
    public static final StreamCodec<FriendlyByteBuf, UpdateServerLimitsPacket> CODEC =
        StreamCodec.of(UpdateServerLimitsPacket::write, UpdateServerLimitsPacket::read);

    private static UpdateServerLimitsPacket read(FriendlyByteBuf buf) {
        return new UpdateServerLimitsPacket(buf.readVarInt(), buf.readVarInt());
    }

    private static void write(FriendlyByteBuf buf, UpdateServerLimitsPacket packet) {
        buf.writeVarInt(packet.maxBlocks());
        buf.writeVarInt(packet.maxDistance());
    }

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
