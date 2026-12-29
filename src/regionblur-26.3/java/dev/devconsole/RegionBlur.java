package dev.devconsole;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.GpuTexture;
import net.minecraft.client.Minecraft;

/**
 * Limits Minecraft's blur to the console. The frame is copied before the blur runs, and everything
 * outside the console's boxes is copied back afterwards. No shaders of our own.
 */
public final class RegionBlur {
	private static final List<int[]> BOXES = new ArrayList<>();
	private static boolean active;
	private static GpuTexture backup;

	/** Called each frame before the console draws; owned is true if the console requested the blur. */
	static void begin(boolean owned) {
		BOXES.clear();
		active = owned;
	}

	/** A box in screen pixels, measured from the top left. */
	static void add(int x1, int y1, int x2, int y2) {
		if (!active) return;
		int height = Minecraft.getInstance().gameRenderer.mainRenderTarget().height;
		BOXES.add(new int[] {x1, height - y2, x2, height - y1}); // textures start at the bottom
	}

	public static boolean wantsStrength() {
		return Console.INSTANCE.isOpen() && ConsoleConfig.get().blur;
	}

	public static int strength() {
		return ConsoleConfig.get().blurStrength;
	}

	public static void around(Runnable blur) {
		// A menu's own blur is left alone.
		if (!active || BOXES.isEmpty()) {
			blur.run();
			return;
		}
		active = false;

		GpuTexture color = Minecraft.getInstance().gameRenderer.mainRenderTarget().getColorTexture();
		int width = color.getWidth(0);
		int height = color.getHeight(0);
		if (backup == null || backup.getWidth(0) != width || backup.getHeight(0) != height
				|| backup.getFormat() != color.getFormat()) {
			if (backup != null) backup.close();
			backup = RenderSystem.getDevice().createTexture("devconsole blur backup", color.usage(),
					color.getFormat(), width, height, 1, 1);
		}

		copy(color, backup, 0, 0, width, height);
		blur.run();
		for (int[] r : Regions.outside(width, height, BOXES)) {
			copy(backup, color, r[0], r[1], r[2] - r[0], r[3] - r[1]);
		}
	}

	private static void copy(GpuTexture from, GpuTexture to, int x, int y, int width, int height) {
		RenderSystem.getDevice().createCommandEncoder().copyTextureToTexture(from, to, 0, x, y, x, y, width, height);
	}
}
