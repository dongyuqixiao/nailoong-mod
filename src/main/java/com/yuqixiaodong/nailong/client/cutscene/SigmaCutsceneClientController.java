package com.yuqixiaodong.nailong.client.cutscene;

import com.yuqixiaodong.nailong.network.SigmaNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * 方案 A 电影级客户端实机运镜控制器：
 * - 100% 亚帧连续时间驱动（elapsedTicks + tickDelta），根除 20Hz 卡顿
 * - 全程基于 Boss 局部基向量 (forward, viewerRight, up) 的 C1 连续三次 Hermite 单镜到底轨道 + 连续 lookAt 注视点
 * - 初见完整版（0.0s~8.5s 3 幕运镜 + 8.5s~11.5s 自由视角开场裂地重锤蓄力 = 11.5s 精准卡点 BGM 高潮）
 * - 再战快切版（0.0s~1.5s 丝滑推拉，支持按空格跳过）
 * - 动态电影 FOV、3.6s 碰拳指数衰减震屏与重击音效、起终零跳变/零甩头、距眼位 <0.72 格自动切回第一人称防穿头。
 */
public final class SigmaCutsceneClientController {
	private static final int FULL_DURATION_TICKS = 170; // 8.5s
	private static final int FAST_DURATION_TICKS = 30;  // 1.5s
	private static final double FULL_DURATION_SEC = FULL_DURATION_TICKS / 20.0;
	private static final double FAST_DURATION_SEC = FAST_DURATION_TICKS / 20.0;

	// 地下 25×25×10 封闭厅 Boss 局部安全边界（防止穿墙/穿柱/穿地板天花板）
	private static final double ARENA_MIN_FWD = -6.0;
	private static final double ARENA_MAX_FWD = 15.6;
	private static final double ARENA_MAX_SIDE = 10.2;
	private static final double ARENA_MIN_UP = 0.9;
	private static final double ARENA_MAX_UP = 8.8;

	private static final double THIRD_PERSON_DIST_THRESHOLD = 0.72;
	private static final int FIST_CLASH_TICK = 72; // t = 3.60s
	private static final double FIST_CLASH_SEC = FIST_CLASH_TICK / 20.0;
	private static final double FIST_CLASH_SHAKE_DURATION = 0.35;

	private static boolean active = false;
	private static boolean firstEncounter = true;
	private static int bossEntityId = -1;
	private static Vec3d bossPos = Vec3d.ZERO;
	private static Vec3d playerPos = Vec3d.ZERO;
	private static float bossYaw = 0.0f;
	private static float playerYaw = 180.0f;
	private static int elapsedTicks = 0;
	private static boolean playedPunchCue = false;
	private static boolean skipSent = false;

	private static Vec3d startCamPos = Vec3d.ZERO;
	private static Vec3d startLookAt = Vec3d.ZERO;
	private static boolean hasCapturedStart = false;
	private static float lastSyncedYaw = 180.0f;
	private static float lastSyncedPitch = 0.0f;

	private SigmaCutsceneClientController() {
	}

	public static boolean isActive() {
		return active;
	}

	public static void applyPayload(SigmaNetworking.SigmaCutscenePayload payload) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (!payload.active()) {
			if (active && client != null && client.player != null) {
				Vec3d eye = client.player.getCameraPosVec(1.0f);
				Vec3d target = bossPos.add(0.0, 1.80, 0.0);
				CameraPose finalLook = lookAtPose(eye, target, false);
				applyPlayerLook(client.player, finalLook.yaw(), finalLook.pitch());
			}
			reset();
			return;
		}
		active = true;
		firstEncounter = payload.firstEncounter();
		bossEntityId = payload.bossEntityId();
		bossPos = new Vec3d(payload.bossX(), payload.bossY(), payload.bossZ());
		playerPos = new Vec3d(payload.playerX(), payload.playerY(), payload.playerZ());
		bossYaw = payload.bossYaw();
		playerYaw = payload.playerYaw();
		elapsedTicks = 0;
		playedPunchCue = false;
		skipSent = false;
		hasCapturedStart = false;

		if (client != null && client.player != null) {
			captureStartPose(client.player);
		}
	}

	private static void captureStartPose(ClientPlayerEntity player) {
		startCamPos = player.getCameraPosVec(1.0f);
		startLookAt = startCamPos.add(player.getRotationVec(1.0f).multiply(10.0));
		lastSyncedYaw = player.getYaw();
		lastSyncedPitch = player.getPitch();
		hasCapturedStart = true;
	}

	public static void reset() {
		active = false;
		bossEntityId = -1;
		elapsedTicks = 0;
		playedPunchCue = false;
		skipSent = false;
		hasCapturedStart = false;
	}

	public static void tick(MinecraftClient client) {
		if (!active) {
			return;
		}
		if (client.player == null || client.world == null || !client.player.isAlive()) {
			reset();
			return;
		}
		if (!hasCapturedStart) {
			captureStartPose(client.player);
		}
		Entity boss = client.world.getEntityById(bossEntityId);
		if (bossEntityId >= 0 && boss != null && !boss.isAlive()) {
			reset();
			return;
		}
		if (boss != null) {
			bossPos = boss.getPos();
		}

		elapsedTicks++;

		// 平滑同步玩家自身视角正对 Boss（确保退出瞬间 0° 无甩头）
		double tSec = elapsedTicks / 20.0;
		syncPlayerFacingBoss(client.player, client.player.getCameraPosVec(1.0f), tSec);

		// 初见 t = 3.60s 配合 Boss 双拳重击对撞播放沉闷重击音效
		if (firstEncounter && !playedPunchCue && elapsedTicks >= FIST_CLASH_TICK) {
			playedPunchCue = true;
			client.world.playSound(
				bossPos.x, bossPos.y + 2.0, bossPos.z,
				SoundEvents.ENTITY_IRON_GOLEM_ATTACK,
				SoundCategory.HOSTILE,
				1.45f,
				0.54f,
				false
			);
			client.world.playSound(
				bossPos.x, bossPos.y + 2.0, bossPos.z,
				SoundEvents.BLOCK_ANVIL_LAND,
				SoundCategory.HOSTILE,
				0.42f,
				0.45f,
				false
			);
		}

		// 快切模式支持按空格跳过
		if (!firstEncounter && !skipSent && client.options.jumpKey.isPressed() && elapsedTicks >= 4) {
			skipSent = true;
			ClientPlayNetworking.send(new SigmaNetworking.SkipCutsceneC2SPayload());
		}

		int maxTicks = firstEncounter ? FULL_DURATION_TICKS : FAST_DURATION_TICKS;
		if (elapsedTicks >= maxTicks + 10) {
			// 客户端安全兜底：防网络包丢失导致永久锁死视角
			reset();
		}
	}

	public record CameraPose(Vec3d pos, float yaw, float pitch, boolean thirdPerson) {
	}

	private record PosVel(Vec3d pos, Vec3d vel) {
	}

	public static CameraPose computeCameraPose(MinecraftClient client, float tickDelta) {
		double tSec = (elapsedTicks + tickDelta) / 20.0;
		Vec3d playerEye = client != null && client.player != null
			? client.player.getCameraPosVec(tickDelta)
			: playerPos.add(0.0, 1.62, 0.0);

		if (client != null && client.player != null && !hasCapturedStart) {
			captureStartPose(client.player);
		}

		Vec3d originStartPos = hasCapturedStart ? startCamPos : playerEye;
		Vec3d originStartLook = hasCapturedStart ? startLookAt : bossPos.add(0.0, 1.85, 0.0);

		// Boss 局部基向量：bossForward 指向玩家/门洞，viewerRight 为玩家面向 Boss 时的右侧方向
		Vec3d bossForward = Vec3d.fromPolar(0.0f, bossYaw).normalize();
		Vec3d viewerRight = new Vec3d(bossForward.z, 0.0, -bossForward.x);
		Vec3d bossChest = bossPos.add(0.0, 1.85, 0.0);
		Vec3d bossFace = bossPos.add(0.0, 2.72, 0.0);
		Vec3d bossReturnTarget = bossPos.add(0.0, 1.80, 0.0);

		if (client != null && client.player != null) {
			syncPlayerFacingBoss(client.player, playerEye, tSec);
		}

		Vec3d camPos;
		Vec3d lookAt;

		if (!firstEncounter) {
			// 1.5s 丝滑快切：真实眼位 -> 右前中景 -> 丝滑收回玩家眼位
			double pSec = MathHelper.clamp(tSec, 0.0, FAST_DURATION_SEC);
			Vec3d midPos = bossLocal(bossPos, bossForward, viewerRight, 5.6, 1.8, 2.25);
			if (pSec <= 0.72) {
				Vec3d midVel = bossForward.multiply(-1.1).add(viewerRight.multiply(-2.2));
				camPos = hermiteVec(originStartPos, Vec3d.ZERO, midPos, midVel, pSec, 0.72);
				camPos = clampInsideArena(camPos, bossPos, bossForward, viewerRight);
				lookAt = lerpVec(originStartLook, bossFace, smootherStep(pSec / 0.72));
			} else {
				Vec3d midVel = bossForward.multiply(-1.1).add(viewerRight.multiply(-2.2));
				double segT = pSec - 0.72;
				double segDt = FAST_DURATION_SEC - 0.72;
				camPos = hermiteVec(midPos, midVel, playerEye, Vec3d.ZERO, segT, segDt);
				// 最后 0.3s 放开钳制，精确贴合玩家真实眼位
				if (pSec < FAST_DURATION_SEC - 0.30) {
					camPos = clampInsideArena(camPos, bossPos, bossForward, viewerRight);
				}
				lookAt = lerpVec(bossFace, bossReturnTarget, smootherStep(segT / segDt));
			}
			boolean thirdPerson = camPos.distanceTo(playerEye) >= THIRD_PERSON_DIST_THRESHOLD;
			return lookAtPose(camPos, lookAt, thirdPerson);
		}

		// 初见完整版（0.0s ~ 8.5s，C1 连续一镜到底 3 幕轨道）
		double pSec = MathHelper.clamp(tSec, 0.0, FULL_DURATION_SEC);
		if (pSec < 3.0) {
			// 第 1 幕（0.0s ~ 3.0s）：从玩家眼位滑出至右后越肩低机位，沿 Hermite 弧线推向大厅中央并无缝衔接第 2 幕起点速度
			PosVel at3 = evalOrbitPosAndVel(3.0, bossPos, bossForward, viewerRight);
			Vec3d overShoulder = bossLocal(bossPos, bossForward, viewerRight, 14.3, 1.35, 1.38);
			Vec3d dirToAt3 = at3.pos().subtract(overShoulder);
			Vec3d midVel = dirToAt3.multiply(0.55);

			if (pSec <= 1.05) {
				camPos = hermiteVec(originStartPos, Vec3d.ZERO, overShoulder, midVel, pSec, 1.05);
			} else {
				camPos = hermiteVec(overShoulder, midVel, at3.pos(), at3.vel(), pSec - 1.05, 1.95);
			}
			// 起镜 0.25s 内逐渐进入钳制，保证 t=0.0s 与真实眼位零跳变
			if (pSec > 0.25) {
				camPos = clampInsideArena(camPos, bossPos, bossForward, viewerRight);
			}
			lookAt = lerpVec(originStartLook, bossChest, smootherStep(pSec / 3.0));
		} else if (pSec <= 7.0) {
			// 第 2 幕（3.0s ~ 7.0s）：连续圆弧侧绕拉升（半径 5.30->3.48，机位 1.40->2.50），后段呼吸感微推
			PosVel orbit = evalOrbitPosAndVel(pSec, bossPos, bossForward, viewerRight);
			camPos = clampInsideArena(orbit.pos(), bossPos, bossForward, viewerRight);
			if (pSec <= 5.0) {
				lookAt = lerpVec(bossChest, bossFace, smootherStep((pSec - 3.0) / 2.0));
			} else {
				double breathY = 0.015 * Math.sin(pSec * 1.6);
				lookAt = bossFace.add(0.0, breathY, 0.0);
			}
		} else {
			// 第 3 幕（7.0s ~ 8.5s）：从圆弧终点速度和位置无缝归位回玩家第一人称眼位
			PosVel at7 = evalOrbitPosAndVel(7.0, bossPos, bossForward, viewerRight);
			double segT = pSec - 7.0;
			double segDt = FULL_DURATION_SEC - 7.0;
			camPos = hermiteVec(at7.pos(), at7.vel(), playerEye, Vec3d.ZERO, segT, segDt);
			if (pSec < FULL_DURATION_SEC - 0.45) {
				camPos = clampInsideArena(camPos, bossPos, bossForward, viewerRight);
			}
			lookAt = lerpVec(bossFace, bossReturnTarget, smootherStep(segT / segDt));
		}

		boolean thirdPerson = camPos.distanceTo(playerEye) >= THIRD_PERSON_DIST_THRESHOLD;
		return lookAtPose(camPos, lookAt, thirdPerson);
	}

	/**
	 * 第 2 幕（3.0s ~ 7.0s）极坐标连续圆弧及其解析导数（确保与第 1/3 幕 Hermite 衔接速度 100% 连续）。
	 */
	private static PosVel evalOrbitPosAndVel(double tSec, Vec3d origin, Vec3d fwd, Vec3d rgt) {
		double angleDeg;
		double dAngleDeg;
		double radius;
		double dRadius;
		double height;
		double dHeight;

		if (tSec <= 5.0) {
			double t = MathHelper.clamp(tSec - 3.0, 0.0, 2.0);
			double dt = 2.0;
			angleDeg = hermiteScalar(32.0, -14.0, 6.0, -6.5, t, dt);
			dAngleDeg = hermiteScalarDeriv(32.0, -14.0, 6.0, -6.5, t, dt);
			radius = hermiteScalar(5.30, -1.35, 3.82, -0.22, t, dt);
			dRadius = hermiteScalarDeriv(5.30, -1.35, 3.82, -0.22, t, dt);
			height = hermiteScalar(1.40, 0.35, 2.42, 0.06, t, dt);
			dHeight = hermiteScalarDeriv(1.40, 0.35, 2.42, 0.06, t, dt);
		} else {
			double t = MathHelper.clamp(tSec - 5.0, 0.0, 2.0);
			double dt = 2.0;
			double u = t / dt;
			double s = Math.sin(Math.PI * u);
			double w = s * s; // w 与 dw/dt 在 u=0 和 u=1 处均为 0，保证边界绝对 C1 连续
			double dwDt = Math.PI * s * Math.cos(Math.PI * u);

			double br = 0.035 * Math.sin(tSec * 2.2) * w;
			double dBr = 0.035 * (2.2 * Math.cos(tSec * 2.2) * w + Math.sin(tSec * 2.2) * dwDt);
			double bh = 0.020 * Math.sin(tSec * 1.7) * w;
			double dBh = 0.020 * (1.7 * Math.cos(tSec * 1.7) * w + Math.sin(tSec * 1.7) * dwDt);

			angleDeg = hermiteScalar(6.0, -6.5, -5.0, -2.5, t, dt);
			dAngleDeg = hermiteScalarDeriv(6.0, -6.5, -5.0, -2.5, t, dt);
			radius = hermiteScalar(3.82, -0.22, 3.48, -0.05, t, dt) + br;
			dRadius = hermiteScalarDeriv(3.82, -0.22, 3.48, -0.05, t, dt) + dBr;
			height = hermiteScalar(2.42, 0.06, 2.50, 0.0, t, dt) + bh;
			dHeight = hermiteScalarDeriv(2.42, 0.06, 2.50, 0.0, t, dt) + dBh;
		}

		double rad = Math.toRadians(angleDeg);
		double dRad = Math.toRadians(dAngleDeg);
		double cos = Math.cos(rad);
		double sin = Math.sin(rad);

		Vec3d pos = origin
			.add(fwd.multiply(radius * cos))
			.add(rgt.multiply(radius * sin))
			.add(0.0, height, 0.0);

		double fVel = dRadius * cos - radius * sin * dRad;
		double rVel = dRadius * sin + radius * cos * dRad;
		Vec3d vel = fwd.multiply(fVel).add(rgt.multiply(rVel)).add(0.0, dHeight, 0.0);
		return new PosVel(pos, vel);
	}

	/**
	 * 电影级动态 FOV（与 GameRendererMixin#getFov 协同，运镜结束平滑归位至玩家基准 FOV）。
	 */
	public static double computeCutsceneFov(double baseFov, float tickDelta) {
		if (!active) {
			return baseFov;
		}
		double tSec = (elapsedTicks + tickDelta) / 20.0;
		if (!firstEncounter) {
			double p = MathHelper.clamp(tSec, 0.0, FAST_DURATION_SEC);
			double target = Math.min(baseFov, 56.0);
			if (p <= 0.75) {
				return MathHelper.lerp(smootherStep(p / 0.75), baseFov, target);
			}
			return MathHelper.lerp(smootherStep((p - 0.75) / (FAST_DURATION_SEC - 0.75)), target, baseFov);
		}
		double p = MathHelper.clamp(tSec, 0.0, FULL_DURATION_SEC);
		double act1Fov = Math.min(baseFov, 64.0);
		double act2Fov = Math.min(baseFov, 48.0);
		double closeFov = Math.min(baseFov, 46.5);
		if (p <= 3.0) {
			return MathHelper.lerp(smootherStep(p / 3.0), baseFov, act1Fov);
		}
		if (p <= 5.0) {
			return MathHelper.lerp(smootherStep((p - 3.0) / 2.0), act1Fov, act2Fov);
		}
		if (p <= 7.0) {
			return MathHelper.lerp(smootherStep((p - 5.0) / 2.0), act2Fov, closeFov);
		}
		return MathHelper.lerp(smootherStep((p - 7.0) / (FULL_DURATION_SEC - 7.0)), closeFov, baseFov);
	}

	/**
	 * t = 3.60s 碰拳瞬间触发短暂有力的指数衰减微震屏（持续 0.35s）。
	 */
	public static float getShakeStrength(float tickDelta) {
		if (!active || !firstEncounter) {
			return 0.0f;
		}
		double tSec = (elapsedTicks + tickDelta) / 20.0;
		if (tSec < FIST_CLASH_SEC || tSec > FIST_CLASH_SEC + FIST_CLASH_SHAKE_DURATION) {
			return 0.0f;
		}
		double dt = tSec - FIST_CLASH_SEC;
		double decay = Math.exp(-dt * 9.5) * (1.0 - dt / FIST_CLASH_SHAKE_DURATION);
		return (float) MathHelper.clamp(decay, 0.0, 1.0);
	}

	private static void syncPlayerFacingBoss(ClientPlayerEntity player, Vec3d playerEye, double tSec) {
		Vec3d target = bossPos.add(0.0, 1.80, 0.0);
		CameraPose desired = lookAtPose(playerEye, target, false);
		double converge = firstEncounter
			? smootherStep(MathHelper.clamp(tSec / 6.5, 0.0, 1.0))
			: smootherStep(MathHelper.clamp(tSec / 0.9, 0.0, 1.0));
		float nextYaw = lastSyncedYaw + MathHelper.wrapDegrees(desired.yaw() - lastSyncedYaw) * (float) Math.max(0.18, converge);
		float nextPitch = MathHelper.lerp((float) Math.max(0.18, converge), lastSyncedPitch, desired.pitch());
		if (converge >= 0.999) {
			nextYaw = desired.yaw();
			nextPitch = desired.pitch();
		}
		lastSyncedYaw = nextYaw;
		lastSyncedPitch = nextPitch;
		applyPlayerLook(player, nextYaw, nextPitch);
	}

	private static void applyPlayerLook(ClientPlayerEntity player, float yaw, float pitch) {
		player.setYaw(yaw);
		player.prevYaw = yaw;
		player.setHeadYaw(yaw);
		player.prevHeadYaw = yaw;
		player.setBodyYaw(yaw);
		player.prevBodyYaw = yaw;
		player.setPitch(pitch);
		player.prevPitch = pitch;
	}

	public static void renderOverlay(DrawContext context, float tickDelta) {
		if (!active) {
			return;
		}
		MinecraftClient client = MinecraftClient.getInstance();
		int sw = context.getScaledWindowWidth();
		int sh = context.getScaledWindowHeight();
		double tSec = (elapsedTicks + tickDelta) / 20.0;
		double maxSec = firstEncounter ? FULL_DURATION_SEC : FAST_DURATION_SEC;

		// 上下电影黑边平滑伸缩
		double barIn = MathHelper.clamp(tSec / 0.50, 0.0, 1.0);
		double barOut = MathHelper.clamp((maxSec - tSec) / 0.60, 0.0, 1.0);
		double barFactor = smootherStep(Math.min(barIn, barOut));
		int barHeight = Math.round((float) (sh * 0.125 * barFactor));
		if (barHeight > 0) {
			context.fill(0, 0, sw, barHeight, 0xFF000000);
			context.fill(0, sh - barHeight, sw, sh, 0xFF000000);
		}

		// 第 2 幕后段高清微笑脸特写：优雅淡入并带轻微电影缩放感的大标题「猛奶-Sigma / SIGMA 试炼」
		if (firstEncounter && tSec >= 4.90 && tSec <= 7.30) {
			double fadeIn = MathHelper.clamp((tSec - 4.90) / 0.60, 0.0, 1.0);
			double fadeOut = MathHelper.clamp((7.30 - tSec) / 0.60, 0.0, 1.0);
			double alpha = smootherStep(Math.min(fadeIn, fadeOut));
			int a = MathHelper.clamp((int) Math.round(alpha * 255.0), 4, 255);
			int glowA = MathHelper.clamp((int) Math.round(alpha * 110.0), 2, 110);
			int titleColor = (a << 24) | 0xFFD95A;
			int glowColor = (glowA << 24) | 0xFF9F1C;
			int subColor = (a << 24) | 0xFFF3C4;

			double zoomProgress = MathHelper.clamp((tSec - 4.90) / 2.40, 0.0, 1.0);
			float titleScale = (float) MathHelper.lerp(zoomProgress, 2.45, 2.72);
			float subScale = (float) MathHelper.lerp(zoomProgress, 1.06, 1.16);

			TextRenderer tr = client.textRenderer;
			Text title = Text.translatable("cutscene.nailoong.sigma_boss.title");
			Text subtitle = Text.translatable("cutscene.nailoong.sigma_boss.subtitle");
			int tw = tr.getWidth(title);
			int subW = tr.getWidth(subtitle);

			context.getMatrices().push();
			context.getMatrices().translate(sw * 0.5f, sh * 0.72f, 0.0f);
			context.getMatrices().scale(titleScale, titleScale, 1.0f);
			// 柔和金色外描边阴影增强电影感
			context.drawText(tr, title, -tw / 2 + 1, 1, glowColor, false);
			context.drawText(tr, title, -tw / 2 - 1, -1, glowColor, false);
			context.drawTextWithShadow(tr, title, -tw / 2, 0, titleColor);
			context.getMatrices().pop();

			context.getMatrices().push();
			context.getMatrices().translate(sw * 0.5f, sh * 0.72f + 26.0f, 0.0f);
			context.getMatrices().scale(subScale, subScale, 1.0f);
			context.drawTextWithShadow(tr, subtitle, -subW / 2, 0, subColor);
			context.getMatrices().pop();
		} else if (!firstEncounter && tSec >= 0.10) {
			TextRenderer tr = client.textRenderer;
			Text hint = Text.translatable("cutscene.nailoong.sigma_boss.skip_hint");
			int hw = tr.getWidth(hint);
			context.drawTextWithShadow(tr, hint, (sw - hw) / 2, sh - Math.max(barHeight, 18) + 4, 0xCCFFE488);
		}
	}

	private static Vec3d bossLocal(Vec3d origin, Vec3d fwd, Vec3d rgt, double f, double r, double u) {
		double cf = MathHelper.clamp(f, ARENA_MIN_FWD, ARENA_MAX_FWD);
		double cr = MathHelper.clamp(r, -ARENA_MAX_SIDE, ARENA_MAX_SIDE);
		double cu = MathHelper.clamp(u, ARENA_MIN_UP, ARENA_MAX_UP);
		return origin.add(fwd.multiply(cf)).add(rgt.multiply(cr)).add(0.0, cu, 0.0);
	}

	private static Vec3d clampInsideArena(Vec3d worldPos, Vec3d origin, Vec3d fwd, Vec3d rgt) {
		Vec3d rel = worldPos.subtract(origin);
		double f = MathHelper.clamp(rel.dotProduct(fwd), ARENA_MIN_FWD, ARENA_MAX_FWD);
		double r = MathHelper.clamp(rel.dotProduct(rgt), -ARENA_MAX_SIDE, ARENA_MAX_SIDE);
		double u = MathHelper.clamp(rel.y, ARENA_MIN_UP, ARENA_MAX_UP);
		return origin.add(fwd.multiply(f)).add(rgt.multiply(r)).add(0.0, u, 0.0);
	}

	private static double smootherStep(double x) {
		double c = MathHelper.clamp(x, 0.0, 1.0);
		return c * c * c * (c * (c * 6.0 - 15.0) + 10.0);
	}

	private static double hermiteScalar(double p0, double v0, double p1, double v1, double t, double dt) {
		double u = MathHelper.clamp(t / dt, 0.0, 1.0);
		double u2 = u * u;
		double u3 = u2 * u;
		double h00 = 2.0 * u3 - 3.0 * u2 + 1.0;
		double h10 = u3 - 2.0 * u2 + u;
		double h01 = -2.0 * u3 + 3.0 * u2;
		double h11 = u3 - u2;
		return h00 * p0 + h10 * dt * v0 + h01 * p1 + h11 * dt * v1;
	}

	private static double hermiteScalarDeriv(double p0, double v0, double p1, double v1, double t, double dt) {
		double u = MathHelper.clamp(t / dt, 0.0, 1.0);
		double u2 = u * u;
		double dh00 = 6.0 * u2 - 6.0 * u;
		double dh10 = 3.0 * u2 - 4.0 * u + 1.0;
		double dh01 = -6.0 * u2 + 6.0 * u;
		double dh11 = 3.0 * u2 - 2.0 * u;
		return (dh00 * p0 + dh10 * dt * v0 + dh01 * p1 + dh11 * dt * v1) / dt;
	}

	private static Vec3d hermiteVec(Vec3d p0, Vec3d v0, Vec3d p1, Vec3d v1, double t, double dt) {
		return new Vec3d(
			hermiteScalar(p0.x, v0.x, p1.x, v1.x, t, dt),
			hermiteScalar(p0.y, v0.y, p1.y, v1.y, t, dt),
			hermiteScalar(p0.z, v0.z, p1.z, v1.z, t, dt)
		);
	}

	private static Vec3d lerpVec(Vec3d a, Vec3d b, double t) {
		return new Vec3d(
			MathHelper.lerp(t, a.x, b.x),
			MathHelper.lerp(t, a.y, b.y),
			MathHelper.lerp(t, a.z, b.z)
		);
	}

	private static CameraPose lookAtPose(Vec3d from, Vec3d target, boolean thirdPerson) {
		Vec3d d = target.subtract(from);
		double horiz = Math.hypot(d.x, d.z);
		float yaw = (float) (MathHelper.atan2(-d.x, d.z) * (180.0 / Math.PI));
		float pitch = (float) (-MathHelper.atan2(d.y, horiz) * (180.0 / Math.PI));
		return new CameraPose(from, yaw, MathHelper.clamp(pitch, -89.0f, 89.0f), thirdPerson);
	}
}
