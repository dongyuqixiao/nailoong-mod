package com.yuqixiaodong.nailong.client.screen;

import com.yuqixiaodong.nailong.client.accessory.AccessoryClientState;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/**
 * 仿 Curios/泰拉饰品栏风格切换按钮：置于玩家立绘框右上角，与原版配方书按钮零冲突。
 */
public class AccessoryTabButton extends ButtonWidget {
	public static final int OFFSET_X = 59;
	public static final int OFFSET_Y = 9;
	public static final int SIZE = 16;

	public enum Mode {
		TO_ACCESSORY,
		BACK_TO_INVENTORY
	}

	private final Mode mode;

	public AccessoryTabButton(int x, int y, Mode mode, PressAction onPress) {
		super(x, y, SIZE, SIZE, Text.empty(), onPress, DEFAULT_NARRATION_SUPPLIER);
		this.mode = mode;
	}

	@Override
	protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
		int x = this.getX();
		int y = this.getY();
		boolean hovered = this.isHovered();

		int bgColor = hovered ? 0xFF47371B : 0xFF2B2214;
		int borderColor = hovered ? 0xFFFFD84A : 0xFFC98C18;

		context.fill(x, y, x + SIZE, y + SIZE, bgColor);
		context.drawBorder(x, y, SIZE, SIZE, borderColor);

		if (this.mode == Mode.TO_ACCESSORY) {
			ItemStack equipped = AccessoryClientState.getSlot0();
			if (!equipped.isEmpty()) {
				context.getMatrices().push();
				context.getMatrices().translate(x + 2.0f, y + 2.0f, 0.0f);
				context.getMatrices().scale(0.75f, 0.75f, 1.0f);
				context.drawItem(equipped, 0, 0);
				context.getMatrices().pop();
			} else {
				// 精致奶龙结晶轮廓图标（无装备时）
				int rim = hovered ? 0xFFFFE57F : 0xFFE6AD28;
				int core = hovered ? 0xFFFFF6C7 : 0xFFFFD84A;
				context.fill(x + 7, y + 3, x + 9, y + 13, rim);
				context.fill(x + 5, y + 5, x + 11, y + 11, rim);
				context.fill(x + 4, y + 7, x + 12, y + 9, rim);
				context.fill(x + 7, y + 5, x + 9, y + 11, core);
				context.fill(x + 6, y + 7, x + 10, y + 9, core);
			}
		} else {
			// 返回背包小图标
			int bagOuter = hovered ? 0xFFD99A4E : 0xFFB87938;
			int bagInner = hovered ? 0xFFF3C677 : 0xFFD8A04E;
			int clasp = 0xFFFFE57F;
			context.fill(x + 5, y + 3, x + 11, y + 5, bagOuter);
			context.fill(x + 4, y + 5, x + 12, y + 13, bagOuter);
			context.fill(x + 5, y + 6, x + 11, y + 12, bagInner);
			context.fill(x + 7, y + 7, x + 9, y + 9, clasp);
		}
	}

	public List<Text> getHoverTooltipLines() {
		if (this.mode == Mode.TO_ACCESSORY) {
			ItemStack equipped = AccessoryClientState.getSlot0();
			Text second = equipped.isEmpty()
				? Text.translatable("gui.nailoong.accessory.tab_empty").formatted(Formatting.GRAY)
				: Text.translatable("gui.nailoong.accessory.tab_equipped", equipped.getName()).formatted(Formatting.YELLOW);
			return List.of(
				Text.translatable("gui.nailoong.accessory.tab_title").formatted(Formatting.GOLD),
				second
			);
		}
		return List.of(
			Text.translatable("gui.nailoong.accessory.back_title").formatted(Formatting.GOLD),
			Text.translatable("gui.nailoong.accessory.back_hint").formatted(Formatting.GRAY)
		);
	}
}
