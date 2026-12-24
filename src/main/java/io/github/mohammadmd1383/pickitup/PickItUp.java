package io.github.mohammadmd1383.pickitup;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.resources.Identifier;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public class PickItUp implements ModInitializer {
	public static final String MOD_ID = "pickitup";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModConfig.load();
		ModAttachments.init();

		PayloadTypeRegistry.serverboundPlay().register(CatchPayload.TYPE, CatchPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(CatchPayload.TYPE, (payload, context) -> Catching.start(context.player()));
		// So that settings can be changed on a running server with /reload.
		ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resourceManager, success) -> ModConfig.load());
		ServerTickEvents.END_LEVEL_TICK.register(level -> level.players().forEach(Catching::tick));
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
