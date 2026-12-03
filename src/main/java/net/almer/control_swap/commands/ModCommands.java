package net.almer.control_swap.commands;

import net.almer.control_swap.ControlSwap;
import net.almer.control_swap.ControlSwapClient;
import net.almer.control_swap.networking.AskForInputsS2CPayload;
import net.almer.control_swap.networking.ControlClearS2CPayload;
import net.almer.control_swap.util.InputManager;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.particles.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.UUID;

public class ModCommands {
    public static void initialize(){
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(Commands.literal("controls")
                    .then(Commands.literal("swap")
                            .then(Commands.argument("player1", EntityArgument.player())
                                    .then(Commands.argument("player2", EntityArgument.player())
                                            .executes((context) -> {
                                                swapper(EntityArgument.getPlayer(context, "player1"),
                                                        EntityArgument.getPlayer(context, "player2"));
                                                return 1;
                                            })
                                            .then(Commands.argument("player3", EntityArgument.player())
                                                    .executes((context) -> {
                                                        swapper(EntityArgument.getPlayer(context, "player1"),
                                                                EntityArgument.getPlayer(context, "player2"),
                                                                EntityArgument.getPlayer(context, "player3"));
                                                        return 1;
                                                    })
                                                    .then(Commands.argument("player4", EntityArgument.player())
                                                            .executes((context) -> {
                                                                swapper(EntityArgument.getPlayer(context, "player1"),
                                                                        EntityArgument.getPlayer(context, "player2"),
                                                                        EntityArgument.getPlayer(context, "player3"),
                                                                        EntityArgument.getPlayer(context, "player4"));
                                                                return 1;
                                                            })
                                                            .then(Commands.argument("player5", EntityArgument.player())
                                                                    .executes((context) -> {
                                                                        swapper(EntityArgument.getPlayer(context, "player1"),
                                                                                EntityArgument.getPlayer(context, "player2"),
                                                                                EntityArgument.getPlayer(context, "player3"),
                                                                                EntityArgument.getPlayer(context, "player4"),
                                                                                EntityArgument.getPlayer(context, "player5"));
                                                                        return 1;
                                                                    })
                                                            )
                                                    )
                                            )
                                    )
                            )
                    )
                    .then(Commands.literal("clear")
                            .executes((context) ->{
                                for(var entry : InputManager.controlToTarget.entrySet()){
                                    ServerPlayNetworking.send((ServerPlayer) context.getSource().getLevel().getPlayerByUUID(entry.getValue()),
                                            new ControlClearS2CPayload(entry.getValue()));
                                }
                                InputManager.clearer();
                                return 1;
                            })
                    )
            );
        });
    }
    private static void swapper(Player... players){
        try {
            for (int i = 0; i < players.length; i++) {
                UUID controller = players[i].getUUID();
                UUID target = (i == players.length - 1) ? players[0].getUUID() : players[i + 1].getUUID();
                int particleCnt = 8;
                for (int a = 0; a < particleCnt; a++) {
                    double x = Math.cos(Math.toRadians(360.0 * a / particleCnt)) + players[i].getX();
                    double z = Math.sin(Math.toRadians(360.0 * a / particleCnt)) + players[i].getZ();
                    ServerLevel level = (ServerLevel) players[i].level();
                    level.sendParticles((ServerPlayer) players[i], ParticleTypes.CLOUD, true,
                            false, x, players[i].getY() + 1, z, 1, 0, 0.1, 0, 0.1);
                }
                InputManager.controlToTarget.put(controller, target);
                InputManager.targetToControl.put(target, controller);
            }
            for (var entry : InputManager.controlToTarget.entrySet()) {
                for (int i = 0; i < players.length; i++) {
                    ServerPlayNetworking.send((ServerPlayer) players[i], new AskForInputsS2CPayload(entry.getKey(), entry.getValue()));
                }
            }
        }
        catch (NullPointerException e){
        }
    }
}
