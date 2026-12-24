package io.github.mohammadmd1383.pickitup;

import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;

import net.fabricmc.fabric.api.gamerule.v1.GameRuleBuilder;

public final class ModGameRules {
	public static final GameRule<Boolean> PICK_UP_ARROWS = register("pick_up_arrows");
	public static final GameRule<Boolean> PICK_UP_TRIDENTS = register("pick_up_tridents");
	public static final GameRule<Boolean> WORN_TRIDENTS = register("worn_tridents");
	public static final GameRule<Boolean> DISARM_THROWERS = register("disarm_throwers");
	public static final GameRule<Boolean> CATCH_PROJECTILES = register("catch_projectiles");

	private ModGameRules() { }

	private static GameRule<Boolean> register(String name) {
		return GameRuleBuilder.forBoolean(true).category(GameRuleCategory.PLAYER).buildAndRegister(PickItUp.id(name));
	}

	static void init() { }
}
