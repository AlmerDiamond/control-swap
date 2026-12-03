package net.almer.control_swap.networking;

import net.almer.control_swap.ControlSwap;
import net.almer.control_swap.util.InputState;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.UUID;

public record TransferInputsS2CPayload(InputState state) implements CustomPacketPayload {

    public static final Identifier TRANSFER_INPUTS_PAYLOAD_ID = Identifier.fromNamespaceAndPath(ControlSwap.MOD_ID, "transfer_inputs");
    public static final CustomPacketPayload.Type<TransferInputsS2CPayload> TYPE = new CustomPacketPayload.Type<>(TRANSFER_INPUTS_PAYLOAD_ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, TransferInputsS2CPayload> CODEC = StreamCodec.composite(
            InputState.STREAM_CODEC, TransferInputsS2CPayload::state, TransferInputsS2CPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
