package com.serilum.areas.util;

import com.natamus.collective.compat.MapModClientCompatibility;
import com.natamus.collective.compat.MapModCompatibility;
import com.natamus.collective.data.GlobalVariables;
import com.natamus.collective.functions.BlockPosFunctions;
import com.natamus.collective.functions.ColourFunctions;
import com.natamus.collective.functions.DataFunctions;
import com.natamus.collective.functions.HashMapFunctions;
import com.natamus.collective.functions.MessageFunctions;
import com.natamus.collective.functions.SignFunctions;
import com.natamus.collective.functions.TileEntityFunctions;
import com.serilum.areas.callbacks.AreaCallback;
import com.serilum.areas.config.ConfigHandler;
import com.serilum.areas.data.AreaVariables;
import com.serilum.areas.data.ClientConstants;
import com.serilum.areas.data.GUIVariables;
import com.serilum.areas.functions.ZoneFunctions;
import com.serilum.areas.objects.AreaObject;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.HangingSignEditScreen;
import net.minecraft.client.gui.screens.inventory.SignEditScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.storage.LevelResource;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class Util {
	public static AreaObject getAreaSign(Level level, BlockPos signPos) {
		BlockEntity blockEntity = level.getBlockEntity(signPos);
		if (!(blockEntity instanceof SignBlockEntity)) {
			return null;
		}

		SignBlockEntity signBlockEntity = (SignBlockEntity)blockEntity;
		
		StringBuilder areaNameBuilder = new StringBuilder();
		String rgb = "";
		String areaType = "Area";
		int radius = ConfigHandler.defaultAreaRadius;

		List<String> signLines = SignFunctions.getSignText(blockEntity);

		HashMap<BlockPos, AreaObject> areaObjectHashMap = HashMapFunctions.computeIfAbsent(AreaVariables.areaObjects, level, k -> new HashMap<BlockPos, AreaObject>());
		if (areaObjectHashMap != null) {
			if (areaObjectHashMap.containsKey(signPos)) {
				AreaObject cachedAreaObject = areaObjectHashMap.get(signPos);
				if (cachedAreaObject.signLines.equals(signLines)) {
					return cachedAreaObject;
				}
				else {
					AreaVariables.areaObjects.get(level).remove(signPos);
				}
			}
		}

		int i = -1;
		for (String line : signLines) {
			i += 1;
			if (i == 0) {
				if (!ZoneFunctions.hasZonePrefix(line)) {
					return null;
				}
				areaType = ZoneFunctions.getZoneType(line);
			}
			else if (i > 3) {
				break;
			}

			if (line.length() < 1) {
				continue;
			}
			
			Integer possibleradius = ZoneFunctions.getRadius(line.toLowerCase());
			if (possibleradius >= 0) {
				radius = possibleradius;
				continue;
			}

			String possiblergb = ZoneFunctions.getZoneRGB(line.toLowerCase());
			if (!possiblergb.equals("")) {
				rgb = possiblergb;
				continue;
			}
			
			if (ZoneFunctions.hasZonePrefix(line)) {
				continue;
			}
			
			if (!areaNameBuilder.toString().equals("")) {
				areaNameBuilder.append(" ");
			}
			areaNameBuilder.append(line);
		}

		String areaName = areaNameBuilder.toString();

		return new AreaObject(level, signPos, areaName, radius, rgb, signLines, areaType);
	}

	public static void updateAreaSign(Level level, BlockPos signPos, SignBlockEntity signBlockEntity, List<String> signLines, String areaName, String zonePrefix, String rgb, int radius, boolean customrgb) {
		boolean setradius = false;
		int maxradius = ConfigHandler.radiusAroundPlayerToCheckForSigns;
		if (radius > maxradius) {
			radius = maxradius;
			setradius = true;
		}

		int i;
		StringBuilder areaNameBuilder = new StringBuilder();

		boolean shouldUpdateSign = false;
		if (areaName.trim().equals("")) {
			List<String> newSignContentList = new ArrayList<String>();

			newSignContentList.add("[" + zonePrefix + "] " + radius);
			if (customrgb) {
				newSignContentList.add("[RGB] " + rgb);
			}
			else {
				newSignContentList.add("");
			}

			if (ConfigHandler.giveUnnamedAreasRandomName) {
				String randomname = getRandomAreaName();
				for (String word : randomname.split(" ")) {
					if (newSignContentList.size() == 8) {
						break;
					}
					newSignContentList.add(word);
				}
			}
			else {
				newSignContentList.add("Unnamed area");
			}

			i = 0;
			SignText signText = signBlockEntity.getFrontText();
			for (String line : newSignContentList) {
				if (i > 3) {
					break;
				}

				signText = signText.setMessage(i, Component.literal(line));
				i+=1;
			}
			signBlockEntity.setText(signText, true);

			shouldUpdateSign = true;
		}

		if (!shouldUpdateSign) {
			if (radius == 0 || setradius) {
				i = 0;
				for (String line : signLines) {
					if (i == 0) {
						line = "[" + zonePrefix + "] " + radius;
					}
					else if (i > 3) {
						break;
					}

					signBlockEntity.getFrontText().setMessage(i, Component.literal(line));
					i+=1;
				}

				shouldUpdateSign = true;
			}
		}

		if (shouldUpdateSign) {
			TileEntityFunctions.updateTileEntity(level, signPos, signBlockEntity);
		}
	}

	public static void enterArea(AreaObject areaObject, Player player) {
		if (playerIsEditingASign()) {
			return;
		}

		AreaObject currentAreaObject = getAreaSign(areaObject.level, areaObject.location);
		if (currentAreaObject.signLines != areaObject.signLines) {
			AreaVariables.enteredAreas.remove(areaObject);
			AreaVariables.areaObjects.get(areaObject.level).put(areaObject.location, currentAreaObject);
			areaObject = currentAreaObject;
		}

		if (!AreaVariables.enteredAreas.contains(areaObject)) {
			AreaVariables.enteredAreas.add(areaObject);
		}

		if (!changesNamedArea(areaObject)) {
			return;
		}

		if (shouldMessagePlayer(areaObject, true)) {
			areaChangeMessage(player, getEnterMessage(areaObject), getMessageRGB(areaObject));
		}

		if (ConfigHandler.addAreaWaypointsAutomatically) {
			offerAreaWaypoint(areaObject);
		}

		AreaCallback.ON_AREA_ENTER.invoker().onAreaEnter(player, areaObject);
	}
	public static void exitArea(AreaObject areaObject, Player player) {
		AreaVariables.enteredAreas.remove(areaObject);

		if (!changesNamedArea(areaObject)) {
			return;
		}

		if (shouldMessagePlayer(areaObject, false)) {
			areaChangeMessage(player, getLeaveMessage(areaObject), getMessageRGB(areaObject));
		}

		AreaCallback.ON_AREA_LEAVE.invoker().onAreaLeave(player, areaObject);
	}

	public static void forgetArea(AreaObject areaObject, Player player) {
		AreaVariables.enteredAreas.remove(areaObject);

		if (changesNamedArea(areaObject)) {
			AreaCallback.ON_AREA_LEAVE.invoker().onAreaLeave(player, areaObject);
		}
	}

	public static void removedArea(AreaObject areaObject, Player player) {
		AreaVariables.areaObjects.get(areaObject.level).remove(areaObject.location);
		AreaVariables.enteredAreas.remove(areaObject);

		if (!changesNamedArea(areaObject)) {
			return;
		}

		if (shouldMessagePlayer(areaObject, false)) {
			String message = "The area " + areaObject.areaName + " no longer exists.";
			if (!isWithinRadius(player, areaObject.location, areaObject.radius)) {
				message = getLeaveMessage(areaObject);
			}

			areaChangeMessage(player, message, getMessageRGB(areaObject));
		}

		AreaCallback.ON_AREA_LEAVE.invoker().onAreaLeave(player, areaObject);
	}

	public static boolean playerIsEditingASign() {
		Screen screen = ClientConstants.mc.screen;
		return screen instanceof SignEditScreen || screen instanceof HangingSignEditScreen;
	}

	public static boolean isWithinRadius(Player player, BlockPos signPos, int radius) {
		if (!ConfigHandler.areaRadiusIgnoresHeight) {
			return BlockPosFunctions.withinDistance(player, signPos, radius);
		}

		BlockPos playerPos = player.blockPosition();
		double xDistance = playerPos.getX() - signPos.getX();
		double zDistance = playerPos.getZ() - signPos.getZ();
		return xDistance*xDistance + zDistance*zDistance < (double)radius*radius;
	}

	public static boolean changesNamedArea(AreaObject areaObject) {
		if (areaObject.areaName.equals("")) {
			return false;
		}

		for (AreaObject enteredAreaObject : AreaVariables.enteredAreas) {
			if (enteredAreaObject.equals(areaObject)) {
				continue;
			}

			if (areaObject.areaName.equals(enteredAreaObject.areaName)) {
				return false;
			}
		}

		return true;
	}

	public static boolean shouldMessagePlayer(AreaObject areaObject, boolean isEntering) {
		if (!changesNamedArea(areaObject)) {
			return false;
		}

		if (isEntering) {
			return ConfigHandler.showEnterMessage;
		}

		return ConfigHandler.showLeaveMessage;
	}

	public static void areaChangeMessage(Player player, String message, String rgb) {
		if (ConfigHandler.sendChatMessages) {
			MessageFunctions.sendMessage(player, message, ChatFormatting.DARK_GREEN);
		}
		if (ConfigHandler.showHUDMessages) {
			GUIVariables.ticksLeftBeforeFade = ConfigHandler.HUDMessageFadeDelayMs/50;
			GUIVariables.hudMessage = message;
			GUIVariables.rgb = rgb;
			GUIVariables.guiOpacity = 255;
		}
	}

	public static String getEnterMessage(AreaObject areaObject) {
		if (ConfigHandler.useSeparateRegionAndZoneSettings) {
			if (areaObject.areaType.equals("Region")) {
				return ConfigHandler.regionEnterPrefix + areaObject.areaName + ConfigHandler.regionEnterSuffix;
			}
			else if (areaObject.areaType.equals("Zone")) {
				return ConfigHandler.zoneEnterPrefix + areaObject.areaName + ConfigHandler.zoneEnterSuffix;
			}
		}
		return ConfigHandler.enterPrefix + areaObject.areaName + ConfigHandler.enterSuffix;
	}

	public static String getLeaveMessage(AreaObject areaObject) {
		if (ConfigHandler.overrideLeaveMessage) {
			return ConfigHandler.customLeaveMessage;
		}

		if (ConfigHandler.useSeparateRegionAndZoneSettings) {
			if (areaObject.areaType.equals("Region")) {
				return ConfigHandler.regionLeavePrefix + areaObject.areaName + ConfigHandler.regionLeaveSuffix;
			}
			else if (areaObject.areaType.equals("Zone")) {
				return ConfigHandler.zoneLeavePrefix + areaObject.areaName + ConfigHandler.zoneLeaveSuffix;
			}
		}
		return ConfigHandler.leavePrefix + areaObject.areaName + ConfigHandler.leaveSuffix;
	}

	public static String getMessageRGB(AreaObject areaObject) {
		if (!areaObject.customRGB.equals("")) {
			return areaObject.customRGB;
		}

		if (ConfigHandler.useSeparateRegionAndZoneSettings) {
			if (areaObject.areaType.equals("Region")) {
				return ConfigHandler.region_HUD_RGB;
			}
			else if (areaObject.areaType.equals("Zone")) {
				return ConfigHandler.zone_HUD_RGB;
			}
		}
		return "";
	}
	
	public static Boolean isSignBlock(Block block) {
		return block instanceof SignBlock;
	}
	public static Boolean isSignItem(Item item) {
		return isSignBlock(Block.byItem(item));
	}
	
	private static String getRandomAreaName() {
		return GlobalVariables.areaNames.get(GlobalVariables.random.nextInt(GlobalVariables.areaNames.size()));
	}

	public static boolean shouldShowMapLink(AreaObject areaObject, List<String> linkedAreaNames) {
		if (areaObject.areaName.isEmpty()) {
			return false;
		}

		return !ConfigHandler.skipDuplicateAreaNames || !linkedAreaNames.contains(areaObject.areaName);
	}

	public static MutableComponent getMapLink(AreaObject areaObject) {
		BlockPos signPos = areaObject.location;
		String mapCommand = "/areas map " + signPos.getX() + " " + signPos.getY() + " " + signPos.getZ();
		ClickEvent clickEvent = new ClickEvent(ClickEvent.Action.RUN_COMMAND, mapCommand);
		HoverEvent hoverEvent = new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.translatable("collective.areas.message.maplinkhover", areaObject.areaName));

		return Component.translatable("collective.areas.message.maplink").withStyle(style -> style.withColor(ChatFormatting.AQUA).withClickEvent(clickEvent).withHoverEvent(hoverEvent));
	}

	public static boolean runAreasClickCommand(Style style) {
		if (style == null) {
			return false;
		}

		ClickEvent clickEvent = style.getClickEvent();
		if (clickEvent == null || clickEvent.getAction() != ClickEvent.Action.RUN_COMMAND || !clickEvent.getValue().startsWith("/areas ")) {
			return false;
		}

		ClientPacketListener connection = ClientConstants.mc.getConnection();
		if (connection == null) {
			return false;
		}

		connection.sendCommand(clickEvent.getValue().substring(1));
		return true;
	}

	public static void addAreaWaypoint(AreaObject areaObject) {
		MapModClientCompatibility.addWaypoint(areaObject.areaName, areaObject.location, areaObject.level.dimension(), getWaypointColour(areaObject));
		rememberAreaWaypoint(areaObject);
	}

	public static void offerAreaWaypoint(AreaObject areaObject) {
		if (!MapModCompatibility.isMapModLoaded() || hasAreaWaypoint(areaObject)) {
			return;
		}

		MapModClientCompatibility.shareWaypoint(areaObject.areaName, areaObject.location, areaObject.level.dimension(), getWaypointColour(areaObject));
		rememberAreaWaypoint(areaObject);
	}

	public static boolean hasAreaWaypoint(AreaObject areaObject) {
		return getAddedWaypoints(getWorldName()).contains(getWaypointKey(areaObject));
	}

	public static String getWaypointKey(AreaObject areaObject) {
		String areaKey = areaObject.level.dimension().location() + " " + areaObject.areaName;
		if (ConfigHandler.skipDuplicateAreaNames) {
			return areaKey;
		}

		BlockPos signPos = areaObject.location;
		return areaKey + " " + signPos.getX() + " " + signPos.getY() + " " + signPos.getZ();
	}

	public static ChatFormatting getWaypointColour(AreaObject areaObject) {
		int areaColour = ColourFunctions.getRgbColour(getMessageRGB(areaObject));
		if (areaColour < 0) {
			areaColour = ColourFunctions.getRgbColour(ConfigHandler.HUD_RGB);
		}

		ChatFormatting closestFormatting = ChatFormatting.WHITE;
		int closestDistance = Integer.MAX_VALUE;

		for (ChatFormatting formatting : ChatFormatting.values()) {
			TextColor formattingColour = TextColor.fromLegacyFormat(formatting);
			if (formattingColour == null) {
				continue;
			}

			int distance = getColourDistance(areaColour, formattingColour.getValue());
			if (distance < closestDistance) {
				closestFormatting = formatting;
				closestDistance = distance;
			}
		}

		return closestFormatting;
	}

	public static int getColourDistance(int colour, int otherColour) {
		int redDistance = ((colour >> 16) & 0xFF) - ((otherColour >> 16) & 0xFF);
		int greenDistance = ((colour >> 8) & 0xFF) - ((otherColour >> 8) & 0xFF);
		int blueDistance = (colour & 0xFF) - (otherColour & 0xFF);
		return redDistance*redDistance + greenDistance*greenDistance + blueDistance*blueDistance;
	}

	private static void rememberAreaWaypoint(AreaObject areaObject) {
		String worldName = getWorldName();
		List<String> addedWaypoints = getAddedWaypoints(worldName);
		String waypointKey = getWaypointKey(areaObject);
		if (addedWaypoints.contains(waypointKey)) {
			return;
		}

		addedWaypoints.add(waypointKey);
		writeAddedWaypoints(worldName, addedWaypoints);
	}

	private static List<String> getAddedWaypoints(String worldName) {
		if (!AreaVariables.addedWaypointsPerWorld.containsKey(worldName)) {
			AreaVariables.addedWaypointsPerWorld.put(worldName, readAddedWaypoints(worldName));
		}

		return AreaVariables.addedWaypointsPerWorld.get(worldName);
	}

	private static String getWorldName() {
		Minecraft mc = ClientConstants.mc;
		String worldName = "unknown";

		IntegratedServer singleplayerServer = mc.getSingleplayerServer();
		ServerData multiplayerServer = mc.getCurrentServer();
		if (singleplayerServer != null) {
			worldName = "singleplayer_" + singleplayerServer.getWorldPath(LevelResource.ROOT).normalize().getFileName();
		}
		else if (multiplayerServer != null) {
			worldName = "server_" + multiplayerServer.ip;
		}

		return worldName.replaceAll("[^a-zA-Z0-9._-]", "_");
	}

	private static File getAddedWaypointsFile(String worldName) {
		String directory = DataFunctions.getGameDirectory() + File.separator + "data" + File.separator + Reference.MOD_ID + File.separator + "waypoints";
		boolean ignored = new File(directory).mkdirs();
		return new File(directory + File.separator + worldName + ".txt");
	}

	private static List<String> readAddedWaypoints(String worldName) {
		File waypointsFile = getAddedWaypointsFile(worldName);
		if (!waypointsFile.isFile()) {
			return new ArrayList<>();
		}

		try {
			return new ArrayList<>(Files.readAllLines(waypointsFile.toPath(), StandardCharsets.UTF_8));
		}
		catch (IOException ignored) {
			return new ArrayList<>();
		}
	}

	private static void writeAddedWaypoints(String worldName, List<String> addedWaypoints) {
		File waypointsFile = getAddedWaypointsFile(worldName);

		try {
			PrintWriter writer = new PrintWriter(waypointsFile, StandardCharsets.UTF_8);

			for (String waypointKey : addedWaypoints) {
				writer.println(waypointKey);
			}
			writer.close();
		}
		catch (IOException ignored) { }
	}
}
