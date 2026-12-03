package net.almer.control_swap;

import net.almer.control_swap.client.FaceNametagRenderer;
import net.almer.control_swap.mixin.MouseHandlerAccessor;
import net.almer.control_swap.mixin.MouseHandlerMixin;
import net.almer.control_swap.networking.*;
import net.almer.control_swap.util.InputManager;
import net.almer.control_swap.util.InputState;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.ScrollWheelHandler;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.AttackRange;
import net.minecraft.world.item.component.PiercingWeapon;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.joml.Vector2i;

import static com.mojang.text2speech.Narrator.LOGGER;

@Environment(EnvType.CLIENT)
public class ControlSwapClient implements ClientModInitializer {

    public static double rotX = 0;
    public static double rotY = 0;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if(client.player == null){
                InputManager.previousRemoteAttack = false;
                InputManager.previousRemoteUse = false;
                return;
            }
            if(InputManager.controlToTarget.containsKey(client.player.getUUID())){
                SendInputsC2SPayload payload = new SendInputsC2SPayload(new InputState(
                        client.options.keyUp.isDown(), client.options.keyDown.isDown(),
                        client.options.keyLeft.isDown(), client.options.keyRight.isDown(),
                        client.options.keyJump.isDown(), client.options.keySprint.isDown(),
                        client.options.keyShift.isDown(), rotX,
                        rotY, client.options.keyAttack.isDown(),
                        client.options.keyUse.isDown(), client.options.keyDrop.isDown(),
                        client.player.getInventory().getSelectedSlot()));
                ClientPlayNetworking.send(payload);
            }
            if (!InputManager.isControlled(client.player.getUUID())) {
                InputManager.previousRemoteAttack = false;
                InputManager.previousRemoteUse = false;
                InputManager.clearer();
                return;
            }
            this.continueAttack(InputManager.remoteAttack, client);
            if(InputManager.remoteAttack){
                if(!InputManager.previousRemoteAttack){
                    this.startAttack(client);
                    InputManager.previousRemoteAttack = true;
                }
            }
            else{
                InputManager.previousRemoteAttack = false;
            }
            if (InputManager.remoteUse) {
                if(!InputManager.previousRemoteUse){
                    this.startUseItem(client);
                    InputManager.previousRemoteUse = true;
                }
            }
            else{
                client.gameMode.releaseUsingItem(client.player);
                InputManager.previousRemoteUse = false;
            }
            if(InputManager.receivedState != null && InputManager.receivedState.drop()){
                if (!client.player.isSpectator() && client.player.drop(InputManager.receivedState.sprint())) {
                    client.player.swing(InteractionHand.MAIN_HAND);
                }
            }
            client.player.getInventory().setSelectedSlot(InputManager.targetSlot);
            ControlSwapClient.rotX = 0;
            ControlSwapClient.rotY = 0;
        });
        ClientPlayNetworking.registerGlobalReceiver(TransferInputsS2CPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                InputState state = payload.state();
                InputManager.receivedState = state;

                if (!InputManager.rotationInitialized) {
                    InputManager.targetYaw = context.player().getYRot();
                    InputManager.targetPitch = context.player().getXRot();

                    InputManager.rotationInitialized = true;
                }
                InputManager.targetYaw = state.yaw();
                InputManager.targetPitch = state.pitch();
                InputManager.remoteAttack = state.attack();
                InputManager.remoteUse = state.use();
            });
        });
        ClientPlayNetworking.registerGlobalReceiver(AskForInputsS2CPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                InputManager.controlToTarget.put(payload.controller(), payload.target());
                InputManager.targetToControl.put(payload.target(), payload.controller());
            });
        });
        ClientPlayNetworking.registerGlobalReceiver(TransferHotbarSlotS2CPayload.TYPE, (payload, context) ->{
            context.client().execute(() ->{
                InputManager.targetSlot = payload.slot();
            });
        });
        ClientPlayNetworking.registerGlobalReceiver(ControlClearS2CPayload.TYPE, (payload, context) ->{
            context.client().execute(() -> {
                InputManager.clearer();
            });
        });
        LevelRenderEvents.END_MAIN.register(context -> {
            if (Minecraft.getInstance().player == null || !InputManager.rotationInitialized) {
                return;
            }
            LocalPlayer player = Minecraft.getInstance().player;
            player.turn(InputManager.targetYaw, InputManager.targetPitch);
        });
        LevelRenderEvents.COLLECT_SUBMITS.register(FaceNametagRenderer::collect);
    }
    private boolean startAttack(Minecraft client) {
        if (client.hitResult == null) {
            LOGGER.error("Null returned as 'hitResult', this shouldn't happen!");
            if (client.gameMode.hasMissTime()) {
                client.missTime = 10;
            }
            return false;
        } else if (client.player.isHandsBusy()) {
            return false;
        } else if (client.gameMode.isSpectator()) {
            HitResult var8 = client.hitResult;
            if (var8 instanceof EntityHitResult) {
                EntityHitResult entityHitResult = (EntityHitResult)var8;
                client.gameMode.spectate(entityHitResult.getEntity());
            } else {
                client.gameMode.spectatorNoAction();
            }
            return true;
        } else {
            ItemStack heldItem = client.player.getItemInHand(InteractionHand.MAIN_HAND);
            if (!heldItem.isItemEnabled(client.level.enabledFeatures())) {
                return false;
            } else if (client.player.cannotAttackWithItem(heldItem, 0)) {
                return false;
            } else {
                boolean endAttack = false;
                PiercingWeapon piercingWeapon = (PiercingWeapon)heldItem.get(DataComponents.PIERCING_WEAPON);
                if (piercingWeapon != null) {
                    client.gameMode.piercingAttack(piercingWeapon);
                    client.player.swing(InteractionHand.MAIN_HAND);
                    return true;
                } else {
                    switch (client.hitResult.getType()) {
                        case ENTITY:
                            AttackRange customItemRange = (AttackRange)heldItem.get(DataComponents.ATTACK_RANGE);
                            if (customItemRange == null || customItemRange.isInRange(client.player, client.hitResult.getLocation())) {
                                client.gameMode.attack(client.player, ((EntityHitResult)client.hitResult).getEntity());
                            }
                            break;
                        case BLOCK:
                            BlockHitResult blockHit = (BlockHitResult)client.hitResult;
                            BlockPos pos = blockHit.getBlockPos();
                            if (!client.level.getBlockState(pos).isAir()) {
                                client.gameMode.startDestroyBlock(pos, blockHit.getDirection());
                                if (client.level.getBlockState(pos).isAir()) {
                                    endAttack = true;
                                }
                                break;
                            }
                        case MISS:
                            if (client.gameMode.hasMissTime()) {
                                client.missTime = 10;
                            }
                            client.player.resetAttackStrengthTicker();
                    }
                    client.player.swing(InteractionHand.MAIN_HAND);
                    return endAttack;
                }
            }
        }
    }
    private void continueAttack(final boolean down, Minecraft client) {
        if (!down) {
            client.missTime = 0;
        }
        if (!client.player.isUsingItem()) {
            ItemStack heldItem = client.player.getItemInHand(InteractionHand.MAIN_HAND);
            if (!heldItem.has(DataComponents.PIERCING_WEAPON)) {
                if (down && client.hitResult != null && client.hitResult.getType() == HitResult.Type.BLOCK) {
                    BlockHitResult blockHit = (BlockHitResult)client.hitResult;
                    BlockPos pos = blockHit.getBlockPos();
                    if (!client.level.getBlockState(pos).isAir()) {
                        Direction direction = blockHit.getDirection();
                        if (client.gameMode.continueDestroyBlock(pos, direction)) {
                            client.level.addBreakingBlockEffect(pos, direction);
                            client.player.swing(InteractionHand.MAIN_HAND);
                        }
                    }
                } else {
                    client.gameMode.stopDestroyBlock();
                }
            }
        }
    }
    private void startUseItem(Minecraft client) {
        if (!client.gameMode.isDestroying()) {
            if (!client.player.isHandsBusy()) {
                if (client.hitResult == null) {
                    LOGGER.warn("Null returned as 'hitResult', this shouldn't happen!");
                }
                for(InteractionHand hand : InteractionHand.values()) {
                    ItemStack heldItem = client.player.getItemInHand(hand);
                    if (!heldItem.isItemEnabled(client.level.enabledFeatures())) {
                        return;
                    }
                    if (client.hitResult != null) {
                        switch (client.hitResult.getType()) {
                            case ENTITY:
                                EntityHitResult entityHit = (EntityHitResult)client.hitResult;
                                Entity entity = entityHit.getEntity();
                                if (!client.level.getWorldBorder().isWithinBounds(entity.blockPosition())) {
                                    return;
                                }
                                if (client.player.isWithinEntityInteractionRange(entity, (double)0.0F)) {
                                    InteractionResult result = client.gameMode.interact(client.player, entity, entityHit, hand);
                                    if (result instanceof InteractionResult.Success) {
                                        InteractionResult.Success success = (InteractionResult.Success)result;
                                        if (success.swingSource() == InteractionResult.SwingSource.CLIENT) {
                                            client.player.swing(hand);
                                        }

                                        return;
                                    }
                                }
                                break;
                            case BLOCK:
                                BlockHitResult blockHit = (BlockHitResult)client.hitResult;
                                int oldCount = heldItem.getCount();
                                InteractionResult useResult = client.gameMode.useItemOn(client.player, hand, blockHit);
                                if (useResult instanceof InteractionResult.Success) {
                                    InteractionResult.Success success = (InteractionResult.Success)useResult;
                                    if (success.swingSource() == InteractionResult.SwingSource.CLIENT) {
                                        client.player.swing(hand);
                                        if (!heldItem.isEmpty() && (heldItem.getCount() != oldCount || client.player.hasInfiniteMaterials())) {
                                            client.gameRenderer.itemInHandRenderer.itemUsed(hand);
                                        }
                                    }

                                    return;
                                }
                                if (useResult instanceof InteractionResult.Fail) {
                                    return;
                                }
                        }
                    }
                    if (!heldItem.isEmpty()) {
                        InteractionResult useItemResult = client.gameMode.useItem(client.player, hand);
                        if (useItemResult instanceof InteractionResult.Success) {
                            InteractionResult.Success success = (InteractionResult.Success)useItemResult;
                            if (success.swingSource() == InteractionResult.SwingSource.CLIENT) {
                                client.player.swing(hand);
                            }
                            client.gameRenderer.itemInHandRenderer.itemUsed(hand);
                            return;
                        }
                    }
                }

            }
        }
    }
}
