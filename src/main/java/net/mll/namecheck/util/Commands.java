package net.mll.namecheck.util;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.SharedSuggestionProvider;

import static net.mll.namecheck.NameCheck.*;

public class Commands {
	public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher, CommandBuildContext commandBuildContext) {
		dispatcher.register(
			ClientCommandManager.literal("namecheck")
				.then(ClientCommandManager.literal("fetch_uuid")
					.then(ClientCommandManager.argument("name", StringArgumentType.word())
						.suggests((context, builder) -> SharedSuggestionProvider.suggest(context.getSource().getOnlinePlayerNames(), builder))
						.executes(Commands::fetchUUIDCommand)))

				.then(ClientCommandManager.literal("fetch_name")
					.then(ClientCommandManager.argument("uuid", StringArgumentType.word())
						.executes(Commands::fetchNameCommand)))

				.then(ClientCommandManager.literal("fetch_history")
					.then(ClientCommandManager.argument("name_or_uuid", StringArgumentType.word())
						.suggests((context, builder) -> SharedSuggestionProvider.suggest(context.getSource().getOnlinePlayerNames(), builder))
						.executes(Commands::fetchHistoryCommand)))
		);
	}

	private static int fetchUUIDCommand(CommandContext<FabricClientCommandSource> context) {
		String name = StringArgumentType.getString(context, "name");
		return fetchUUID(name);
	}

	private static int fetchNameCommand(CommandContext<FabricClientCommandSource> context) {
		String uuid = StringArgumentType.getString(context, "uuid");
		return fetchName(uuid);
	}

	private static int fetchHistoryCommand(CommandContext<FabricClientCommandSource> context) {
		String identifier = StringArgumentType.getString(context, "name_or_uuid");
		return fetchHistory(identifier);
	}
}
