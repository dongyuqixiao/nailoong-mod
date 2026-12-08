package com.yuqixiaodong.nailong;

import com.yuqixiaodong.nailong.block.ModBlocks;
import com.yuqixiaodong.nailong.block.NailoongBlock;
import com.yuqixiaodong.nailong.client.sound.NailoongMiningSoundInstance;
import com.yuqixiaodong.nailong.sound.ModSounds;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

public class NailoongClient implements ClientModInitializer {
	private static final int VISION_CHECK_INTERVAL_TICKS = 5;
	private static final double VISION_RANGE = 9.0;
	private static final double VISION_RANGE_SQ = VISION_RANGE * VISION_RANGE;
	private static final int VISION_SCAN_RADIUS = 9;
	private static final double VISION_FOV_DOT_THRESHOLD = 0.5;
	private static final int VISION_COOLDOWN_TICKS = 45 * 20;

	private static NailoongMiningSoundInstance activeMiningSound;
	private static int visionCheckTickCounter = 0;
	private static int visionCooldownTicks = 0;
	private static boolean wasNailoongVisible = false;

	@Override
	public void onInitializeClient() {
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.NAILOONG_BLOCK, RenderLayer.getCutout());
		NailoongBlock.onClientPlacedCallback = () -> wasNailoongVisible = true;
		ClientTickEvents.END_CLIENT_TICK.register(NailoongClient::onEndClientTick);
	}

	private static void onEndClientTick(MinecraftClient client) {
		if (client.player == null || client.world == null || client.interactionManager == null) {
			stopMiningSound(client);
			wasNailoongVisible = false;
			visionCheckTickCounter = 0;
			visionCooldownTicks = 0;
			return;
		}
		if (client.isPaused()) {
			return;
		}

		updateMiningSound(client);
		updateVisionSound(client);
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
		return client.world.getBlockState(hitPos).isOf(ModBlocks.NAILOONG_BLOCK) ? hitPos : null;
	}

	private static void stopMiningSound(MinecraftClient client) {
		if (activeMiningSound != null) {
			client.getSoundManager().stop(activeMiningSound);
			activeMiningSound = null;
		}
	}

	private static void updateVisionSound(MinecraftClient client) {
		if (visionCooldownTicks > 0) {
			visionCooldownTicks--;
		}

		visionCheckTickCounter++;
		if (visionCheckTickCounter < VISION_CHECK_INTERVAL_TICKS) {
			return;
		}
		visionCheckTickCounter = 0;

		BlockPos visiblePos = findVisibleNailoongBlock(client.player, client.world);
		if (visiblePos != null) {
			if (!wasNailoongVisible && visionCooldownTicks == 0) {
				client.getSoundManager().play(new PositionedSoundInstance(
					ModSounds.WOW,
					SoundCategory.BLOCKS,
					1.0f,
					1.0f,
					SoundInstance.createRandom(),
					visiblePos
				));
				visionCooldownTicks = VISION_COOLDOWN_TICKS;
			}
			wasNailoongVisible = true;
		} else {
			wasNailoongVisible = false;
		}
	}

	private static BlockPos findVisibleNailoongBlock(ClientPlayerEntity player, ClientWorld world) {
		Vec3d eyePos = player.getEyePos();
		Vec3d lookVec = player.getRotationVec(1.0f).normalize();
		BlockPos center = BlockPos.ofFloored(eyePos);
		BlockPos.Mutable mutablePos = new BlockPos.Mutable();

		for (int dx = -VISION_SCAN_RADIUS; dx <= VISION_SCAN_RADIUS; dx++) {
			for (int dy = -VISION_SCAN_RADIUS; dy <= VISION_SCAN_RADIUS; dy++) {
				for (int dz = -VISION_SCAN_RADIUS; dz <= VISION_SCAN_RADIUS; dz++) {
					// Quick coarse cull before checking block state; exact distance uses block center below.
					if (dx * dx + dy * dy + dz * dz > 100) {
						continue;
					}
					mutablePos.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
					if (!world.getBlockState(mutablePos).isOf(ModBlocks.NAILOONG_BLOCK)) {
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
					if (unobstructed) {
						return mutablePos.toImmutable();
					}
				}
			}
		}
		return null;
	}
}
