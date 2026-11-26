package net.mll.namecheck;

import com.mojang.brigadier.Command;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.network.chat.Component;
import net.mll.namecheck.config.NickDetectionConfig;
import net.mll.namecheck.service.Crafty;
import net.mll.namecheck.service.Laby;
import net.mll.namecheck.service.Service;
import net.mll.namecheck.util.Commands;
import net.mll.namecheck.util.DisplayMethod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

public class NameCheck implements ClientModInitializer {
	public static final String MOD_ID = "namecheck";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static final NickDetectionConfig CONFIG = NickDetectionConfig.createAndLoad();

	@Override
	public void onInitializeClient() {
		ClientCommandRegistrationCallback.EVENT.register(Commands::register);
	}

	private static Service getService() {
		return switch(CONFIG.nestedAPIConfigs.apiService()) {
			case AUTO, LABY -> new Laby();
			case CRAFTY -> new Crafty();
		};
	}

	private static <T> int run(CompletableFuture<T> future, Function<T, Component> formatter) {
		future.thenAccept(result -> DisplayMethod.displayOutput(formatter.apply(result)))
			.exceptionally(t -> {
				DisplayMethod.displayOutput(Component.literal("Lookup failed: " + t.getMessage()));
				return null;
			});

		return Command.SINGLE_SUCCESS;
	}

	public static int fetchUUID(String name) {
		Service service = getService();
		return run(service.fetchUUID(name), DisplayMethod::formatFromString);
	}

	public static int fetchName(String uuid) {
		Service service = getService();
		return run(service.fetchName(uuid), DisplayMethod::formatFromString);
	}

	public static int fetchHistory(String identifier) {
		Service service = getService();
		return run(service.fetchHistory(identifier), DisplayMethod::formatFromList);
	}
}
