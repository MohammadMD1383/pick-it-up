package io.github.mohammadmd1383.pickitup;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.ItemStack;

/** The advancements in {@code data/pickitup/advancement} have impossible triggers and are granted from here. */
final class ModAdvancements {
	private ModAdvancements() { }

	static void onPickedUp(Player player, AbstractArrow arrow) {
		if (player instanceof ServerPlayer serverPlayer) {
			award(serverPlayer, "root", "done");

			if (arrow instanceof ThrownTrident) {
				award(serverPlayer, "trident", "done");
			}
		}
	}

	static void onCaught(ServerPlayer player, ItemStack stack, boolean hot) {
		award(player, "root", "done");
		award(player, "catch", "done");

		if (hot) {
			award(player, "hot_potato", "done");
		}

		// The criteria of this one are item names. Items it doesn't list are ignored.
		award(player, "catch_them_all", BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath());
	}

	private static void award(ServerPlayer player, String name, String criterion) {
		AdvancementHolder advancement = player.level().getServer().getAdvancements().get(PickItUp.id(name));

		// Null if a data pack removed it.
		if (advancement != null) {
			player.getAdvancements().award(advancement, criterion);
		}
	}
}
