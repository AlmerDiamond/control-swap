package net.almer.control_swap.util;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record InputState(boolean forward, boolean backward, boolean left, boolean right,
                         boolean jump, boolean sprint, boolean sneak, double yaw, double pitch, boolean attack, boolean use, boolean drop, int selectedSlot) {

    public static StreamCodec<FriendlyByteBuf, InputState> STREAM_CODEC = new StreamCodec<FriendlyByteBuf, InputState>() {
        public InputState decode(final FriendlyByteBuf input) {
            short flags = input.readShort();
            boolean forward = (flags & 1) != 0;
            boolean backward = (flags & 2) != 0;
            boolean left = (flags & 4) != 0;
            boolean right = (flags & 8) != 0;
            boolean jump = (flags & 16) != 0;
            boolean sneak = (flags & 32) != 0;
            boolean sprint = (flags & 64) != 0;
            boolean attack = (flags & 128) != 0;
            boolean use = (flags & 256) != 0;
            boolean drop = (flags & 512) != 0;
            return new InputState(forward, backward, left, right, jump, sprint, sneak,
                    input.readDouble(), input.readDouble(), attack, use, drop, input.readInt());
        }
        public void encode(final FriendlyByteBuf output, final InputState value) {
            short flags = 0;
            flags = (short)(flags | (value.forward() ? 1 : 0));
            flags = (short)(flags | (value.backward() ? 2 : 0));
            flags = (short)(flags | (value.left() ? 4 : 0));
            flags = (short)(flags | (value.right() ? 8 : 0));
            flags = (short)(flags | (value.jump() ? 16 : 0));
            flags = (short)(flags | (value.sneak() ? 32 : 0));
            flags = (short)(flags | (value.sprint() ? 64 : 0));
            flags = (short)(flags | (value.attack() ? 128 : 0));
            flags = (short)(flags | (value.use() ? 256 : 0));
            flags = (short)(flags | (value.drop() ? 512 : 0));
            output.writeShort(flags);
            output.writeDouble(value.yaw());
            output.writeDouble(value.pitch());
            output.writeInt(value.selectedSlot());
        }
    };
    public static InputState EMPTY_STATE = new InputState(false, false, false, false, false, false, false, 0, 0, false, false, false, 0);
}
