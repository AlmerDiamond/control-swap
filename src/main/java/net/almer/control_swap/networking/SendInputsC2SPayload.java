package net.almer.control_swap.networking;

import net.almer.control_swap.ControlSwap;
import net.almer.control_swap.util.InputState;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.UUID;

public record SendInputsC2SPayload(InputState state) implements CustomPacketPayload {
    public static final Identifier SEND_INPUTS_PAYLOAD_ID = Identifier.fromNamespaceAndPath(ControlSwap.MOD_ID, "send_inputs");
    public static final CustomPacketPayload.Type<SendInputsC2SPayload> TYPE = new CustomPacketPayload.Type<>(SEND_INPUTS_PAYLOAD_ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, SendInputsC2SPayload> CODEC = StreamCodec.composite(
            InputState.STREAM_CODEC, SendInputsC2SPayload::state, SendInputsC2SPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
