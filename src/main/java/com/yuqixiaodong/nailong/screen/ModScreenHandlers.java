package com.yuqixiaodong.nailong.screen;

import com.yuqixiaodong.nailong.Nailoong;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.resource.featuretoggle.FeatureFlags;
import net.minecraft.screen.ScreenHandlerType;

public class ModScreenHandlers {
	public static final ExtendedScreenHandlerType<DounaiTradeScreenHandler, DounaiScreenData> DOUNAI_TRADE =
		Registry.register(
			Registries.SCREEN_HANDLER,
			Nailoong.id("dounai_trade"),
			new ExtendedScreenHandlerType<>(DounaiTradeScreenHandler::new, DounaiScreenData.CODEC)
		);

	public static final ScreenHandlerType<AccessoryScreenHandler> ACCESSORY =
		Registry.register(
			Registries.SCREEN_HANDLER,
			Nailoong.id("accessory"),
			new ScreenHandlerType<>(AccessoryScreenHandler::new, FeatureFlags.VANILLA_FEATURES)
		);

	public static void registerScreenHandlers() {
		Nailoong.LOGGER.info("Registering Mod Screen Handlers for " + Nailoong.MOD_ID);
	}
}
