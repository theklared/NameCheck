package net.mll.nick_detection;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import net.mll.nick_detection.Config.ConfigModel;
import net.mll.nick_detection.Config.NickDetectionConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NickDetection implements ClientModInitializer {
	public static final String MOD_ID = "nick_detection";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static final NickDetectionConfig CONFIG = NickDetectionConfig.createAndLoad();

	@Override
	public void onInitializeClient() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			dispatcher.register(Commands.literal("test_command").executes(context -> {
				context.getSource().sendSuccess(() -> Component.literal("Called /test_command."), false);
				return 1;
			}));
		});
	}
}
