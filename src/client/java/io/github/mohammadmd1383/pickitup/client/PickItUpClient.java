package io.github.mohammadmd1383.pickitup.client;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.mohammadmd1383.pickitup.CatchPayload;

import net.minecraft.client.KeyMapping;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class PickItUpClient implements ClientModInitializer {
	public static final KeyMapping CATCH_KEY = KeyMappingHelper.registerKeyMapping(
			new KeyMapping("key.pickitup.catch", InputConstants.Type.KEYBOARD, InputConstants.KEY_R, KeyMapping.Category.GAMEPLAY));

	@Override
	public void onInitializeClient() {
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (CATCH_KEY.consumeClick()) {
				// Servers without the mod don't know the payload; the key simply does nothing there.
				if (client.player != null && ClientPlayNetworking.canSend(CatchPayload.TYPE)) {
					ClientPlayNetworking.send(CatchPayload.INSTANCE);
				}
			}
		});
	}
}
