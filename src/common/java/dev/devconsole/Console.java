package dev.devconsole;

import java.util.ArrayList;
import java.util.List;

/** Console state and input handling. Everything here runs on the client thread. */
public final class Console {
	/** Keys the console cares about; each version maps its own key codes onto these. */
	public enum Key { GRAVE, ESCAPE, ENTER, TAB, UP, DOWN, PAGEUP, PAGEDOWN, LEFT, RIGHT, HOME, END, BACKSPACE, DELETE, V, C, OTHER }

	public static final Console INSTANCE = new Console();
	private static final int MAX_LOG = 200;
	private static final int MAX_HISTORY = 100;
	private static final int MAX_INPUT = 32500;

	private final StringBuilder input = new StringBuilder();
	private final List<String> history = new ArrayList<>();
	private final List<String> output = new ArrayList<>();
	private List<Completions.Entry> suggestions = List.of();
	private boolean open;
	private boolean swallowText;
	private boolean picking;
	private int cursor;
	private int selected;
	private int historyIndex = -1;
	private int logScroll;
	private int request;

	public boolean isOpen() { return open; }
	String input() { return input.toString(); }
	int cursor() { return cursor; }
	int selected() { return selected; }
	int logScroll() { return logScroll; }
	List<Completions.Entry> suggestions() { return suggestions; }
	List<String> output() { return output; }

	public void log(String text) {
		for (String line : text.split("\n")) output.add(line);
		while (output.size() > MAX_LOG) output.removeFirst();
		logScroll = 0;
	}

	void clearLog() {
		output.clear();
		logScroll = 0;
	}

	/** Returns true if the console consumed the key. Releases always pass through so no key sticks. */
	public boolean onKey(boolean release, boolean press, Key key, boolean shift, boolean ctrl, boolean toggleKey) {
		if (release) {
			if (toggleKey) swallowText = false;
			return false;
		}
		swallowText = false;

		if (!open) {
			if (!toggleKey || !press || !mayOpen(shift)) return false;
			open();
			return true;
		}

		// Shift+` types ~. A rebound letter key only closes an empty line, so it can still be typed.
		if (toggleKey && !shift && (key == Key.GRAVE || input.isEmpty())) {
			if (press) close();
			swallowText = true;
			return true;
		}

		switch (key) {
			case ESCAPE -> close();
			case ENTER -> {
				if (picking) accept(); else submit();
			}
			case TAB -> accept();
			case UP -> vertical(-1);
			case DOWN -> vertical(1);
			case PAGEUP -> logScroll = Math.min(logScroll + 5, Math.max(0, output.size() - 1));
			case PAGEDOWN -> logScroll = Math.max(0, logScroll - 5);
			case LEFT -> move(cursor == 0 ? 0 : input.offsetByCodePoints(cursor, -1));
			case RIGHT -> move(cursor == input.length() ? cursor : input.offsetByCodePoints(cursor, 1));
			case HOME -> move(0);
			case END -> move(input.length());
			case BACKSPACE -> {
				if (cursor > 0) delete(ctrl ? wordStart() : input.offsetByCodePoints(cursor, -1), cursor);
			}
			case DELETE -> {
				if (cursor < input.length()) delete(cursor, input.offsetByCodePoints(cursor, 1));
			}
			case V -> {
				if (ctrl) insert(Client.clipboard());
			}
			case C -> {
				if (ctrl) Client.copy(input.toString());
			}
			default -> { }
		}
		return true;
	}

	/** text is one typed character. */
	public boolean onChar(String text) {
		if (swallowText) return true;
		if (!open) return false;
		insert(text);
		return true;
	}

	/** Leave ~ to text fields, and leave the key alone while the player is rebinding controls. */
	private boolean mayOpen(boolean shift) {
		if (Client.isRebindingKey()) return false;
		return !shift || !Client.isTypingInScreen();
	}

	private void open() {
		open = true;
		swallowText = true; // the ` that opened the console must not be typed into it
		historyIndex = -1;
		Client.takeInput(); // stop walking and mining, free the mouse
		keepTextInput();
		refresh();
	}

	private void close() {
		open = false;
		picking = false;
		Client.returnInput(this);
	}

	/** Newer versions only deliver typed characters while something has asked for text input. */
	void keepTextInput() {
		if (open) TextInput.start(this);
	}

	private void insert(String text) {
		if (text == null) return;
		String clean = text.replaceAll("[\\p{Cntrl}§]", "");
		if (clean.isEmpty() || input.length() + clean.length() > MAX_INPUT) return;
		input.insert(cursor, clean);
		cursor += clean.length();
		historyIndex = -1;
		refresh();
	}

	private void delete(int from, int to) {
		input.delete(from, to);
		cursor = from;
		historyIndex = -1;
		refresh();
	}

	private void move(int to) {
		cursor = to;
		refresh();
	}

	private int wordStart() {
		int i = cursor;
		while (i > 0 && input.charAt(i - 1) == ' ') i--;
		while (i > 0 && input.charAt(i - 1) != ' ') i--;
		return i;
	}

	private void setInput(String text) {
		input.setLength(0);
		input.append(text);
		cursor = input.length();
		refresh();
	}

	/** Arrows walk history on an empty line or while already in history, otherwise the suggestion list. */
	private void vertical(int step) {
		if (historyIndex >= 0 || input.isEmpty() || suggestions.isEmpty()) {
			if (history.isEmpty()) return;
			int next = historyIndex < 0 ? (step < 0 ? history.size() - 1 : -1) : historyIndex + step;
			if (next < 0) {
				if (historyIndex < 0) return;
				next = 0;
			}
			boolean past = next >= history.size();
			historyIndex = past ? -1 : next;
			setInput(past ? "" : history.get(next));
		} else {
			// The first press of Down picks the top row.
			selected = picking ? Math.floorMod(selected + step, suggestions.size())
					: (step > 0 ? 0 : suggestions.size() - 1);
			picking = true;
		}
	}

	private void accept() {
		if (suggestions.isEmpty()) return;
		Completions.Entry entry = suggestions.get(selected);
		int start = Math.min(entry.start(), input.length());
		int end = Math.min(Math.max(entry.end(), start), input.length());
		input.replace(start, end, entry.text());
		cursor = start + entry.text().length();
		if (cursor == input.length()) {
			input.append(' ');
			cursor++;
		}
		historyIndex = -1;
		refresh();
	}

	private void refresh() {
		suggestions = List.of();
		selected = 0;
		picking = false;
		int ticket = ++request;
		if (historyIndex >= 0) return;
		Completions.find(input.toString(), cursor).thenAccept(found -> Client.execute(() -> {
			if (ticket != request) return; // the line changed while the server was answering
			suggestions = found;
			selected = 0;
		}));
	}

	private void submit() {
		String line = input.toString().strip();
		if (line.isEmpty()) return;
		if (history.isEmpty() || !history.getLast().equals(line)) history.add(line);
		if (history.size() > MAX_HISTORY) history.removeFirst();
		historyIndex = -1;
		setInput("");
		log("> " + line);

		if (ConsoleCommands.run(this, line)) return;

		if (!Client.connected()) {
			log("Join a world or server to run game commands. Type 'con help' for console commands.");
		} else if (line.startsWith("/")) {
			Client.command(line.substring(1));
		} else if (ConsoleConfig.get().plainTextIsChat) {
			Client.chat(line);
		} else {
			Client.command(line);
		}
	}
}
