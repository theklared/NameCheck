package net.mll.namecheck.display;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;

public class MessageBuilder {
	private final List<Component> lines = new ArrayList<>();

	public MessageBuilder line(String template, Function<Character, String> resolver) {
		if (template != null && !template.isEmpty())
			lines.add(Formatter.render(template, resolver));
		return this;
	}

	public <T> MessageBuilder each(String template, Collection<T> items, Function<T, Function<Character, String>> resolverFor) {
		if (template == null || template.isEmpty()) return this;
		for (T item : items) lines.add(Formatter.render(template, resolverFor.apply(item)));
		return this;
	}

	public Component build() {
		return ComponentUtils.formatList(lines, Component.literal("\n"), c -> c);
	}
}
