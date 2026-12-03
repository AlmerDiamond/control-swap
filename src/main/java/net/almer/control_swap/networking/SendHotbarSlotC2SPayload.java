package net.almer.control_swap.networking;

import net.almer.control_swap.ControlSwap;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record SendHotbarSlotC2SPayload(int slot) implements CustomPacketPayload {
    public static final Identifier SEND_SLOT_PAYLOAD_ID = Identifier.fromNamespaceAndPath(ControlSwap.MOD_ID, "send_slot");
    public static final CustomPacketPayload.Type<SendHotbarSlotC2SPayload> TYPE = new CustomPacketPayload.Type<>(SEND_SLOT_PAYLOAD_ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, SendHotbarSlotC2SPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, SendHotbarSlotC2SPayload::slot, SendHotbarSlotC2SPayload::new);
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
