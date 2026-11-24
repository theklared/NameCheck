package net.mll.namecheck;

import net.fabricmc.api.ClientModInitializer;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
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
		
	}
}
