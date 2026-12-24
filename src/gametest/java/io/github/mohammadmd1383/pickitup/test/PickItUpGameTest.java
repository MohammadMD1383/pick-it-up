package io.github.mohammadmd1383.pickitup.test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import io.github.mohammadmd1383.pickitup.Loot;
import io.github.mohammadmd1383.pickitup.PickItUp;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

public class PickItUpGameTest {
	private static final BlockPos MOB = new BlockPos(1, 2, 1);
	private static final BlockPos TARGET = new BlockPos(5, 2, 5);

	@GameTest
	public void picksUpSkeletonArrow(GameTestHelper helper) {
		Mob skeleton = mob(helper, EntityTypes.SKELETON);
		Arrow arrow = new Arrow(helper.getLevel(), skeleton, new ItemStack(Items.ARROW), null);
		expectPickup(helper, arrow, Items.ARROW);
	}

	@GameTest
	public void picksUpArrowOfDeadSkeleton(GameTestHelper helper) {
		Mob skeleton = mob(helper, EntityTypes.SKELETON);
		Arrow arrow = new Arrow(helper.getLevel(), skeleton, new ItemStack(Items.ARROW), null);
		skeleton.discard();
		expectPickup(helper, arrow, Items.ARROW);
	}

	@GameTest
	public void picksUpDrownedTridentWornAndDisarms(GameTestHelper helper) {
		Mob drowned = mob(helper, EntityTypes.DROWNED);
		drowned.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.TRIDENT));
		ThrownTrident trident = new ThrownTrident(helper.getLevel(), drowned, new ItemStack(Items.TRIDENT));
		ThrownTrident copy = new ThrownTrident(helper.getLevel(), drowned, new ItemStack(Items.TRIDENT));
		dropAt(helper, copy, new BlockPos(6, 3, 2));
		dropAt(helper, trident, TARGET.above());
		Player player = helper.makeMockPlayer(GameType.SURVIVAL);

		helper.succeedWhen(() -> {
			trident.playerTouch(player);
			ItemStack stack = find(player, Items.TRIDENT);
			check(helper, !stack.isEmpty(), "trident was not picked up");
			check(helper, stack.isDamaged(), "trident should be worn");
			check(helper, trident.isRemoved(), "thrown trident should be gone");
			check(helper, drowned.getMainHandItem().isEmpty(), "drowned should be disarmed");
			check(helper, copy.isRemoved(), "other copy should be gone");
		});
	}

	@GameTest
	public void ignoresArrowWithoutOwner(GameTestHelper helper) {
		Arrow arrow = new Arrow(EntityTypes.ARROW, helper.getLevel());
		expectNoPickup(helper, arrow, Items.ARROW);
	}

	@GameTest
	public void ignoresTridentOfOtherPlayer(GameTestHelper helper) {
		LivingEntity thrower = helper.makeMockPlayer(GameType.SURVIVAL);
		ThrownTrident trident = new ThrownTrident(helper.getLevel(), thrower, new ItemStack(Items.TRIDENT));
		check(helper, !Loot.isMobLaunched(trident), "player trident must not be marked");
		check(helper, !Loot.canPickUp(trident), "player trident must not be up for grabs");
		helper.succeed();
	}

	@GameTest
	public void strayArrowBecomesVanillaTippedArrow(GameTestHelper helper) {
		Mob stray = mob(helper, EntityTypes.STRAY);
		Arrow arrow = new Arrow(helper.getLevel(), stray, new ItemStack(Items.ARROW), null);
		arrow.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 600));
		ItemStack stack = Loot.itemFor(arrow, helper.getLevel());
		check(helper, stack.is(Items.TIPPED_ARROW), "expected a tipped arrow, got " + stack);
		check(helper, stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).is(Potions.SLOWNESS), "expected the slowness potion");
		check(helper, ItemStack.isSameItemSameComponents(stack, PotionContents.createItemStack(Items.TIPPED_ARROW, Potions.SLOWNESS)), "must stack with vanilla tipped arrows");
		helper.succeed();
	}

	@GameTest
	public void blazeFireballIsFireCharge(GameTestHelper helper) {
		Mob blaze = mob(helper, EntityTypes.BLAZE);
		SmallFireball fireball = new SmallFireball(helper.getLevel(), blaze, new Vec3(1, 0, 0));
		check(helper, Loot.isMobLaunched(fireball), "fireball should be marked as launched by a mob");
		check(helper, Loot.itemFor(fireball, helper.getLevel()).is(Items.FIRE_CHARGE), "expected a fire charge");
		helper.succeed();
	}

	/** Makes real mobs use their real ranged attack and checks what each projectile would give. */
	@GameTest
	public void realAttacksGiveTheRightItems(GameTestHelper helper) {
		Map<String, ItemStack> expected = new LinkedHashMap<>();
		expected.put("skeleton", new ItemStack(Items.ARROW));
		expected.put("stray", PotionContents.createItemStack(Items.TIPPED_ARROW, Potions.SLOWNESS));
		expected.put("bogged", PotionContents.createItemStack(Items.TIPPED_ARROW, Potions.POISON));
		expected.put("parched", PotionContents.createItemStack(Items.TIPPED_ARROW, Potions.WEAKNESS));
		expected.put("illusioner", new ItemStack(Items.ARROW));
		expected.put("drowned", new ItemStack(Items.TRIDENT));
		expected.put("witch", new ItemStack(Items.SPLASH_POTION));
		expected.put("snow_golem", new ItemStack(Items.SNOWBALL));
		expected.put("wither", ItemStack.EMPTY);
		expected.put("llama", ItemStack.EMPTY);

		ServerLevel level = helper.getLevel();
		Mob target = mob(helper, EntityTypes.VILLAGER);
		target.setPos(helper.absoluteVec(Vec3.atBottomCenterOf(TARGET)));
		List<String> problems = new ArrayList<>();

		expected.forEach((id, wanted) -> {
			Mob mob = (Mob) create(id, level);
			mob.setPos(helper.absoluteVec(Vec3.atBottomCenterOf(MOB)));

			if (id.equals("drowned")) {
				mob.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.TRIDENT));
			} else if (wanted.is(Items.ARROW) || wanted.is(Items.TIPPED_ARROW)) {
				mob.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BOW));
			}

			((RangedAttackMob) mob).performRangedAttack(target, 1);
			List<Projectile> shots = level.getEntitiesOfClass(Projectile.class, mob.getBoundingBox().inflate(12), shot -> shot.getOwner() == mob);

			if (shots.isEmpty()) {
				problems.add(id + " launched nothing");
			}

			for (Projectile shot : shots) {
				ItemStack actual = Loot.itemFor(shot, level);
				boolean matches = wanted.isEmpty() ? actual.isEmpty()
						: wanted.is(Items.TIPPED_ARROW) ? ItemStack.isSameItemSameComponents(actual, wanted)
						: actual.is(wanted.getItem());

				if (!matches || !Loot.isMobLaunched(shot)) {
					problems.add(id + " gave " + actual + " " + actual.getComponentsPatch() + ", marked: " + Loot.isMobLaunched(shot));
				}

				shot.discard();
			}
		});

		check(helper, problems.isEmpty(), String.join("; ", problems));
		helper.succeed();
	}

	@GameTest
	public void knockedBackProjectileIsNoLongerTheMobs(GameTestHelper helper) {
		Mob skeleton = mob(helper, EntityTypes.SKELETON);
		Arrow arrow = new Arrow(helper.getLevel(), skeleton, new ItemStack(Items.ARROW), null);
		check(helper, Loot.isMobLaunched(arrow), "should start out marked");
		arrow.setOwner(helper.makeMockPlayer(GameType.SURVIVAL));
		check(helper, !Loot.isMobLaunched(arrow), "should not be marked once a player owns it");
		helper.succeed();
	}

	private static Entity create(String id, ServerLevel level) {
		return BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace(id)).create(level, EntitySpawnReason.COMMAND);
	}

	/** Fabric API disconnects clients that lack an entry of a synced registry, so stay out of all of them. */
	@GameTest
	public void playersWithoutTheModCanJoin(GameTestHelper helper) {
		for (Registry<?> registry : BuiltInRegistries.REGISTRY) {
			for (Identifier id : registry.keySet()) {
				check(helper, !id.getNamespace().equals(PickItUp.MOD_ID), id + " is registered in " + registry.key());
			}
		}

		helper.succeed();
	}

	private static Mob mob(GameTestHelper helper, EntityType<? extends Mob> type) {
		for (int x = 0; x < 8; x++) {
			for (int z = 0; z < 8; z++) {
				helper.setBlock(x, 1, z, Blocks.STONE);
			}
		}

		return helper.spawnWithNoFreeWill(type, MOB);
	}

	private static void dropAt(GameTestHelper helper, Projectile projectile, BlockPos pos) {
		projectile.setPos(helper.absoluteVec(Vec3.atCenterOf(pos)));
		projectile.setDeltaMovement(0, -0.5, 0);
		helper.getLevel().addFreshEntity(projectile);
	}

	private static void expectPickup(GameTestHelper helper, AbstractArrow arrow, Item item) {
		dropAt(helper, arrow, TARGET);
		Player player = helper.makeMockPlayer(GameType.SURVIVAL);

		helper.succeedWhen(() -> {
			arrow.playerTouch(player);
			check(helper, !find(player, item).isEmpty(), "projectile was not picked up");
			check(helper, arrow.isRemoved(), "projectile should be gone");
		});
	}

	private static void expectNoPickup(GameTestHelper helper, AbstractArrow arrow, Item item) {
		helper.setBlock(TARGET.below(), Blocks.STONE);
		dropAt(helper, arrow, TARGET);
		Player player = helper.makeMockPlayer(GameType.SURVIVAL);

		helper.runAfterDelay(15, () -> {
			arrow.playerTouch(player);
			check(helper, find(player, item).isEmpty(), "projectile should have been left alone");
			check(helper, !arrow.isRemoved(), "projectile should still be there");
			helper.succeed();
		});
	}

	private static ItemStack find(Player player, Item item) {
		for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
			if (player.getInventory().getItem(slot).is(item)) {
				return player.getInventory().getItem(slot);
			}
		}

		return ItemStack.EMPTY;
	}

	private static void check(GameTestHelper helper, boolean condition, String message) {
		helper.assertTrue(condition, Component.literal(message));
	}
}
