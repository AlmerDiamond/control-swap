package net.almer.control_swap.mixin;

import net.almer.control_swap.util.InputManager;
import net.almer.control_swap.util.InputState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin extends ClientInputMixin{

    @Inject(method = "tick", at = @At("TAIL"))
    private void controlSwap$applyRemoteInput(CallbackInfo ci) {
        if(Minecraft.getInstance().player == null){
            return;
        }
        if(!InputManager.isControlled(Minecraft.getInstance().player.getUUID())){
            return;
        }
        InputState state = InputManager.receivedState;
        if (state == null) {
            return;
        }
        this.keyPresses = new Input(
                state.forward(),
                state.backward(),
                state.left(),
                state.right(),
                state.jump(),
                state.sneak(),
                state.sprint());
        float forward = calculateImpulse(state.forward(), state.backward());
        float left = calculateImpulse(state.left(), state.right());
        this.moveVector = new Vec2(left, forward).normalized();
    }
    @Unique
    private static float calculateImpulse(boolean positive, boolean negative) {
        if (positive == negative) {
            return 0.0F;
        }
        return positive ? 1.0F : -1.0F;
    }
}
