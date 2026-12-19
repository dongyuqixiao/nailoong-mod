package com.yuqixiaodong.nailong;

import com.yuqixiaodong.nailong.assimilation.NailoongAssimilationManager;
import com.yuqixiaodong.nailong.block.ModBlocks;
import com.yuqixiaodong.nailong.block.NailoongBlock;
import com.yuqixiaodong.nailong.block.NailoongGemOreBlock;
import com.yuqixiaodong.nailong.block.NailoongOreBlock;
import com.yuqixiaodong.nailong.client.accessory.AccessoryClientState;
import com.yuqixiaodong.nailong.client.cutscene.SigmaCutsceneClientController;
import com.yuqixiaodong.nailong.client.effect.SigmaStunClientHandler;
import com.yuqixiaodong.nailong.client.hud.AccessoryHudOverlay;
import com.yuqixiaodong.nailong.client.model.DounaiModel;
import com.yuqixiaodong.nailong.client.model.NaiGemArmorModel;
import com.yuqixiaodong.nailong.client.model.NaiDogEntityModel;
import com.yuqixiaodong.nailong.client.model.NaiKidModel;
import com.yuqixiaodong.nailong.block.NaiDogEggBlockEntity;
import com.yuqixiaodong.nailong.client.render.NaiDogEntityRenderer;
import com.yuqixiaodong.nailong.client.screen.AccessoryScreen;
import com.yuqixiaodong.nailong.client.sound.SigmaBossBgmSoundInstance;
import com.yuqixiaodong.nailong.item.NaiDogEggItem;
import com.yuqixiaodong.nailong.network.SigmaNetworking;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.nbt.NbtCompound;
import org.lwjgl.glfw.GLFW;
import com.yuqixiaodong.nailong.client.model.NaiWaModel;
import com.yuqixiaodong.nailong.client.model.SigmaBossModel;
import com.yuqixiaodong.nailong.client.render.DounaiRenderer;
import com.yuqixiaodong.nailong.client.render.MilkBubbleRenderer;
import com.yuqixiaodong.nailong.client.render.NaiGemArmorRenderer;
import com.yuqixiaodong.nailong.client.render.NaiKidRenderer;
import com.yuqixiaodong.nailong.client.render.NaiWaRenderer;
import com.yuqixiaodong.nailong.client.render.SigmaBossRenderer;
import com.yuqixiaodong.nailong.client.render.SigmaShockwaveBlockRenderer;
import com.yuqixiaodong.nailong.client.screen.DounaiTradeScreen;
import com.yuqixiaodong.nailong.client.sound.DounaiRaidBgmSoundInstance;
import com.yuqixiaodong.nailong.client.sound.NaiWaLaughSoundInstance;
import com.yuqixiaodong.nailong.client.sound.NailoongMiningSoundInstance;
import com.yuqixiaodong.nailong.entity.ModEntities;
import com.yuqixiaodong.nailong.entity.NaiWaEntity;
import com.yuqixiaodong.nailong.item.ModItems;
import com.yuqixiaodong.nailong.network.DounaiNetworking;
import com.yuqixiaodong.nailong.screen.DounaiTradeScreenHandler;
import com.yuqixiaodong.nailong.screen.ModScreenHandlers;
import com.yuqixiaodong.nailong.sound.ModSounds;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class NailoongClient implements ClientModInitializer {
	private static final int VISION_CHECK_INTERVAL_TICKS = 5;
	private static final double VISION_RANGE = 9.0;
	private static final double VISION_RANGE_SQ = VISION_RANGE * VISION_RANGE;
	private static final int VISION_SCAN_RADIUS = 9;
	private static final double VISION_FOV_DOT_THRESHOLD = 0.5;
	private static final int VISION_COOLDOWN_TICKS = 45 * 20;
	private static final int MAX_SEEN_ORE_POSITIONS = 4096;

	private static NailoongMiningSoundInstance activeMiningSound;
	private static int visionCheckTickCounter = 0;

	// 奶块视野音效状态（独立冷却与可见状态）
	private static int visionCooldownTicks = 0;
	private static boolean wasNailoongVisible = false;

	// 奶龙矿石视野音效状态（与奶块完全独立）
	private static int oreVisionCooldownTicks = 0;
	private static final Set<BlockPos> seenOrePositions = new HashSet<>();
	private static ClientWorld lastVisionWorld = null;

	// 奶龙宝石矿视野音效状态（独立 45 秒冷却与已见位置集合）
	private static final int GEM_ORE_VISION_COOLDOWN_TICKS = 900;
	private static int gemOreVisionCooldownTicks = 0;
	private static final Set<BlockPos> seenGemOrePositions = new HashSet<>();
	private static final Map<Integer, NaiWaLaughSoundInstance> activeLaughSounds = new HashMap<>();

	private static KeyBinding overloadKey;

	@Override
	public void onInitializeClient() {
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.NAILOONG_BLOCK, RenderLayer.getCutout());
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.NAILOONG_GEM_ORE, RenderLayer.getTranslucent());
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.DEEPSLATE_NAILOONG_GEM_ORE, RenderLayer.getTranslucent());
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.NAILOONG_CHUNKS, RenderLayer.getTranslucent());
		NailoongBlock.onClientPlacedCallback = () -> wasNailoongVisible = true;
		NailoongOreBlock.onClientPlacedCallback = pos -> seenOrePositions.add(pos.toImmutable());
		NailoongGemOreBlock.onClientPlacedCallback = pos -> seenGemOrePositions.add(pos.toImmutable());
		EntityModelLayerRegistry.registerModelLayer(NaiGemArmorModel.LAYER, NaiGemArmorModel::getTexturedModelData);
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.NAI_DOG_EGG, RenderLayer.getCutout());
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.AMBER_CRYSTAL_BARRIER, RenderLayer.getTranslucent());
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.SIGMA_TRIAL_ALTAR, RenderLayer.getCutout());
		EntityModelLayerRegistry.registerModelLayer(NaiDogEntityModel.LAYER, NaiDogEntityModel::getTexturedModelData);
		EntityRendererRegistry.register(ModEntities.NAI_DOG, NaiDogEntityRenderer::new);
		ItemTooltipCallback.EVENT.register(NailoongClient::appendNaiDogEggTooltip);
		EntityModelLayerRegistry.registerModelLayer(NaiKidModel.LAYER, NaiKidModel::getTexturedModelData);
		EntityModelLayerRegistry.registerModelLayer(NaiWaModel.LAYER, NaiWaModel::getTexturedModelData);
		EntityModelLayerRegistry.registerModelLayer(DounaiModel.LAYER, DounaiModel::getTexturedModelData);
		EntityRendererRegistry.register(ModEntities.NAI_KID, NaiKidRenderer::new);
		EntityRendererRegistry.register(ModEntities.NAI_WA, NaiWaRenderer::new);
		EntityRendererRegistry.register(ModEntities.MILK_BUBBLE, MilkBubbleRenderer::new);
		EntityRendererRegistry.register(ModEntities.DOUNAI, DounaiRenderer::new);
		EntityModelLayerRegistry.registerModelLayer(SigmaBossModel.LAYER, SigmaBossModel::getTexturedModelData);
		EntityRendererRegistry.register(ModEntities.SIGMA_BOSS, SigmaBossRenderer::new);
		EntityRendererRegistry.register(ModEntities.SIGMA_SHOCKWAVE_BLOCK, SigmaShockwaveBlockRenderer::new);
		HandledScreens.register(ModScreenHandlers.DOUNAI_TRADE, DounaiTradeScreen::new);
		HandledScreens.register(ModScreenHandlers.ACCESSORY, AccessoryScreen::new);
		overloadKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
			"key.nailoong.overload",
			InputUtil.Type.KEYSYM,
			GLFW.GLFW_KEY_Z,
			"key.categories.nailoong"
		));
		HudRenderCallback.EVENT.register(AccessoryHudOverlay::render);
		ClientPlayNetworking.registerGlobalReceiver(SigmaNetworking.AccessorySyncS2CPayload.ID, (payload, context) ->
			context.client().execute(() -> AccessoryClientState.applySync(
				payload.slot0(),
				payload.overloadTicks(),
				payload.overloadCooldownTicks(),
				payload.assimilationTicks()
			))
		);
		ClientPlayNetworking.registerGlobalReceiver(SigmaNetworking.SigmaBgmPayload.ID, (payload, context) ->
			context.client().execute(() -> SigmaBossBgmSoundInstance.setBgmState(context.client(), payload.active(), payload.fadeOut(), payload.restart()))
		);
		ClientPlayNetworking.registerGlobalReceiver(SigmaNetworking.SigmaCutscenePayload.ID, (payload, context) ->
			context.client().execute(() -> SigmaCutsceneClientController.applyPayload(payload))
		);
		ClientPlayNetworking.registerGlobalReceiver(DounaiNetworking.DounaiSyncStateS2CPayload.ID, (payload, context) ->
			context.client().execute(() -> {
				MinecraftClient client = context.client();
				if (client.player != null
					&& client.player.currentScreenHandler instanceof DounaiTradeScreenHandler handler
					&& handler.syncId == payload.syncId()) {
					handler.applySyncedState(
						payload.level(),
						payload.xp(),
						payload.freeMask(),
						payload.feedbackCode(),
						payload.tradeIndex()
					);
					if (client.currentScreen instanceof DounaiTradeScreen screen) {
						screen.onStateSynced();
					}
				}
			})
		);
		ClientPlayNetworking.registerGlobalReceiver(DounaiNetworking.RaidBgmPayload.ID, (payload, context) ->
			context.client().execute(() -> DounaiRaidBgmSoundInstance.setRaidActive(context.client(), payload.active()))
		);
		net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
			client.execute(() -> {
				DounaiRaidBgmSoundInstance.setRaidActive(client, false);
				SigmaBossBgmSoundInstance.stopImmediately(client);
				SigmaCutsceneClientController.reset();
				AccessoryClientState.reset();
				SigmaStunClientHandler.reset();
			})
		);
		NaiWaEntity.onClientStartLaughingCallback = entity -> {
			MinecraftClient client = MinecraftClient.getInstance();
			NaiWaLaughSoundInstance previous = activeLaughSounds.remove(entity.getId());
			if (previous != null) {
				client.getSoundManager().stop(previous);
			}
			NaiWaLaughSoundInstance sound = new NaiWaLaughSoundInstance(entity);
			activeLaughSounds.put(entity.getId(), sound);
			client.getSoundManager().play(sound);
		};
		ArmorRenderer.register(
			NaiGemArmorRenderer.INSTANCE,
			ModItems.NAILOONG_GEM_HELMET,
			ModItems.NAILOONG_GEM_CHESTPLATE,
			ModItems.NAILOONG_GEM_LEGGINGS,
			ModItems.NAILOONG_GEM_BOOTS
		);
		ItemTooltipCallback.EVENT.register(NailoongClient::appendGemGearTooltip);
		ClientTickEvents.END_CLIENT_TICK.register(NailoongClient::onEndClientTick);
	}

	private static void appendNaiDogEggTooltip(
		ItemStack stack,
		net.minecraft.item.Item.TooltipContext context,
		net.minecraft.item.tooltip.TooltipType type,
		List<Text> lines
	) {
		if (!(stack.getItem() instanceof NaiDogEggItem)) {
			return;
		}
		if (!NaiDogEggItem.isDormant(stack)) {
			lines.add(Text.translatable("tooltip.nailoong.nai_dog_egg.fresh").formatted(Formatting.GRAY));
			lines.add(Text.translatable("tooltip.nailoong.nai_dog_egg.fresh_hint").formatted(Formatting.DARK_GRAY));
			return;
		}
		NbtCompound data = NaiDogEggItem.getData(stack);
		lines.add(Text.translatable("tooltip.nailoong.nai_dog_egg.dormant").formatted(Formatting.GOLD));
		String owner = data.getString("OwnerName");
		lines.add(Text.translatable("tooltip.nailoong.nai_dog_egg.owner", owner.isEmpty() ? "?" : owner).formatted(Formatting.GRAY));
		int tier = data.getInt("Tier");
		if (tier >= 1) {
			lines.add(Text.translatable("tooltip.nailoong.nai_dog_egg.awakened_tier", tier).formatted(Formatting.GOLD));
		}
		lines.add(Text.translatable("tooltip.nailoong.nai_dog_egg.items", data.getList("Items", 10).size(), 27).formatted(Formatting.GRAY));
		MinecraftClient client = MinecraftClient.getInstance();
		long remain = client.world == null ? 0L : data.getLong(NaiDogEggItem.KEY_READY_TICK) - client.world.getTime();
		if (remain > 0) {
			lines.add(Text.translatable("tooltip.nailoong.nai_dog_egg.cooldown", NaiDogEggBlockEntity.formatTicks(remain)).formatted(Formatting.RED));
		} else {
			lines.add(Text.translatable("tooltip.nailoong.nai_dog_egg.ready").formatted(Formatting.GREEN));
		}
	}

	private static void appendGemGearTooltip(
		ItemStack stack,
		net.minecraft.item.Item.TooltipContext context,
		net.minecraft.item.tooltip.TooltipType type,
		List<Text> lines
	) {
		MinecraftClient client = MinecraftClient.getInstance();
		boolean fullSet = client.player != null && NailoongAssimilationManager.isWearingFullGemArmor(client.player);
		if (NailoongAssimilationManager.isGemArmorItem(stack)) {
			String key = fullSet ? "tooltip.nailoong.nailoong_gem_armor.active" : "tooltip.nailoong.nailoong_gem_armor.inactive";
			lines.add(Text.translatable(key).formatted(fullSet ? Formatting.GOLD : Formatting.GRAY));
			lines.add(Text.translatable("tooltip.nailoong.nailoong_gem_armor.set_bonus").formatted(fullSet ? Formatting.AQUA : Formatting.DARK_GRAY));
		} else if (NailoongAssimilationManager.isGemToolItem(stack)) {
			String key = fullSet ? "tooltip.nailoong.nailoong_gem_tool.active" : "tooltip.nailoong.nailoong_gem_tool.inactive";
			lines.add(Text.translatable(key).formatted(fullSet ? Formatting.GOLD : Formatting.GRAY));
		}
	}

	private static void onEndClientTick(MinecraftClient client) {
		if (client.player == null || client.world == null || client.interactionManager == null) {
			stopMiningSound(client);
			stopAllLaughSounds(client);
			SigmaCutsceneClientController.reset();
			SigmaStunClientHandler.reset();
			AccessoryClientState.reset();
			wasNailoongVisible = false;
			visionCheckTickCounter = 0;
			visionCooldownTicks = 0;
			oreVisionCooldownTicks = 0;
			seenOrePositions.clear();
			gemOreVisionCooldownTicks = 0;
			seenGemOrePositions.clear();
			lastVisionWorld = null;
			return;
		}
		if (client.world != lastVisionWorld) {
			stopAllLaughSounds(client);
			lastVisionWorld = client.world;
			wasNailoongVisible = false;
			seenOrePositions.clear();
			gemOreVisionCooldownTicks = 0;
			seenGemOrePositions.clear();
		}
		if (client.isPaused()) {
			return;
		}

		SigmaCutsceneClientController.tick(client);
		SigmaStunClientHandler.tick(client);
		if (client.currentScreen == null && !SigmaCutsceneClientController.isActive()) {
			while (overloadKey != null && overloadKey.wasPressed()) {
				ClientPlayNetworking.send(new SigmaNetworking.TriggerOverloadC2SPayload());
			}
		}

		activeLaughSounds.entrySet().removeIf(entry -> {
			NaiWaLaughSoundInstance sound = entry.getValue();
			if (sound.isDone() || !sound.isEntityStillLaughing()) {
				client.getSoundManager().stop(sound);
				return true;
			}
			return false;
		});
		updateMiningSound(client);
		updateVisionSounds(client);
	}

	private static void stopAllLaughSounds(MinecraftClient client) {
		for (NaiWaLaughSoundInstance sound : activeLaughSounds.values()) {
			client.getSoundManager().stop(sound);
		}
		activeLaughSounds.clear();
	}

	private static void updateMiningSound(MinecraftClient client) {
		BlockPos targetPos = getBreakingNailoongBlockPos(client);
		if (targetPos != null) {
			if (activeMiningSound != null && !activeMiningSound.getBlockPos().equals(targetPos)) {
				stopMiningSound(client);
			}
			if (activeMiningSound == null) {
				activeMiningSound = new NailoongMiningSoundInstance(targetPos);
				client.getSoundManager().play(activeMiningSound);
			}
		} else {
			stopMiningSound(client);
		}
	}

	private static BlockPos getBreakingNailoongBlockPos(MinecraftClient client) {
		if (!client.interactionManager.isBreakingBlock()) {
			return null;
		}
		if (!(client.crosshairTarget instanceof BlockHitResult blockHit) || blockHit.getType() != HitResult.Type.BLOCK) {
			return null;
		}
		BlockPos hitPos = blockHit.getBlockPos();
		BlockState hitState = client.world.getBlockState(hitPos);
		return (hitState.isOf(ModBlocks.NAILOONG_BLOCK) || isNailoongGemOre(hitState)) ? hitPos : null;
	}

	private static void stopMiningSound(MinecraftClient client) {
		if (activeMiningSound != null) {
			client.getSoundManager().stop(activeMiningSound);
			activeMiningSound = null;
		}
	}

	private static void updateVisionSounds(MinecraftClient client) {
		if (visionCooldownTicks > 0) {
			visionCooldownTicks--;
		}
		if (oreVisionCooldownTicks > 0) {
			oreVisionCooldownTicks--;
		}
		if (gemOreVisionCooldownTicks > 0) {
			gemOreVisionCooldownTicks--;
		}

		visionCheckTickCounter++;
		if (visionCheckTickCounter < VISION_CHECK_INTERVAL_TICKS) {
			return;
		}
		visionCheckTickCounter = 0;

		VisionScanResult scan = scanVisibleTargets(client.player, client.world);

		// 1. 奶块视野音效（wow）
		if (scan.visibleNailoongBlock() != null) {
			if (!wasNailoongVisible && visionCooldownTicks == 0) {
				playPositionedBlockSound(client, ModSounds.WOW, scan.visibleNailoongBlock());
				visionCooldownTicks = VISION_COOLDOWN_TICKS;
			}
			wasNailoongVisible = true;
		} else {
			wasNailoongVisible = false;
		}

		// 2. 奶龙矿石视野音效（en，独立冷却与已见位置集合）
		if (!scan.visibleOres().isEmpty()) {
			if (scan.nearestUnseenOre() != null && oreVisionCooldownTicks == 0) {
				playPositionedBlockSound(client, ModSounds.EN, scan.nearestUnseenOre());
				oreVisionCooldownTicks = VISION_COOLDOWN_TICKS;
			}
			seenOrePositions.addAll(scan.visibleOres());
			if (seenOrePositions.size() > MAX_SEEN_ORE_POSITIONS) {
				BlockPos playerPos = client.player.getBlockPos();
				seenOrePositions.removeIf(pos -> pos.getSquaredDistance(playerPos) > 64.0 * 64.0);
			}
		}

		// 3. 奶龙宝石矿视野音效（wow_gem，独立 45 秒冷却与已见位置集合）
		if (!scan.visibleGemOres().isEmpty()) {
			if (scan.nearestUnseenGemOre() != null && gemOreVisionCooldownTicks == 0) {
				playPositionedBlockSound(client, ModSounds.WOW_GEM, scan.nearestUnseenGemOre());
				gemOreVisionCooldownTicks = GEM_ORE_VISION_COOLDOWN_TICKS;
			}
			seenGemOrePositions.addAll(scan.visibleGemOres());
			if (seenGemOrePositions.size() > MAX_SEEN_ORE_POSITIONS) {
				BlockPos playerPos = client.player.getBlockPos();
				seenGemOrePositions.removeIf(pos -> pos.getSquaredDistance(playerPos) > 64.0 * 64.0);
			}
		}
	}

	private static void playPositionedBlockSound(MinecraftClient client, SoundEvent sound, BlockPos pos) {
		client.getSoundManager().play(new PositionedSoundInstance(
			sound,
			SoundCategory.BLOCKS,
			1.0f,
			1.0f,
			SoundInstance.createRandom(),
			pos
		));
	}

	private static boolean isNailoongOre(BlockState state) {
		return state.isOf(ModBlocks.NAILOONG_ORE) || state.isOf(ModBlocks.DEEPSLATE_NAILOONG_ORE);
	}

	private static boolean isNailoongGemOre(BlockState state) {
		return state.isOf(ModBlocks.NAILOONG_GEM_ORE) || state.isOf(ModBlocks.DEEPSLATE_NAILOONG_GEM_ORE);
	}

	private static VisionScanResult scanVisibleTargets(ClientPlayerEntity player, ClientWorld world) {
		Vec3d eyePos = player.getEyePos();
		Vec3d lookVec = player.getRotationVec(1.0f).normalize();
		BlockPos center = BlockPos.ofFloored(eyePos);
		BlockPos.Mutable mutablePos = new BlockPos.Mutable();

		BlockPos visibleNailoongBlock = null;
		List<BlockPos> visibleOres = new ArrayList<>();
		BlockPos nearestUnseenOre = null;
		double nearestUnseenOreDistSq = Double.MAX_VALUE;
		List<BlockPos> visibleGemOres = new ArrayList<>();
		BlockPos nearestUnseenGemOre = null;
		double nearestUnseenGemOreDistSq = Double.MAX_VALUE;

		for (int dx = -VISION_SCAN_RADIUS; dx <= VISION_SCAN_RADIUS; dx++) {
			for (int dy = -VISION_SCAN_RADIUS; dy <= VISION_SCAN_RADIUS; dy++) {
				for (int dz = -VISION_SCAN_RADIUS; dz <= VISION_SCAN_RADIUS; dz++) {
					// Quick coarse cull before checking block state; exact distance uses block center below.
					if (dx * dx + dy * dy + dz * dz > 100) {
						continue;
					}
					mutablePos.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
					BlockState state = world.getBlockState(mutablePos);
					boolean isNailoongBlock = state.isOf(ModBlocks.NAILOONG_BLOCK);
					boolean isOre = !isNailoongBlock && isNailoongOre(state);
					boolean isGemOre = !isNailoongBlock && !isOre && isNailoongGemOre(state);
					if (!isNailoongBlock && !isOre && !isGemOre) {
						continue;
					}
					if (isNailoongBlock && visibleNailoongBlock != null) {
						continue;
					}

					Vec3d blockCenter = Vec3d.ofCenter(mutablePos);
					Vec3d toBlock = blockCenter.subtract(eyePos);
					double distSq = toBlock.lengthSquared();
					if (distSq > VISION_RANGE_SQ) {
						continue;
					}
					if (distSq >= 1.0e-6 && lookVec.dotProduct(toBlock.normalize()) <= VISION_FOV_DOT_THRESHOLD) {
						continue;
					}

					BlockHitResult rayHit = world.raycast(new RaycastContext(
						eyePos,
						blockCenter,
						RaycastContext.ShapeType.VISUAL,
						RaycastContext.FluidHandling.NONE,
						player
					));
					boolean unobstructed = rayHit.getType() == HitResult.Type.MISS
						|| (rayHit.getType() == HitResult.Type.BLOCK && rayHit.getBlockPos().equals(mutablePos));
					if (!unobstructed) {
						continue;
					}

					BlockPos immutablePos = mutablePos.toImmutable();
					if (isNailoongBlock) {
						visibleNailoongBlock = immutablePos;
					} else if (isOre) {
						visibleOres.add(immutablePos);
						if (!seenOrePositions.contains(immutablePos) && distSq < nearestUnseenOreDistSq) {
							nearestUnseenOreDistSq = distSq;
							nearestUnseenOre = immutablePos;
						}
					} else {
						visibleGemOres.add(immutablePos);
						if (!seenGemOrePositions.contains(immutablePos) && distSq < nearestUnseenGemOreDistSq) {
							nearestUnseenGemOreDistSq = distSq;
							nearestUnseenGemOre = immutablePos;
						}
					}
				}
			}
		}

		return new VisionScanResult(visibleNailoongBlock, visibleOres, nearestUnseenOre, visibleGemOres, nearestUnseenGemOre);
	}

	private record VisionScanResult(
		BlockPos visibleNailoongBlock,
		List<BlockPos> visibleOres,
		BlockPos nearestUnseenOre,
		List<BlockPos> visibleGemOres,
		BlockPos nearestUnseenGemOre
	) {
	}
}
