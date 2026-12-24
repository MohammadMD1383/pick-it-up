package io.github.mohammadmd1383.pickitup;

import net.minecraft.resources.Identifier;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public class PickItUp implements ModInitializer {
	public static final String MOD_ID = "pickitup";

	@Override
	public void onInitialize() {
		ModGameRules.init();
		ModAttachments.init();

		PayloadTypeRegistry.serverboundPlay().register(CatchPayload.TYPE, CatchPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(CatchPayload.TYPE, (payload, context) -> Catching.start(context.player()));
		ServerTickEvents.END_LEVEL_TICK.register(level -> level.players().forEach(Catching::tick));
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
