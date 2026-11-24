package net.mll.namecheck;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.api.ClientModInitializer;

import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;

import net.mll.namecheck.Config.NickDetectionConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NameCheck implements ClientModInitializer {
	public static final String MOD_ID = "namecheck";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static final NickDetectionConfig CONFIG = NickDetectionConfig.createAndLoad();

	@Override
	public void onInitializeClient() {
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, commandBuildContext) -> {
			dispatcher.register(
				ClientCommandManager.literal("namecheck")
					.then(ClientCommandManager.literal("fetch_uuid")
						.then(ClientCommandManager.argument("name", StringArgumentType.word())
						.suggests((context, builder) -> SharedSuggestionProvider.suggest(context.getSource().getOnlinePlayerNames(), builder))
						.executes(NameCheck::fetch_uuid)))

					.then(ClientCommandManager.literal("fetch_name")
						.then(ClientCommandManager.argument("uuid", StringArgumentType.word())
						.executes(NameCheck::fetch_name)))


					.then(ClientCommandManager.literal("fetch_history")
						.then(ClientCommandManager.argument("name", StringArgumentType.word())
						.suggests((context, builder) -> SharedSuggestionProvider.suggest(context.getSource().getOnlinePlayerNames(), builder))
						.executes(NameCheck::fetch_history)))
			);
		});
	}

	private static int fetch_uuid(CommandContext<FabricClientCommandSource> context) {
		String name = StringArgumentType.getString(context, "name");
		return Command.SINGLE_SUCCESS;
	}

	private static int fetch_name(CommandContext<FabricClientCommandSource> context) {
		String uuid = StringArgumentType.getString(context, "uuid");
		return Command.SINGLE_SUCCESS;
	}

	private static int fetch_history(CommandContext<FabricClientCommandSource> context) {
		String name = StringArgumentType.getString(context, "name");
		return Command.SINGLE_SUCCESS;
	}
}
