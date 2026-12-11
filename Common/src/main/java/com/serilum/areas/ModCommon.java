package com.serilum.areas;

import com.serilum.areas.config.ConfigHandler;
import com.serilum.areas.events.GUIEvent;
import com.serilum.areas.util.Reference;
import com.serilum.collective.config.GenerateJSONFiles;
import com.serilum.collective.data.BlockEntityData;
import com.serilum.collective.globalcallbacks.CollectiveGuiCallback;
import com.serilum.collective.services.Services;
import net.minecraft.world.level.block.entity.BlockEntityTypes;

public class ModCommon {

	public static void init() {
		ConfigHandler.initConfig();
		load();
	}

	private static void load() {
		GenerateJSONFiles.requestJSONFile(Reference.MOD_ID, "area_names.json");

		BlockEntityData.addBlockEntityToCache(BlockEntityTypes.SIGN, false, true);
		BlockEntityData.addBlockEntityToCache(BlockEntityTypes.HANGING_SIGN, false, true);

		if (Services.MODLOADER.isClientSide()) {
			CollectiveGuiCallback.ON_GUI_RENDER.register(((guiGraphics, deltaTracker) -> {
				GUIEvent.renderOverlay(guiGraphics, deltaTracker);
			}));
		}
	}
}