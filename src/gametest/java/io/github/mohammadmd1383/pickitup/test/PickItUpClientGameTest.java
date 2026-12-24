package io.github.mohammadmd1383.pickitup.test;

import io.github.mohammadmd1383.pickitup.client.PickItUpClient;
import org.spongepowered.asm.mixin.MixinEnvironment;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/** Presses the real key in a real client and checks that the arrow ends up in the inventory, not in the player. */
@SuppressWarnings("UnstableApiUsage")
public class PickItUpClientGameTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
			singleplayer.getConnection().waitForChunksRender();
			MixinEnvironment.getCurrentEnvironment().audit();
			singleplayer.getServer().runCommand("gamemode survival @a");
			singleplayer.getServer().runCommand("time set day");
			singleplayer.getServer().runCommand("tp @a ~ ~ ~ 0 0");
			context.waitTicks(10);

			context.getInput().pressKey(PickItUpClient.CATCH_KEY);
			singleplayer.getConnection().waitForServerboundPackets();

			float healthBefore = singleplayer.getServer().computeOnServer(_ -> {
				ServerPlayer player = singleplayer.getConnection().getServerPlayer();
				ServerLevel level = singleplayer.getConnection().getServerLevel();
				Skeleton skeleton = new Skeleton(EntityTypes.SKELETON, level);
				Arrow arrow = new Arrow(level, skeleton, new ItemStack(Items.ARROW), null);
				Vec3 look = player.getLookAngle();
				arrow.setPos(player.getEyePosition().add(look.scale(6)));
				arrow.setDeltaMovement(look.scale(-1.6));
				level.addFreshEntity(arrow);
				return player.getHealth();
			});

			context.waitTicks(10);
			singleplayer.getConnection().waitForClientboundPackets();
			context.takeScreenshot("caught-arrow");

			singleplayer.getServer().runOnServer(_ -> {
				ServerPlayer player = singleplayer.getConnection().getServerPlayer();

				if (!player.getInventory().contains(stack -> stack.is(Items.ARROW))) {
					throw new AssertionError("The arrow was not caught");
				}

				if (player.getHealth() < healthBefore) {
					throw new AssertionError("The arrow still hurt the player");
				}
			});
		}
	}
}
