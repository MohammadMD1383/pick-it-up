package io.github.mohammadmd1383.pickitup.mixin;

import io.github.mohammadmd1383.pickitup.PickupHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;

@Mixin(AbstractArrow.class)
public class AbstractArrowMixin {
	@Shadow
	public AbstractArrow.Pickup pickup;

	@Inject(method = "tryPickup", at = @At("HEAD"), cancellable = true)
	private void pickitup$allowMobArrows(Player player, CallbackInfoReturnable<Boolean> cir) {
		// Anything other than DISALLOWED already has a vanilla rule, so leave it alone.
		if (this.pickup == AbstractArrow.Pickup.DISALLOWED && PickupHandler.tryPickup((AbstractArrow) (Object) this, player)) {
			cir.setReturnValue(true);
		}
	}
}
