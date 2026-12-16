package com.serilum.areas.config;

import com.serilum.areas.util.Reference;
import com.serilum.collective.config.DuskConfig;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

public class ConfigHandler extends DuskConfig {
	public static HashMap<String, List<String>> configMetaData = new HashMap<String, List<String>>();

	@Entry public static boolean giveUnnamedAreasRandomName = true;
	@Entry(min = 0, max = 1000) public static int radiusAroundPlayerToCheckForSigns = 100;
	@Entry(min = 0, max = 1000) public static int defaultAreaRadius = 30;
	@Entry public static boolean areaRadiusIgnoresHeight = false;
	@Entry public static boolean sendChatMessages = false;
	@Entry public static boolean showHUDMessages = true;
	@Entry public static boolean showEnterMessage = true;
	@Entry public static String enterPrefix = "Entering ";
	@Entry public static String enterSuffix = ".";
	@Entry public static boolean showLeaveMessage = true;
	@Entry public static String leavePrefix = "Leaving ";
	@Entry public static String leaveSuffix = ".";
	@Entry public static boolean overrideLeaveMessage = false;
	@Entry public static String customLeaveMessage = "Wilderness";

	@Entry public static boolean showHUDTextShadow = true;
	@Entry(min = 100, max = 360000) public static int HUDMessageFadeDelayMs = 4000;
	@Entry(min = 0, max = 3000) public static int HUDMessageHeightOffset = 10;
	@Entry(min = 0, max = 10.0) public static double HUD_FontSizeScaleModifier = 1.0;
	@Entry(rgb = true) public static String HUD_RGB = "100,200,50";

	@Entry public static boolean useSeparateRegionAndZoneSettings = false;
	@Entry public static String regionEnterPrefix = "Entering ";
	@Entry public static String regionEnterSuffix = ".";
	@Entry public static String regionLeavePrefix = "Leaving ";
	@Entry public static String regionLeaveSuffix = ".";
	@Entry(rgb = true) public static String region_HUD_RGB = "100,200,50";
	@Entry public static String zoneEnterPrefix = "Entering ";
	@Entry public static String zoneEnterSuffix = ".";
	@Entry public static String zoneLeavePrefix = "Leaving ";
	@Entry public static String zoneLeaveSuffix = ".";
	@Entry(rgb = true) public static String zone_HUD_RGB = "100,200,50";

	@Entry public static boolean addAreaWaypointsAutomatically = false;
	@Entry public static boolean skipDuplicateAreaNames = true;

	public static void initConfig() {
		configMetaData.put("giveUnnamedAreasRandomName", Arrays.asList(
			"When enabled, gives signs without an area name a randomly chosen one from a preset list."
		));
		configMetaData.put("radiusAroundPlayerToCheckForSigns", Arrays.asList(
			"The radius in blocks around the player in which to check for area signs."
		));
		configMetaData.put("defaultAreaRadius", Arrays.asList(
			"The default radius for areas when it's left empty on the sign. It will be added automatically."
		));
		configMetaData.put("areaRadiusIgnoresHeight", Arrays.asList(
			"When enabled, only the horizontal distance to an area sign counts, so an area reaches from the bottom to the top of the world within its radius. Useful for tall buildings."
		));
		configMetaData.put("sendChatMessages", Arrays.asList(
			"When enabled, sends the player the area notifications in chat."
		));
		configMetaData.put("showHUDMessages", Arrays.asList(
			"When enabled, sends the player the area notifications in the HUD on screen."
		));
		configMetaData.put("showEnterMessage", Arrays.asList(
			"Whether a message should be sent when a player enters an area."
		));
		configMetaData.put("enterPrefix", Arrays.asList(
			"The prefix of the message whenever a player enters an area."
		));
		configMetaData.put("enterSuffix", Arrays.asList(
			"The suffix of the message whenever a player enters an area."
		));
		configMetaData.put("showLeaveMessage", Arrays.asList(
			"Whether a message should be sent when a player leaves an area."
		));
		configMetaData.put("leavePrefix", Arrays.asList(
			"The prefix of the message whenever a player leaves an area."
		));
		configMetaData.put("leaveSuffix", Arrays.asList(
			"The suffix of the message whenever a player leaves an area."
		));
		configMetaData.put("overrideLeaveMessage", Arrays.asList(
			"When enabled, leaving any area shows the custom leave message below instead."
		));
		configMetaData.put("customLeaveMessage", Arrays.asList(
			"The message shown when leaving an area while overrideLeaveMessage is enabled."
		));
		configMetaData.put("showHUDTextShadow", Arrays.asList(
			"Whether the text shown should be drawn with a shadow."
		));
		configMetaData.put("HUDMessageFadeDelayMs", Arrays.asList(
			"The delay in ms after which the HUD message should fade out."
		));
		configMetaData.put("HUDMessageHeightOffset", Arrays.asList(
			"The vertical offset (y coord) for the HUD message. This determines how far down the message should be on the screen. Can be changed to prevent GUIs from overlapping."
		));
		configMetaData.put("HUD_FontSizeScaleModifier", Arrays.asList(
			"Increases the font size of the text in the HUD message. If you change this value, make sure to test the different GUI scale settings in-game. 6.0 is considered large."
		));
		configMetaData.put("HUD_RGB", Arrays.asList(
			"The colour of the HUD message, as red, green and blue values from 0 to 255."
		));
		configMetaData.put("useSeparateRegionAndZoneSettings", Arrays.asList(
			"When enabled, signs starting with [Region] or [Zone] use the region and zone settings below for their messages and colour, instead of the general ones. [Area] signs always use the general settings."
		));
		configMetaData.put("regionEnterPrefix", Arrays.asList(
			"The prefix of the message whenever a player enters a region."
		));
		configMetaData.put("regionEnterSuffix", Arrays.asList(
			"The suffix of the message whenever a player enters a region."
		));
		configMetaData.put("regionLeavePrefix", Arrays.asList(
			"The prefix of the message whenever a player leaves a region."
		));
		configMetaData.put("regionLeaveSuffix", Arrays.asList(
			"The suffix of the message whenever a player leaves a region."
		));
		configMetaData.put("region_HUD_RGB", Arrays.asList(
			"The colour of the HUD message for regions, as red, green and blue values from 0 to 255."
		));
		configMetaData.put("zoneEnterPrefix", Arrays.asList(
			"The prefix of the message whenever a player enters a zone."
		));
		configMetaData.put("zoneEnterSuffix", Arrays.asList(
			"The suffix of the message whenever a player enters a zone."
		));
		configMetaData.put("zoneLeavePrefix", Arrays.asList(
			"The prefix of the message whenever a player leaves a zone."
		));
		configMetaData.put("zoneLeaveSuffix", Arrays.asList(
			"The suffix of the message whenever a player leaves a zone."
		));
		configMetaData.put("zone_HUD_RGB", Arrays.asList(
			"The colour of the HUD message for zones, as red, green and blue values from 0 to 255."
		));
		configMetaData.put("addAreaWaypointsAutomatically", Arrays.asList(
			"With Xaero's Minimap or JourneyMap installed, offers a map waypoint in chat the first time you enter an area."
		));
		configMetaData.put("skipDuplicateAreaNames", Arrays.asList(
			"Whether areas with the same name share one map waypoint, so a large area with several signs is added once."
		));

		DuskConfig.init(Reference.NAME, Reference.MOD_ID, ConfigHandler.class);
	}
}