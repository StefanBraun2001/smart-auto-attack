package eu.stefanbraun612.smartautoattack.client;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import eu.stefanbraun612.smartautoattack.client.config.SmartAutoAttackConfigScreen;
import net.fabricmc.loader.api.FabricLoader;

public class SmartAutoAttackModMenu implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		// Cloth Config is optional: without it there is no screen, and the class must not be linked.
		if (!FabricLoader.getInstance().isModLoaded("cloth-config2")) {
			return parent -> null;
		}
		return SmartAutoAttackConfigScreen::build;
	}
}
