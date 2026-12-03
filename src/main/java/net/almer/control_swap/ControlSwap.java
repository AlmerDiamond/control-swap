package net.almer.control_swap;

import net.almer.control_swap.commands.ModCommands;
import net.almer.control_swap.networking.*;
import net.almer.control_swap.util.InputManager;
import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ControlSwap implements ModInitializer {
	public static final String MOD_ID = "control-swap";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModCommands.initialize();
		InputManager.initialize();

		PayloadTypeRegistry.clientboundPlay().register(TransferInputsS2CPayload.TYPE, TransferInputsS2CPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(AskForInputsS2CPayload.TYPE, AskForInputsS2CPayload.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(SendInputsC2SPayload.TYPE, SendInputsC2SPayload.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(SendHotbarSlotC2SPayload.TYPE, SendHotbarSlotC2SPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(TransferHotbarSlotS2CPayload.TYPE, TransferHotbarSlotS2CPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(ControlClearS2CPayload.TYPE, ControlClearS2CPayload.CODEC);

		ServerPlayNetworking.registerGlobalReceiver(SendInputsC2SPayload.TYPE, (payload, context) ->{
			InputManager.controls.put(context.player().getUUID(), payload.state());
		});
		ServerPlayNetworking.registerGlobalReceiver(SendHotbarSlotC2SPayload.TYPE, (payload, context) ->{
			InputManager.slotToTarget.put(InputManager.controlToTarget.get(context.player().getUUID()), payload.slot());
		});
	}
}
