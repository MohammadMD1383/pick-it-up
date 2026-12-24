package io.github.mohammadmd1383.pickitup.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.mohammadmd1383.pickitup.Loot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.world.entity.projectile.arrow.ThrownTrident;

@Mixin(ThrownTrident.class)
public class ThrownTridentMixin {
	/** Vanilla ignores players who touch a trident they didn't throw. */
	@ModifyExpressionValue(
			method = "playerTouch",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/projectile/arrow/ThrownTrident;ownedBy(Lnet/minecraft/world/entity/Entity;)Z")
	)
	private boolean pickitup$allowMobTridents(boolean owned) {
		return owned || Loot.canPickUp((ThrownTrident) (Object) this);
	}
}
