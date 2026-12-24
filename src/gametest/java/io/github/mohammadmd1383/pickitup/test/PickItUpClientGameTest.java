package io.github.mohammadmd1383.pickitup.test;

import io.github.mohammadmd1383.pickitup.ModConfig;
import io.github.mohammadmd1383.pickitup.PickItUp;
import io.github.mohammadmd1383.pickitup.client.PickItUpClient;
import org.spongepowered.asm.mixin.MixinEnvironment;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/** Presses the real key in a real client while projectiles fly at the player. */
@SuppressWarnings("UnstableApiUsage")
public class PickItUpClientGameTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext game = context.worldBuilder().create()) {
			game.getConnection().waitForChunksRender();
			MixinEnvironment.getCurrentEnvironment().audit();
			game.getServer().runCommand("gamemode survival @a");
			game.getServer().runCommand("time set day");
			game.getServer().runCommand("tp @a ~ ~ ~ 0 0");
			context.waitTicks(10);

			expectCaught(context, game, "arrow", "arrow", true);
			context.takeScreenshot("caught-arrow");
			expectCaught(context, game, "trident", "trident", true);
			expectCaught(context, game, "snowball", "snowball", true);
			expectCaught(context, game, "ice_ball", "ice_ball", true);
			expectCaught(context, game, "splash_potion", "splash_potion", true);
			expectCaught(context, game, "breeze_wind_charge", "wind_charge", true);
			expectCaught(context, game, "small_fireball", "fire_charge", true);
			expectCaught(context, game, "fireball", "fire_charge", true);

			game.getServer().runOnServer(server -> {
				ServerPlayer player = game.getConnection().getServerPlayer();

				for (String name : new String[] {"root", "catch", "hot_potato", "catch_them_all"}) {
					if (!player.getAdvancements().getOrStartProgress(server.getAdvancements().get(PickItUp.id(name))).isDone()) {
						throw new AssertionError("Advancement not granted: " + name);
					}
				}
			});
			context.takeScreenshot("advancements");

			// Looking the other way.
			game.getServer().runCommand("tp @a ~ ~ ~ 180 0");
			context.waitTicks(5);
			shoot(context, game, "arrow", -1, false);
			expectItem(game, "arrow", false, "caught behind the back");
			game.getServer().runCommand("tp @a ~ ~ ~ 0 0");

			// Both hands full.
			shoot(context, game, "arrow", 1, true);
			expectItem(game, "arrow", false, "caught without a free hand");

			// Switched off.
			game.getServer().runOnServer(_ -> ModConfig.get().catchProjectiles = false);
			shoot(context, game, "arrow", 1, false);
			expectItem(game, "arrow", false, "caught although it is switched off");
		}
	}

	private static void expectCaught(ClientGameTestContext context, TestSingleplayerContext game, String projectile, String item, boolean expected) {
		shoot(context, game, projectile, 1, false);
		expectItem(game, item, expected, projectile);
	}

	private static void expectItem(TestSingleplayerContext game, String item, boolean expected, String what) {
		game.getServer().runOnServer(_ -> {
			ServerPlayer player = game.getConnection().getServerPlayer();
			boolean found = player.getInventory().contains(stack -> stack.is(BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace(item))));

			if (found != expected) {
				throw new AssertionError("%s: expected %s in inventory: %s, health %s".formatted(what, item, expected, player.getHealth()));
			}

			if (expected && player.getHealth() < player.getMaxHealth() - 1) {
				throw new AssertionError("%s still hurt the player: %s".formatted(what, player.getHealth()));
			}
		});
	}

	/** Presses the key, then sends a projectile at the player from the front (1) or from behind (-1). */
	private static void shoot(ClientGameTestContext context, TestSingleplayerContext game, String id, int side, boolean fullHands) {
		// Let the cooldown of the previous attempt run out.
		context.waitTicks(30);
		game.getServer().runOnServer(_ -> {
			ServerPlayer player = game.getConnection().getServerPlayer();
			player.getInventory().clearContent();
			player.clearFire();
			player.setHealth(player.getMaxHealth());

			if (fullHands) {
				player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK));
				player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.STICK));
			}
		});
		context.getInput().pressKey(PickItUpClient.CATCH_KEY);
		game.getConnection().waitForServerboundPackets();
		game.getServer().runOnServer(_ -> {
			ServerPlayer player = game.getConnection().getServerPlayer();
			ServerLevel level = game.getConnection().getServerLevel();
			Projectile projectile = (Projectile) BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace(id)).create(level, EntitySpawnReason.COMMAND);
			Vec3 direction = player.getLookAngle().scale(side);
			projectile.setOwner(new Skeleton(EntityTypes.SKELETON, level));
			projectile.setPos(player.getEyePosition().add(direction.scale(6)));
			projectile.setDeltaMovement(direction.scale(-1.6));
			level.addFreshEntity(projectile);
		});
		context.waitTicks(10);
		game.getConnection().waitForClientboundPackets();
	}
}
