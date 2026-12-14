package com.serilum.areas.fabric.cmds;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.serilum.areas.cmds.ClientCommandAreas;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;

public class FabricClientCommandAreas {
	public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
		dispatcher.register(ClientCommands.literal("areas")
			.requires((iCommandSender) -> iCommandSender.getEntity() instanceof Player)
			.executes((command) -> {
				FabricClientCommandSource source = command.getSource();
				Player player = source.getPlayer();
				return ClientCommandAreas.areas(player);
			})
			.then(ClientCommands.literal("map")
			.then(ClientCommands.argument("x", IntegerArgumentType.integer())
			.then(ClientCommands.argument("y", IntegerArgumentType.integer())
			.then(ClientCommands.argument("z", IntegerArgumentType.integer())
			.executes((command) -> {
				Player player = command.getSource().getPlayer();
				BlockPos signPos = new BlockPos(IntegerArgumentType.getInteger(command, "x"), IntegerArgumentType.getInteger(command, "y"), IntegerArgumentType.getInteger(command, "z"));
				return ClientCommandAreas.addMapWaypoint(player, signPos);
			})))))
		);
	}
}
