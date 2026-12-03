package net.almer.control_swap.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.platform.InputConstants;
import net.almer.control_swap.ControlSwap;
import net.almer.control_swap.ControlSwapClient;
import net.almer.control_swap.networking.SendHotbarSlotC2SPayload;
import net.almer.control_swap.util.InputManager;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.ScrollWheelHandler;
import net.minecraft.util.SmoothDouble;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import org.joml.Vector2i;
import org.objectweb.asm.Type;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import java.lang.classfile.TypeKind;

@Mixin(MouseHandler.class)
public class MouseHandlerMixin {
    @Shadow
    @Final
    private Minecraft minecraft;
    @Shadow
    @Final
    private SmoothDouble smoothTurnX;
    @Shadow
    private double accumulatedDX;
    @Shadow
    @Final
    private SmoothDouble smoothTurnY;
    @Shadow
    private double accumulatedDY;

    @Inject(method = "turnPlayer", at = @At("HEAD"), cancellable = true)
    private void controlSwap$applyRemoteRotation(final double mousea, CallbackInfo ci) {
        if(InputManager.controlToTarget.containsKey(this.minecraft.player.getUUID())) {
            Player player = this.minecraft.level.getPlayerByUUID(InputManager.controlToTarget.get(this.minecraft.player.getUUID()));
            if(player == null){
                return;
            }
            double ss = (Double) this.minecraft.options.sensitivity().get() * (double) 0.6F + (double) 0.2F;
            double sensitivityMod = ss * ss * ss;
            double sens = sensitivityMod * (double) 8.0F;
            double xo;
            double yo;
            if (this.minecraft.options.smoothCamera) {
                double dx = this.smoothTurnX.getNewDeltaValue(this.accumulatedDX * sens, mousea * sens);
                double dy = this.smoothTurnY.getNewDeltaValue(this.accumulatedDY * sens, mousea * sens);
                xo = dx;
                yo = dy;
            } else if (this.minecraft.options.getCameraType().isFirstPerson() && player.isScoping()) {
                this.smoothTurnX.reset();
                this.smoothTurnY.reset();
                xo = this.accumulatedDX * sensitivityMod;
                yo = this.accumulatedDY * sensitivityMod;
            } else {
                this.smoothTurnX.reset();
                this.smoothTurnY.reset();
                xo = this.accumulatedDX * sens;
                yo = this.accumulatedDY * sens;
            }

            this.minecraft.getTutorial().onMouse(xo, yo);
            if (player != null) {
                ControlSwapClient.rotX = (Boolean) this.minecraft.options.invertMouseX().get() ? -xo : xo;
                ControlSwapClient.rotY = (Boolean) this.minecraft.options.invertMouseY().get() ? -yo : yo;
            }
            ci.cancel();
        }
    }
    @Inject(method = "onScroll", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getInventory()Lnet/minecraft/world/entity/player/Inventory;", shift = At.Shift.BEFORE),
            cancellable = true)
    private void controlSwap$onScroll(long handle, double xoffset, double yoffset, CallbackInfo ci){
        boolean discreteScroll = (Boolean)this.minecraft.options.discreteMouseScroll().get();
        double scrollSensitivity = (Double)this.minecraft.options.mouseWheelSensitivity().get();
        double scaledXOffset = (discreteScroll ? Math.signum(xoffset) : xoffset) * scrollSensitivity;
        double scaledYOffset = (discreteScroll ? Math.signum(yoffset) : yoffset) * scrollSensitivity;
        Vector2i wheelXY = ((MouseHandlerAccessor)(Object)this).controlSwap$scrollWheelHandler().onMouseScroll(scaledXOffset, scaledYOffset);
        int wheel = wheelXY.y == 0 ? -wheelXY.x : wheelXY.y;
        if(InputManager.controlToTarget.containsKey(this.minecraft.player.getUUID())) {
            if(InputManager.receivedState == null){
                return;
            }
            ClientPlayNetworking.send(new SendHotbarSlotC2SPayload(ScrollWheelHandler.getNextScrollWheelSelection((double) wheel, InputManager.receivedState.selectedSlot(), Inventory.getSelectionSize())));
            ci.cancel();
        }
    }
}
