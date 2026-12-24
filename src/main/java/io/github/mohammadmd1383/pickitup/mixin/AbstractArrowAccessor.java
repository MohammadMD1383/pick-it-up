package io.github.mohammadmd1383.pickitup.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;

@Mixin(AbstractArrow.class)
public interface AbstractArrowAccessor {
	@Invoker("getPickupItem")
	ItemStack pickitup$getPickupItem();
}
