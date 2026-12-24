package io.github.mohammadmd1383.pickitup;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import io.github.mohammadmd1383.pickitup.mixin.AbstractArrowAccessor;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.AbstractWindCharge;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;

/** Works out which item a mob's projectile turns into, and what taking it costs the mob. */
public final class Loot {
	private static final double DISARM_RANGE = 64;

	private Loot() { }

	public static boolean isMobLaunched(Projectile projectile) {
		return projectile.getAttachedOrElse(ModAttachments.MOB_LAUNCHED, false);
	}

	/** Whether this mod should let players collect the given landed arrow or trident, which vanilla would refuse. */
	public static boolean canPickUp(AbstractArrow arrow) {
		return arrow.level() instanceof ServerLevel level
				&& isMobLaunched(arrow)
				&& !arrow.is(ModTags.CANNOT_PICK_UP)
				&& level.getGameRules().get(arrow instanceof ThrownTrident ? ModGameRules.PICK_UP_TRIDENTS : ModGameRules.PICK_UP_ARROWS);
	}

	/** The item for a projectile, or an empty stack if it isn't something a player could hold. */
	public static ItemStack itemFor(Projectile projectile, ServerLevel level) {
		return switch (projectile) {
			case ThrownTrident trident -> trident(((AbstractArrowAccessor) trident).pickitup$getPickupItem(), level);
			case AbstractArrow arrow -> arrow(((AbstractArrowAccessor) arrow).pickitup$getPickupItem());
			case AbstractWindCharge _ -> new ItemStack(Items.WIND_CHARGE);
			case ItemSupplier supplier -> supplier.getItem().copyWithCount(1);
			default -> ItemStack.EMPTY;
		};
	}

	/** Mobs throw factory-new tridents forever. One that was used as a weapon should look like it. */
	private static ItemStack trident(ItemStack stack, ServerLevel level) {
		if (level.getGameRules().get(ModGameRules.WORN_TRIDENTS) && stack.isDamageableItem() && !stack.isDamaged()) {
			RandomSource random = level.getRandom();
			// Between 25% and 75% of the durability is gone.
			stack.setDamageValue((int) (stack.getMaxDamage() * (0.25F + random.nextFloat() * 0.5F)));
		}

		return stack;
	}

	/**
	 * Strays, bogged and parched add their effect to a plain arrow, which would leave the player with an odd
	 * "Arrow" that stacks with nothing. Turn it into the matching vanilla tipped arrow.
	 */
	private static ItemStack arrow(ItemStack stack) {
		PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);

		if (!stack.is(Items.ARROW) || contents == null || !contents.hasEffects()) {
			return stack;
		}

		ItemStack tipped = new ItemStack(Items.TIPPED_ARROW, stack.getCount());
		tipped.set(DataComponents.POTION_CONTENTS, matchingPotion(contents).map(PotionContents::new).orElse(contents));
		return tipped;
	}

	private static Optional<Holder<Potion>> matchingPotion(PotionContents contents) {
		if (contents.potion().isPresent()) {
			return contents.potion();
		}

		List<MobEffectInstance> effects = contents.customEffects();

		if (effects.size() != 1) {
			return Optional.empty();
		}

		return BuiltInRegistries.POTION.listElements()
				.filter(potion -> potion.value().getEffects().size() == 1
						&& potion.value().getEffects().getFirst().is(effects.getFirst().getEffect()))
				.<Holder<Potion>>map(potion -> potion)
				.findFirst();
	}

	/** Runs after a player took a projectile, whether from the ground or out of the air. */
	public static void onTaken(Projectile projectile, Player player, ServerLevel level) {
		if (projectile instanceof ThrownTrident && projectile.getOwner() instanceof LivingEntity owner && !(owner instanceof Player)
				&& level.getGameRules().get(ModGameRules.DISARM_THROWERS)) {
			disarm(owner, projectile, level);
		}
	}

	/** The mob only ever had one trident: empty its hand and remove any copies of it still lying around. */
	private static void disarm(LivingEntity owner, Projectile taken, ServerLevel level) {
		for (InteractionHand hand : InteractionHand.values()) {
			if (owner.getItemInHand(hand).is(Items.TRIDENT)) {
				owner.setItemInHand(hand, ItemStack.EMPTY);
			}
		}

		UUID ownerId = owner.getUUID();

		for (ThrownTrident copy : level.getEntitiesOfClass(ThrownTrident.class, owner.getBoundingBox().inflate(DISARM_RANGE), other -> other != taken)) {
			Entity copyOwner = copy.getOwner();

			if (copyOwner != null && copyOwner.getUUID().equals(ownerId)) {
				copy.discard();
			}
		}
	}
}
