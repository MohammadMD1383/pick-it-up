package io.github.mohammadmd1383.pickitup;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import net.fabricmc.loader.api.FabricLoader;

/**
 * Settings of the server (or of the single player world's host), stored in {@code config/pickitup.json}.
 *
 * <p>These aren't game rules on purpose: Fabric API syncs the game rule registry, so adding one makes the server
 * turn away every player who doesn't have this mod.
 */
public final class ModConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve(PickItUp.MOD_ID + ".json");
	private static ModConfig current = new ModConfig();

	/** Arrows shot by mobs can be picked up. */
	public boolean pickUpArrows = true;
	/** Tridents thrown by mobs can be picked up. */
	public boolean pickUpTridents = true;
	/** Tridents taken from mobs have lost part of their durability. */
	public boolean wornTridents = true;
	/** Taking a mob's trident also takes it out of the mob's hand. */
	public boolean disarmThrowers = true;
	/** Mob projectiles can be caught mid-air. */
	public boolean catchProjectiles = true;

	public static ModConfig get() {
		return current;
	}

	/** Reads the file, creating it if needed. A broken file is reported and leaves the current settings in place. */
	static void load() {
		try {
			if (Files.notExists(FILE)) {
				Files.createDirectories(FILE.getParent());
				Files.writeString(FILE, GSON.toJson(new ModConfig()) + "\n");
			}

			try (Reader reader = Files.newBufferedReader(FILE)) {
				ModConfig loaded = GSON.fromJson(reader, ModConfig.class);

				// Null if the file is empty.
				if (loaded != null) {
					current = loaded;
				}
			}
		} catch (IOException | JsonParseException e) {
			PickItUp.LOGGER.error("Could not read {}, keeping the current settings", FILE, e);
		}
	}
}
