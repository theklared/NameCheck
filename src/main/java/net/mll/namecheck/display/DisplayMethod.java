package net.mll.namecheck.display;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.mll.namecheck.NameCheck;

public class DisplayMethod {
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
