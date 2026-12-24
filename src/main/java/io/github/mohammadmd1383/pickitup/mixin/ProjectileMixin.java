package io.github.mohammadmd1383.pickitup.mixin;

import io.github.mohammadmd1383.pickitup.ModAttachments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.Projectile;

@Mixin(Projectile.class)
public class ProjectileMixin {
	@Inject(method = "setOwner(Lnet/minecraft/world/entity/Entity;)V", at = @At("TAIL"))
	private void pickitup$rememberMobOwner(Entity owner, CallbackInfo ci) {
		Projectile self = (Projectile) (Object) this;

		if (owner == null || self.level().isClientSide()) {
			return;
		}

		// A projectile that a player knocked back belongs to that player from then on.
		if (owner instanceof Mob) {
			self.setAttached(ModAttachments.MOB_LAUNCHED, true);
		} else {
			self.removeAttached(ModAttachments.MOB_LAUNCHED);
		}
	}
}
