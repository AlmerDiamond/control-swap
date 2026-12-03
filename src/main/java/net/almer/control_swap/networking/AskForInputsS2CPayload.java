package net.almer.control_swap.networking;

import net.almer.control_swap.ControlSwap;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.UUID;

public record AskForInputsS2CPayload(UUID controller, UUID target) implements CustomPacketPayload {
    public static final Identifier ASK_FOR_INPUTS_PAYLOAD_ID = Identifier.fromNamespaceAndPath(ControlSwap.MOD_ID, "ask_for_inputs");
    public static final CustomPacketPayload.Type<AskForInputsS2CPayload> TYPE = new CustomPacketPayload.Type<>(ASK_FOR_INPUTS_PAYLOAD_ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, AskForInputsS2CPayload> CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, AskForInputsS2CPayload::controller,
            UUIDUtil.STREAM_CODEC, AskForInputsS2CPayload::target, AskForInputsS2CPayload::new);
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
