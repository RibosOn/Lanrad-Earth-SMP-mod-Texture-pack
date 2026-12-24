package com.earthsmp.continental;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ContinentalMod implements ModInitializer {
	public static final String MOD_ID = "continental-weapons";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
			ContinentalCommand.register(dispatcher)
		);

		ServerTickEvents.END_SERVER_TICK.register(ContinentalTickHandler::onEndTick);

		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
			ContinentalState.onPlayerDisconnect(handler.player)
		);

		ServerLifecycleEvents.SERVER_STOPPING.register(ContinentalState::onServerStopping);

		LOGGER.info("Continental Weapons & Armor loaded (7 weapons + 4 armor pieces).");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
