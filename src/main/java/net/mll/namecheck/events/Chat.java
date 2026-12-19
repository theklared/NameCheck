package net.mll.namecheck.events;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.mll.namecheck.LookupActions;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static net.mll.namecheck.NameCheck.CONFIG;

public class Chat {
	private static final Pattern TOKEN = Pattern.compile("%p|%r|%\\*");
	private static volatile List<Pattern> patterns = List.of();

	private static Pattern compile(String template) {
		if (template.split("%p", -1).length != 2)
			throw new IllegalArgumentException("Activation messages needs exactly one player placeholder (%p): " + template);

		StringBuilder builder = new StringBuilder();
		Matcher matcher = TOKEN.matcher(template);
		int last = 0;
		while (matcher.find()) {
			String resolved = switch(matcher.group()) {
				case "%p" -> "(?<player>\\w{3,16})";
				case "%r" -> "(?:\\[[^\\]]{1,24}\\]\\s*)*";
				default -> ".*";
			};

			builder.append(Pattern.quote(template.substring(last, matcher.start())));
			builder.append(resolved);
			last = matcher.end();
		}

		builder.append(Pattern.quote(template.substring(last)));
		return Pattern.compile(builder.toString());
	}

	public static void updateActivationMessages(List<String> messages) {
		patterns = messages.stream().map(Chat::compile).toList();
	}

	private static Component decorate(Component original, String name) {
		MutableComponent tag1 = Component.literal(" [UUID]")
			.withStyle(style -> style
				.withColor(ChatFormatting.GOLD)
				.withClickEvent(new ClickEvent.RunCommand("/namecheck fetch_uuid " + name))
				.withHoverEvent(new HoverEvent.ShowText(Component.literal("Click to fetch UUID of " + name))));
		MutableComponent tag2 = Component.literal(" [HISTORY]")
			.withStyle(style -> style
				.withColor(ChatFormatting.GOLD)
				.withClickEvent(new ClickEvent.RunCommand("/namecheck fetch_history " + name))
				.withHoverEvent(new HoverEvent.ShowText(Component.literal("Click to fetch name history of " + name))));
		return original.copy().append(tag1).append(tag2);
	}

	public static Component registerChatReceivedEvent(Component component, boolean overlay) {
		if (overlay) // action bar
			return component;

		String message = component.getString();
		for (Pattern pattern : patterns) {
			Matcher matcher = pattern.matcher(message);
			if (!matcher.matches())
				continue;

			String name = matcher.group("player");
			switch (CONFIG.actionOnActivation()) {
				case NONE -> {}
				case UUID -> LookupActions.fetchUUID(name);
				case HISTORY -> LookupActions.fetchHistory(name);
			}

			if (!CONFIG.manualActivations())
				break;

			return decorate(component, name);
		}

		return component;
	}
}
