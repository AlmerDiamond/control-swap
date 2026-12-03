package net.almer.control_swap.util;

import net.almer.control_swap.networking.TransferHotbarSlotS2CPayload;
import net.almer.control_swap.networking.TransferInputsS2CPayload;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class InputManager {
    public static Map<UUID, UUID> controlToTarget = new HashMap<>();
    public static Map<UUID, InputState> controls = new HashMap<>();
    public static Map<UUID, Integer> slotToTarget = new HashMap<>();
    public static Map<UUID, UUID> targetToControl = new HashMap<>();

    public static InputState receivedState = null;

    public static double targetYaw = 0;
    public static double targetPitch = 0;

    public static boolean rotationInitialized = false;

    public static boolean remoteAttack = false;
    public static boolean remoteUse = false;
    public static boolean previousRemoteAttack = false;
    public static boolean previousRemoteUse = false;

    public static int targetSlot = 0;

    public static void initialize(){
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (var entry : controlToTarget.entrySet()) {
                UUID controllerId = entry.getKey();
                UUID targetId = entry.getValue();
                ServerPlayer controller = server.getPlayerList().getPlayer(controllerId);
                ServerPlayer target = server.getPlayerList().getPlayer(targetId);
                if (controller == null || target == null) {
                    continue;
                }
                InputState state = controls.get(controllerId);
                if(state == null){
                    continue;
                }
                ServerPlayNetworking.send(target, new TransferInputsS2CPayload(state));
                if(slotToTarget.containsKey(targetId)){
                    ServerPlayNetworking.send(target, new TransferHotbarSlotS2CPayload(slotToTarget.get(targetId)));
                }
            }
        });
    }
    public static boolean isControlled(UUID target){
        return controlToTarget.containsValue(target);
    }
    public static void clearer(){
        InputManager.controlToTarget.clear();
        InputManager.controls.clear();
        InputManager.slotToTarget.clear();
        InputManager.rotationInitialized = false;
        InputManager.targetToControl.clear();
    }
}
