package com.serilum.areas.cmds;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.natamus.collective.compat.MapModCompatibility;
import com.natamus.collective.data.BlockEntityData;
import com.natamus.collective.functions.MessageFunctions;
import com.serilum.areas.objects.AreaObject;
import com.serilum.areas.util.Util;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class ClientCommandAreas {
	private static final Minecraft mc = Minecraft.getInstance();

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("areas")
			.requires((iCommandSender) -> iCommandSender.getEntity() instanceof Player)
			.executes((command) -> {
				return areas(mc.player);
			})
			.then(Commands.literal("map")
			.then(Commands.argument("x", IntegerArgumentType.integer())
			.then(Commands.argument("y", IntegerArgumentType.integer())
			.then(Commands.argument("z", IntegerArgumentType.integer())
			.executes((command) -> {
				BlockPos signPos = new BlockPos(IntegerArgumentType.getInteger(command, "x"), IntegerArgumentType.getInteger(command, "y"), IntegerArgumentType.getInteger(command, "z"));
				return addMapWaypoint(mc.player, signPos);
			})))))
		);
	}

	public static int areas(Player player) {
		if (player == null) {
			return 0;
		}

		Level level = player.level();

		Vec3 playerVec = player.position();
		boolean sentFirst = false;
		boolean showMapLinks = MapModCompatibility.isMapModLoaded();
		List<String> linkedAreaNames = new ArrayList<>();

		BlockPos playerPos = player.blockPosition();

		List<BlockEntity> blockEntitiesAround = new ArrayList<BlockEntity>();
		blockEntitiesAround.addAll(BlockEntityData.getCachedBlockEntities(BlockEntityTypes.SIGN, level));
		blockEntitiesAround.addAll(BlockEntityData.getCachedBlockEntities(BlockEntityTypes.HANGING_SIGN, level));

		for (BlockEntity nearbyBlockEntity : blockEntitiesAround) {
			BlockPos signPos = nearbyBlockEntity.getBlockPos();
			if (!signPos.closerThan(playerPos, 200)) {
				continue;
			}

			AreaObject areaObject = Util.getAreaSign(level, signPos);
			if (areaObject == null) {
				continue;
			}

			if (!sentFirst) {
				MessageFunctions.sendClientTranslatableMessage(player, "collective.areas.message.areasignpositions", ChatFormatting.DARK_GREEN);
				sentFirst = true;
			}

			String areaName = "";
			if (!areaObject.areaName.isEmpty()) {
				areaName = areaObject.areaName + " ";
			}

			double distance = Math.round(Math.sqrt(signPos.distSqr(new Vec3i(Mth.floor(playerVec.x), Mth.floor(playerVec.y), Mth.floor(playerVec.z)))) * 100.0) / 100.0;

			MutableComponent signLocation = MessageFunctions.getTranslatableMessageComponent(player, "collective.areas.message.signlocation", areaName, signPos.getX(), signPos.getY(), signPos.getZ(), distance);
			MutableComponent signLine = Component.literal(" ").append(signLocation).withStyle(ChatFormatting.YELLOW);
			if (showMapLinks && Util.shouldShowMapLink(areaObject, linkedAreaNames)) {
				signLine.append(" ").append(Util.getMapLink(areaObject));
				linkedAreaNames.add(areaObject.areaName);
			}

			MessageFunctions.sendClientMessage(player, signLine);
		}

		if (!sentFirst) {
			MessageFunctions.sendClientTranslatableMessage(player, "collective.areas.message.areasignsaround", ChatFormatting.DARK_GREEN);
		}

		return 1;
	}

	public static int addMapWaypoint(Player player, BlockPos signPos) {
		if (player == null || !MapModCompatibility.isMapModLoaded()) {
			return 0;
		}

		AreaObject areaObject = Util.getAreaSign(player.level(), signPos);
		if (areaObject == null || areaObject.areaName.isEmpty()) {
			MessageFunctions.sendClientTranslatableMessage(player, "collective.areas.message.mapnosign", ChatFormatting.RED);
			return 0;
		}

		Util.addAreaWaypoint(areaObject);
		return 1;
	}
}
