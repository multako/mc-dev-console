package dev.devconsole;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/** Rectangle arithmetic. A rectangle is {x1, y1, x2, y2}. */
final class Regions {
	private Regions() { }

	/** Non-overlapping rectangles covering the part of a width x height area that no box covers. */
	static List<int[]> outside(int width, int height, List<int[]> boxes) {
		TreeSet<Integer> edges = new TreeSet<>(List.of(0, height));
		for (int[] box : boxes) {
			edges.add(Math.clamp(box[1], 0, height));
			edges.add(Math.clamp(box[3], 0, height));
		}

		List<int[]> result = new ArrayList<>();
		int top = 0;
		for (int bottom : edges.tailSet(0, false)) {
			int bandTop = top;
			List<int[]> covering = boxes.stream()
					.filter(box -> box[1] <= bandTop && box[3] >= bottom)
					.sorted((a, b) -> Integer.compare(a[0], b[0]))
					.toList();
			int x = 0;
			for (int[] box : covering) {
				int left = Math.clamp(box[0], 0, width);
				if (left > x) result.add(new int[] {x, top, left, bottom});
				x = Math.max(x, Math.clamp(box[2], 0, width));
			}
			if (x < width) result.add(new int[] {x, top, width, bottom});
			top = bottom;
		}
		return result;
	}
}
