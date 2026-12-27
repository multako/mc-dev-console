package dev.devconsole;

import java.util.List;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Settings page. Changes apply and save as they are made. Uses only stock widgets. */
final class ConfigScreen extends Screen {
	private static final int ROW = 22;
	private static final int LABEL = 130;
	private static final int FIELD = 170;

	private final Screen parent;
	private int page;

	ConfigScreen(Screen parent) {
		super(Component.literal("Developer Console Settings"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		List<String> names = ConsoleConfig.names();
		int perPage = Math.max(1, (height - 70) / ROW);
		int pages = (names.size() + perPage - 1) / perPage;
		page = Math.min(page, pages - 1);
		int left = width / 2 - (LABEL + FIELD) / 2;

		label(title.getString() + "  (" + (page + 1) + "/" + pages + ")", width / 2 - 100, 10);
		int y = 30;
		for (String name : names.subList(page * perPage, Math.min(names.size(), (page + 1) * perPage))) {
			label(name, left, y + 5);
			if (ConsoleConfig.isToggle(name)) {
				addRenderableWidget(Button.builder(Component.literal(ConsoleConfig.value(name)), button -> {
					ConsoleConfig.set(name, Boolean.toString(!Boolean.parseBoolean(ConsoleConfig.value(name))));
					button.setMessage(Component.literal(ConsoleConfig.value(name)));
				}).bounds(left + LABEL, y, FIELD, 20).build());
			} else {
				EditBox box = new EditBox(font, left + LABEL, y, FIELD, 20, Component.literal(name));
				box.setMaxLength(256);
				box.setValue(ConsoleConfig.value(name));
				box.setResponder(value -> {
					boolean accepted = ConsoleConfig.set(name, value).startsWith(name);
					box.setTextColor(accepted ? 0xFFFFFFFF : 0xFFFF5555);
				});
				addRenderableWidget(box);
			}
			y += ROW;
		}

		int bottom = height - 28;
		button("< Prev", width / 2 - 154, bottom, () -> turn(-1, pages));
		button("Next >", width / 2 - 76, bottom, () -> turn(1, pages));
		button("Defaults", width / 2 + 2, bottom, () -> {
			ConsoleConfig.reset();
			rebuildWidgets();
		});
		button("Done", width / 2 + 80, bottom, this::onClose);
	}

	private void turn(int step, int pages) {
		page = Math.floorMod(page + step, pages);
		rebuildWidgets();
	}

	private void label(String text, int x, int y) {
		Component message = Component.literal(text);
		addRenderableWidget(new StringWidget(x, y, font.width(message), 9, message, font));
	}

	private void button(String text, int x, int y, Runnable action) {
		addRenderableWidget(Button.builder(Component.literal(text), b -> action.run()).bounds(x, y, 74, 20).build());
	}

	@Override
	public void onClose() {
		Screens.open(parent);
	}
}
