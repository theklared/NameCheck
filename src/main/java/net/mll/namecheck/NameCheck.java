package net.mll.namecheck;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.mll.namecheck.cache.NameCache;
import net.mll.namecheck.NameCheckConfig;
import net.mll.namecheck.display.Resolvers;
import net.mll.namecheck.events.Chat;
import net.mll.namecheck.service.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NameCheck implements ClientModInitializer {
	public static final String MOD_ID = "namecheck";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static final NameCheckConfig CONFIG = NameCheckConfig.createAndLoad();
	public static final NameCache CACHE = new NameCache();

	@Override
	public void onInitializeClient() {
		ClientCommandRegistrationCallback.EVENT.register(Commands::register);
		ClientReceiveMessageEvents.MODIFY_GAME.register(Chat::registerChatReceivedEvent);
		CONFIG.outputConfigs.subscribeToTimeFormat(Resolvers::updateTimeFormat);

		CONFIG.subscribeToActivationMessages(Chat::updateActivationMessages);
		Chat.updateActivationMessages(CONFIG.activationMessages()); // I don't think the subscription fires on load
	}

	public static Service getService() {
		return CONFIG.nestedAPIConfigs.apiService().getService();
	}
}
