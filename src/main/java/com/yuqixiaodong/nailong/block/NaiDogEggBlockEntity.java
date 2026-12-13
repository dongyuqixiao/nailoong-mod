package com.yuqixiaodong.nailong.block;

import com.yuqixiaodong.nailong.entity.ModEntities;
import com.yuqixiaodong.nailong.entity.NaiDogEntity;
import com.yuqixiaodong.nailong.item.ModItems;
import com.yuqixiaodong.nailong.item.NaiDogEggItem;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ItemStackParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class NaiDogEggBlockEntity extends BlockEntity {
	public static final int HATCH_TICKS = 3600;

	/** Same layout as the item's CUSTOM_DATA. Empty = fresh egg. */
	private NbtCompound data = new NbtCompound();
	private int progress;
	@Nullable
	private UUID placer;
	private boolean baseOk;

	public NaiDogEggBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.NAI_DOG_EGG, pos, state);
	}

	public boolean isDormant() {
		return this.data.getBoolean(NaiDogEggItem.KEY_DORMANT);
	}

	public int getProgressPercent() {
		return Math.min(100, this.progress * 100 / HATCH_TICKS);
	}

	public void loadFromStack(ItemStack stack, @Nullable PlayerEntity player) {
		this.data = NaiDogEggItem.isDormant(stack) ? NaiDogEggItem.getData(stack) : new NbtCompound();
		this.progress = 0;
		this.placer = player == null ? null : player.getUuid();
		this.markDirty();
	}

	/** Stack returned when the block is broken: fresh egg (progress lost) or dormant egg with all data. */
	public ItemStack createStack() {
		if (isDormant()) {
			return NaiDogEggItem.createDormantStack(this.data);
		}
		return new ItemStack(ModBlocks.NAI_DOG_EGG);
	}

	public static boolean hasBase(World world, BlockPos pos) {
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				BlockPos p = pos.add(dx, -1, dz);
				if (!world.isChunkLoaded(p) || !world.getBlockState(p).isOf(ModBlocks.NAILOONG_BLOCK)) {
					return false;
				}
			}
		}
		return true;
	}

	public static void tick(World world, BlockPos pos, BlockState state, NaiDogEggBlockEntity be) {
		if (!(world instanceof ServerWorld sw) || be.isDormant()) {
			return;
		}
		long t = sw.getTime();
		if ((t + pos.asLong()) % 10 == 0) {
			be.baseOk = hasBase(sw, pos);
		}
		if (!be.baseOk) {
			return;
		}
		be.progress++;
		if (be.progress % 8 == 0) {
			double x = pos.getX() + 0.5;
			double y = pos.getY() + 0.6;
			double z = pos.getZ() + 0.5;
			sw.spawnParticles(ParticleTypes.CLOUD, x, y, z, 2, 0.22, 0.3, 0.22, 0.01);
			if (be.progress % 16 == 0) {
				sw.spawnParticles(ParticleTypes.WAX_ON, x, y + 0.2, z, 3, 0.25, 0.3, 0.25, 0.0);
			}
		}
		if (be.progress % 50 == 0) {
			sw.playSound(null, pos, SoundEvents.ENTITY_TURTLE_EGG_CRACK, SoundCategory.BLOCKS, 0.35f, 1.0f + sw.random.nextFloat() * 0.3f);
		}
		if (be.progress % 100 == 0) {
			be.markDirty();
		}
		if (be.progress >= HATCH_TICKS) {
			be.hatch(sw, pos);
		}
	}

	private void hatch(ServerWorld world, BlockPos pos) {
		world.setBlockState(pos, Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL);
		world.playSound(null, pos, SoundEvents.ENTITY_TURTLE_EGG_BREAK, SoundCategory.BLOCKS, 1.0f, 1.1f);
		world.spawnParticles(
			new ItemStackParticleEffect(ParticleTypes.ITEM, new ItemStack(Items.EGG)),
			pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 24, 0.25, 0.25, 0.25, 0.1
		);
		NaiDogEntity dog = ModEntities.NAI_DOG.create(world);
		if (dog != null) {
			dog.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, world.random.nextFloat() * 360.0f, 0.0f);
			dog.setInSittingPose(true);
			world.spawnEntity(dog);
		}
	}

	/** Server-side right click on a dormant egg. */
	public void handleDormantUse(ServerWorld world, BlockPos pos, PlayerEntity player, ItemStack held) {
		UUID owner = this.data.containsUuid("Owner") ? this.data.getUuid("Owner") : null;
		boolean allowed = owner == null || player.getUuid().equals(owner) || player.getUuid().equals(this.placer);
		if (!allowed) {
			player.sendMessage(Text.translatable("message.nailoong.nai_dog_egg.not_owner"), true);
			return;
		}
		long remain = this.data.getLong(NaiDogEggItem.KEY_READY_TICK) - world.getTime();
		if (remain > 0) {
			player.sendMessage(Text.translatable("message.nailoong.nai_dog_egg.cooldown", formatTicks(remain)), true);
			return;
		}
		if (!(held.isOf(ModItems.YELLOW_PEACH) || held.isOf(ModBlocks.NAILOONG_BLOCK.asItem()))) {
			player.sendMessage(Text.translatable("message.nailoong.nai_dog_egg.ready_hint"), true);
			return;
		}
		NbtCompound snapshot = this.data.copy();
		held.decrementUnlessCreative(1, player);
		world.setBlockState(pos, Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL);
		NaiDogEntity.restoreFromDormantData(world, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, snapshot);
		world.spawnParticles(ParticleTypes.CLOUD, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 20, 0.3, 0.3, 0.3, 0.05);
		world.spawnParticles(ParticleTypes.HEART, pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5, 6, 0.3, 0.3, 0.3, 0.0);
		player.sendMessage(Text.translatable("message.nailoong.nai_dog_egg.awakened"), true);
	}

	public static String formatTicks(long ticks) {
		long seconds = (ticks + 19) / 20;
		return String.format("%d:%02d", seconds / 60, seconds % 60);
	}

	@Override
	protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
		super.writeNbt(nbt, registries);
		nbt.put("DogData", this.data.copy());
		nbt.putInt("Progress", this.progress);
		if (this.placer != null) {
			nbt.putUuid("Placer", this.placer);
		}
	}

	@Override
	protected void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
		super.readNbt(nbt, registries);
		this.data = nbt.getCompound("DogData");
		this.progress = nbt.getInt("Progress");
		this.placer = nbt.containsUuid("Placer") ? nbt.getUuid("Placer") : null;
	}
}
