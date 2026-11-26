package net.mll.namecheck.util;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.mll.namecheck.NameCheck;

import java.util.List;
import java.util.stream.Collectors;

public class DisplayMethod {
	public static Component formatFromString(String output) {
		return Component.literal("- " + output); // TODO
	}

	public static Component formatFromList(List<String> names) {
		return Component.literal(
			names.stream()
				.map(n -> "- " + n)
				.collect(Collectors.joining("\n"))
		); // TODO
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
