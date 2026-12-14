package com.serilum.areas.mixin;

import com.serilum.areas.util.Util;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Style;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Screen.class, priority = 1001)
public class ScreenMixin {
	@Inject(method = "handleComponentClicked(Lnet/minecraft/network/chat/Style;)Z", at = @At(value = "HEAD"), cancellable = true)
	public void handleComponentClicked(Style style, CallbackInfoReturnable<Boolean> cir) {
		if (Util.runAreasClickCommand(style)) {
			cir.setReturnValue(true);
		}
	}
}
