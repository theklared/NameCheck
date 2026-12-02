package net.mll.namecheck.util;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.Tuple;
import net.mll.namecheck.NameCheck;
import net.mll.namecheck.service.APIResult;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class DisplayMethod {
	private static final Map<Character, Function<APIResult, String>> PLACEHOLDERS = Map.of(
		'n', APIResult::name,
		'u', APIResult::uuid,
		't', APIResult::timestamp
	);

	private static void flush(MutableComponent output, StringBuilder builder, Style style) {
		if (builder.isEmpty())
			return;

		output.append(Component.literal(builder.toString()).withStyle(style));
		builder.setLength(0);
	}

	private static Style applyFormat(Style style, ChatFormatting format) {
		if (format == ChatFormatting.RESET)
			return Style.EMPTY;
		else if (format.isColor())
			return Style.EMPTY.withColor(format);
		return style.applyFormat(format);
	}

	// TODO: move into library in the future maybe
	public static Component formatFromString(APIResult output) {
		MutableComponent result = Component.empty();
		StringBuilder builder = new StringBuilder();
		Style style = Style.EMPTY;
		String outputFormat = NameCheck.CONFIG.outputConfigs.outputFormat();

		for (int i = 0; i < outputFormat.length(); i++) {
			char c = outputFormat.charAt(i);

			// #never-nester
			char next = i + 1 < outputFormat.length() ?  outputFormat.charAt(i + 1) : ' ';
			ChatFormatting format = ChatFormatting.getByCode(next);

			if (c == '&' && format != null) {
				flush(result, builder, style);
				style = applyFormat(style, format);
				i++;
				continue;
			}

			Function<APIResult, String> resolver = c == '%' ? PLACEHOLDERS.get(next) : null;
			if (resolver != null) {
				builder.append(resolver.apply(output));
				i++;
				continue;
			}

			builder.append(c);
		}

		flush(result, builder, style);
		return result;
	}

	public static Component formatFromList(List<APIResult> output) {
		return ComponentUtils.formatList(
			output,
			Component.literal("\n"),
			DisplayMethod::formatFromString
		);
	}

	public static void displayOutput(Component message) {
		switch (NameCheck.CONFIG.outputConfigs.outputType()) {
			case CHAT:
				sendChatClient(message);
				break;
			case HUD:
				break; // TODO
			case NONE:
				NameCheck.LOGGER.info(message.getString());
				break;
		}
	}

	private static void sendChatClient(Component message) {
		Minecraft instance =  Minecraft.getInstance();
		instance.execute(() -> {
			if (instance.player == null)
				return;

			instance.player.displayClientMessage(message, false);
		});
	}
}
