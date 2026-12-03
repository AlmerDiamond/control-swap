package net.almer.control_swap.mixin;

import net.almer.control_swap.util.InputManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow
    public LocalPlayer player;

    @Inject(method = "handleKeybinds", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;consumeClick()Z",
            ordinal = 7, shift = At.Shift.BEFORE, by = -2), cancellable = true)
    private void controlSwap$blockClicks(CallbackInfo ci){
        if(InputManager.isControlled(this.player.getUUID())){
            ci.cancel();
        }
    }
}
