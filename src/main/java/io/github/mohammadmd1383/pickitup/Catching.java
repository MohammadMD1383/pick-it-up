package io.github.mohammadmd1383.pickitup;

import java.util.Comparator;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.hurtingprojectile.Fireball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * Snatching projectiles out of the air. Pressing the key opens a short window during which the first incoming
 * projectile in front of the player ends up in their inventory instead of their face.
 */
public final class Catching {
	/** How long a catch attempt stays open. Long enough to forgive some latency, short enough to need timing. */
	public static final int WINDOW_TICKS = 8;
	/** Time from the start of one attempt to the next, so mashing the key doesn't make a player untouchable. */
	public static final int COOLDOWN_TICKS = 25;
	private static final double REACH = 3;
	/** Cosine of the half angle of the cone in front of the player. */
	private static final double MIN_LOOK_DOT = 0.5;
	private static final float BURN_SECONDS = 2;

	private Catching() { }

	public static void start(ServerPlayer player) {
		ServerLevel level = player.level();
		long now = level.getGameTime();
		Long started = player.getAttached(ModAttachments.CATCH_STARTED);

		// `now < started` happens when the time is moved back; don't lock the player out.
		if (started != null && now >= started && now - started < COOLDOWN_TICKS) {
			return;
		}

		InteractionHand hand = freeHand(player);

		if (hand == null || !player.isAlive() || player.isSpectator() || !level.getGameRules().get(ModGameRules.CATCH_PROJECTILES)) {
			return;
		}

		player.setAttached(ModAttachments.CATCH_STARTED, now);
		player.swing(hand, player.getItemInHand(hand).getAttackAnimation(), true);
		tick(player);
	}

	public static void tick(ServerPlayer player) {
		Long started = player.getAttached(ModAttachments.CATCH_STARTED);

		if (started == null) {
			return;
		}

		ServerLevel level = player.level();
		long elapsed = level.getGameTime() - started;

		if (elapsed < 0 || elapsed >= COOLDOWN_TICKS) {
			player.removeAttached(ModAttachments.CATCH_STARTED);
			return;
		}

		if (elapsed > WINDOW_TICKS || !player.isAlive() || freeHand(player) == null) {
			return;
		}

		// Fast projectiles are looked for further away, so they can't skip from out of reach to a hit in one tick.
		level.getEntitiesOfClass(Projectile.class, player.getBoundingBox().inflate(REACH + 4), projectile -> isCatchable(projectile, player)).stream()
				.min(Comparator.comparingDouble(player::distanceToSqr))
				.ifPresent(projectile -> take(projectile, player, level));
	}

	private static InteractionHand freeHand(ServerPlayer player) {
		for (InteractionHand hand : InteractionHand.values()) {
			if (player.getItemInHand(hand).isEmpty()) {
				return hand;
			}
		}

		return null;
	}

	private static boolean isCatchable(Projectile projectile, ServerPlayer player) {
		if (!projectile.isAlive() || !Loot.isMobLaunched(projectile) || projectile.is(ModTags.CANNOT_CATCH)) {
			return false;
		}

		Vec3 velocity = projectile.getDeltaMovement();
		Vec3 toProjectile = projectile.position().subtract(player.getEyePosition());
		double reach = REACH + Math.min(velocity.length(), 4);

		return toProjectile.lengthSqr() <= reach * reach
				// Moving towards the player. This also rules out arrows that are stuck in a block.
				&& velocity.dot(toProjectile) < -1.0E-4
				&& player.getLookAngle().dot(toProjectile.normalize()) >= MIN_LOOK_DOT
				&& player.hasLineOfSight(projectile);
	}

	private static void take(Projectile projectile, ServerPlayer player, ServerLevel level) {
		ItemStack stack = Loot.itemFor(projectile, level);

		if (stack.isEmpty()) {
			return;
		}

		// One projectile per attempt: move the start back so that only the cooldown is left.
		player.setAttached(ModAttachments.CATCH_STARTED, level.getGameTime() - WINDOW_TICKS - 1);

		boolean hot = projectile instanceof Fireball || projectile.isOnFire();
		Vec3 pos = projectile.position();
		ModAdvancements.onCaught(player, stack, hot);
		Loot.onTaken(projectile, player, level);
		projectile.discard();

		if (!player.getInventory().add(stack)) {
			player.drop(stack, false, Prediction.SERVER_ONLY);
		}

		if (hot && !player.fireImmune() && !player.hasEffect(MobEffects.FIRE_RESISTANCE)) {
			player.igniteForSeconds(BURN_SECONDS);
		}

		level.sendParticles(ParticleTypes.CRIT, pos.x, pos.y, pos.z, 8, 0.1, 0.1, 0.1, 0.2);
		level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.7F, 1.6F);
		level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.6F, 1.2F);
	}
}
