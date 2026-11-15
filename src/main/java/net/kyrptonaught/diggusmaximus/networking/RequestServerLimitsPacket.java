package net.kyrptonaught.diggusmaximus.networking;

import net.kyrptonaught.diggusmaximus.ModConstants;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

/** Client request for the server's current excavation limits. */
public record RequestServerLimitsPacket() implements CustomPacketPayload {
    public static final RequestServerLimitsPacket INSTANCE = new RequestServerLimitsPacket();
    public static final Type<RequestServerLimitsPacket> TYPE = new Type<>(
        Identifier.fromNamespaceAndPath(ModConstants.MOD_ID, "request_server_limits"));
    public static final StreamCodec<FriendlyByteBuf, RequestServerLimitsPacket> CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
