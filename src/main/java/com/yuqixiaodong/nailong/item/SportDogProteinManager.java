package com.yuqixiaodong.nailong.item;

import com.yuqixiaodong.nailong.Nailoong;
import com.yuqixiaodong.nailong.attachment.ModAttachments;
import com.yuqixiaodong.nailong.attachment.SportDogProteinData;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/**
 * 「运动犬蛋白粉」偷吃彩蛋服务端管理器：
 * 10 秒反胃+失明 -> 不可抵消爆体处决 -> 复活严格返还 1 罐（无论死因与 keepInventory 开关）。
 */
@SuppressWarnings("UnstableApiUsage")
public final class SportDogProteinManager {
	public static final int OVERDOSE_DELAY_TICKS = 200;

	public static final RegistryKey<DamageType> OVERDOSE_DAMAGE_TYPE = RegistryKey.of(
		RegistryKeys.DAMAGE_TYPE,
		Nailoong.id("sport_dog_protein_overdose")
	);

	private SportDogProteinManager() {
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
				tickPlayer(player);
			}
		});

		ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) -> {
			SportDogProteinData oldData = oldPlayer.getAttachedOrCreate(ModAttachments.SPORT_DOG_PROTEIN_DATA);
			if (!alive) {
				newPlayer.setAttached(
					ModAttachments.SPORT_DOG_PROTEIN_DATA,
					new SportDogProteinData(oldData.pendingSportDogProteinReturn(), 0)
				);
			} else {
				newPlayer.setAttached(ModAttachments.SPORT_DOG_PROTEIN_DATA, oldData);
			}
		});

		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
			if (alive) {
				// 末地返回传送门也会触发 AFTER_RESPAWN(alive=true)，绝不能提前返还或清除倒计时
				return;
			}
			SportDogProteinData data = newPlayer.getAttachedOrCreate(ModAttachments.SPORT_DOG_PROTEIN_DATA);
			if (!data.pendingSportDogProteinReturn()) {
				return;
			}
			newPlayer.setAttached(ModAttachments.SPORT_DOG_PROTEIN_DATA, SportDogProteinData.EMPTY);
			ItemStack refund = new ItemStack(ModItems.SPORT_DOG_PROTEIN_POWDER, 1);
			if (!newPlayer.getInventory().insertStack(refund) && !refund.isEmpty()) {
				ItemEntity dropped = newPlayer.dropItem(refund, false);
				if (dropped != null) {
					SportDogProteinPowderItem.protectDrop(dropped);
				}
			}
			newPlayer.sendMessage(Text.translatable("message.nailoong.sport_dog_protein.returned").formatted(Formatting.GOLD), true);
		});
	}

	public static boolean isOverdosing(ServerPlayerEntity player) {
		if (player == null) {
			return false;
		}
		return player.getAttachedOrCreate(ModAttachments.SPORT_DOG_PROTEIN_DATA).sportDogProteinDeathTicks() > 0;
	}

	public static void onPlayerAteSportDogProtein(ServerPlayerEntity player) {
		if (player == null) {
			return;
		}
		player.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, OVERDOSE_DELAY_TICKS, 0, false, true, true));
		player.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, OVERDOSE_DELAY_TICKS, 0, false, true, true));
		player.sendMessage(Text.translatable("message.nailoong.sport_dog_protein.ate").formatted(Formatting.GOLD), true);

		SportDogProteinData current = player.getAttachedOrCreate(ModAttachments.SPORT_DOG_PROTEIN_DATA);
		boolean pendingReturn = current.pendingSportDogProteinReturn() || !player.isCreative();
		player.setAttached(
			ModAttachments.SPORT_DOG_PROTEIN_DATA,
			new SportDogProteinData(pendingReturn, OVERDOSE_DELAY_TICKS)
		);
	}

	private static void tickPlayer(ServerPlayerEntity player) {
		if (!player.isAlive() || player.isDead() || player.isSpectator()) {
			return;
		}
		SportDogProteinData data = player.getAttachedOrCreate(ModAttachments.SPORT_DOG_PROTEIN_DATA);
		if (data.sportDogProteinDeathTicks() <= 0) {
			return;
		}
		int next = data.sportDogProteinDeathTicks() - 1;
		player.setAttached(ModAttachments.SPORT_DOG_PROTEIN_DATA, data.withDeathTicks(next));
		if (next == 0) {
			player.damage(player.getDamageSources().create(OVERDOSE_DAMAGE_TYPE), Float.MAX_VALUE);
		}
	}
}
