package net.almer.control_swap.networking;

import net.almer.control_swap.ControlSwap;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.UUID;

public record ControlClearS2CPayload(UUID target) implements CustomPacketPayload {
    public static final Identifier CONTROL_CLEAR_PAYLOAD_ID = Identifier.fromNamespaceAndPath(ControlSwap.MOD_ID, "control_clear");
    public static final CustomPacketPayload.Type<ControlClearS2CPayload> TYPE = new CustomPacketPayload.Type<>(CONTROL_CLEAR_PAYLOAD_ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, ControlClearS2CPayload> CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, ControlClearS2CPayload::target, ControlClearS2CPayload::new);
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
