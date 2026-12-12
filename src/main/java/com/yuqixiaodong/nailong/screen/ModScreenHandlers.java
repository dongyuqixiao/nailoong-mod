package com.yuqixiaodong.nailong.screen;

import com.yuqixiaodong.nailong.Nailoong;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public class ModScreenHandlers {
	public static final ExtendedScreenHandlerType<DounaiTradeScreenHandler, DounaiScreenData> DOUNAI_TRADE =
		Registry.register(
			Registries.SCREEN_HANDLER,
			Nailoong.id("dounai_trade"),
			new ExtendedScreenHandlerType<>(DounaiTradeScreenHandler::new, DounaiScreenData.CODEC)
		);

	public static void registerScreenHandlers() {
		Nailoong.LOGGER.info("Registering Mod Screen Handlers for " + Nailoong.MOD_ID);
	}
}
