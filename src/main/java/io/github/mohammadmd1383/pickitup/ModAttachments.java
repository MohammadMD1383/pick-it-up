package io.github.mohammadmd1383.pickitup;

import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;

public final class ModAttachments {
	/**
	 * Marks a projectile as launched by a mob. Saved with the projectile, so it still counts after a restart
	 * or once the mob that fired it is gone.
	 */
	public static final AttachmentType<Boolean> MOB_LAUNCHED = AttachmentRegistry.createPersistent(PickItUp.id("mob_launched"), Codec.BOOL);

	/** Game time at which the player last started a catch. */
	public static final AttachmentType<Long> CATCH_STARTED = AttachmentRegistry.create(PickItUp.id("catch_started"));

	private ModAttachments() { }

	static void init() { }
}
