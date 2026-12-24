package io.github.mohammadmd1383.pickitup;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;

public final class ModTags {
	/** Projectiles that can never be picked up from the ground through this mod. */
	public static final TagKey<EntityType<?>> CANNOT_PICK_UP = TagKey.create(Registries.ENTITY_TYPE, PickItUp.id("cannot_pick_up"));
	/** Projectiles that can never be caught mid-air. */
	public static final TagKey<EntityType<?>> CANNOT_CATCH = TagKey.create(Registries.ENTITY_TYPE, PickItUp.id("cannot_catch"));

	private ModTags() { }
}
