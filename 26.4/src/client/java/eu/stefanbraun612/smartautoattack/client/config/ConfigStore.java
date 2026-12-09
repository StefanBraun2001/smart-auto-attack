package eu.stefanbraun612.smartautoattack.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;

/**
 * Plain Gson load/save for config/smartautoattack.json, so the mod never needs Cloth
 * Config just to read its settings. Cloth Config (when installed) only supplies the screen.
 */
public final class ConfigStore {
	private static final Logger LOGGER = LoggerFactory.getLogger("smartautoattack");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private static SmartAutoAttackConfig config = new SmartAutoAttackConfig();

	private ConfigStore() {
	}

	private static Path path() {
		return FabricLoader.getInstance().getConfigDir().resolve("smartautoattack.json");
	}

	public static SmartAutoAttackConfig get() {
		return config;
	}

	public static void load() {
		Path file = path();
		if (!Files.exists(file)) {
			config = new SmartAutoAttackConfig();
			save();
			return;
		}
		try {
			SmartAutoAttackConfig loaded = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), SmartAutoAttackConfig.class);
			config = loaded != null ? loaded : new SmartAutoAttackConfig();
			sanitize(config);
			// Rewrite so fields added in newer versions show up in the file for hand-editing.
			save();
		} catch (Exception e) {
			LOGGER.warn("Could not read {} - using defaults. The broken file is kept as .broken until the next save overwrites the original.", file.getFileName(), e);
			try {
				Files.copy(file, file.resolveSibling(file.getFileName() + ".broken"), StandardCopyOption.REPLACE_EXISTING);
			} catch (IOException ignored) {
			}
			config = new SmartAutoAttackConfig();
		}
	}

	public static void save() {
		try {
			Files.writeString(path(), GSON.toJson(config), StandardCharsets.UTF_8);
		} catch (IOException e) {
			LOGGER.warn("Could not write {}", path().getFileName(), e);
		}
	}

	// Hand-edited JSON can hold unknown enum names (Gson turns those into null), nulls, or
	// out-of-range numbers - the Cloth screen used to be the only thing enforcing the ranges.
	private static void sanitize(SmartAutoAttackConfig c) {
		SmartAutoAttackConfig d = new SmartAutoAttackConfig();
		if (c.attackCadenceMode == null) c.attackCadenceMode = d.attackCadenceMode;
		if (c.intervalUnit == null) c.intervalUnit = d.intervalUnit;
		if (c.toolRotationMode == null) c.toolRotationMode = d.toolRotationMode;
		if (c.filterMode == null) c.filterMode = d.filterMode;
		if (c.feedbackMode == null) c.feedbackMode = d.feedbackMode;
		if (c.autoEatAmountMode == null) c.autoEatAmountMode = d.autoEatAmountMode;
		if (c.foodSafetyPreset == null) c.foodSafetyPreset = d.foodSafetyPreset;
		if (c.maxDuration == null) c.maxDuration = d.maxDuration;
		if (c.throttleAttackDuration == null) c.throttleAttackDuration = d.throttleAttackDuration;
		if (c.throttlePauseDuration == null) c.throttlePauseDuration = d.throttlePauseDuration;
		if (c.toolKeyword == null) c.toolKeyword = d.toolKeyword;
		if (c.autoStopSound == null) c.autoStopSound = d.autoStopSound;
		if (c.targetList == null) c.targetList = new ArrayList<>();
		c.targetList.removeIf(s -> s == null);
		c.maxHits = Math.max(0, c.maxHits);
		c.minDurability = Math.max(0, c.minDurability);
		c.minDurabilityPercent = Math.max(0, Math.min(100, c.minDurabilityPercent));
		c.hungerSafetyStopThreshold = Math.max(0, Math.min(20, c.hungerSafetyStopThreshold));
		c.healthSafetyStopThreshold = Math.max(0.0f, Math.min(20.0f, c.healthSafetyStopThreshold));
		c.autoEatSlot = Math.max(0, Math.min(9, c.autoEatSlot));
		c.autoEatHungerThreshold = Math.max(0, Math.min(20, c.autoEatHungerThreshold));
		c.fixedIntervalValue = Math.max(0.0, c.fixedIntervalValue);
		c.randomIntervalMin = Math.max(0.0, c.randomIntervalMin);
		c.randomIntervalMax = Math.max(c.randomIntervalMin, c.randomIntervalMax);
	}
}
