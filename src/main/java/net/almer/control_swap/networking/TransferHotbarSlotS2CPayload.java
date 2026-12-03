package net.almer.control_swap.networking;

import net.almer.control_swap.ControlSwap;
import net.almer.control_swap.util.InputState;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record TransferHotbarSlotS2CPayload(int slot) implements CustomPacketPayload {
    public static final Identifier TRANSFER_SLOT_PAYLOAD_ID = Identifier.fromNamespaceAndPath(ControlSwap.MOD_ID, "transfer_slot");
    public static final CustomPacketPayload.Type<TransferHotbarSlotS2CPayload> TYPE = new CustomPacketPayload.Type<>(TRANSFER_SLOT_PAYLOAD_ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, TransferHotbarSlotS2CPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, TransferHotbarSlotS2CPayload::slot, TransferHotbarSlotS2CPayload::new);
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
