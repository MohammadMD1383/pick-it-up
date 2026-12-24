package io.github.mohammadmd1383.pickitup;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;

/** Walking over a landed projectile. */
public final class PickupHandler {
	private PickupHandler() { }

	public static boolean tryPickup(AbstractArrow arrow, Player player) {
		if (!Loot.canPickUp(arrow) || !player.getInventory().add(Loot.itemFor(arrow, (ServerLevel) arrow.level()))) {
			return false;
		}

		ModAdvancements.onPickedUp(player, arrow);
		Loot.onTaken(arrow, player, (ServerLevel) arrow.level());
		return true;
	}
}
