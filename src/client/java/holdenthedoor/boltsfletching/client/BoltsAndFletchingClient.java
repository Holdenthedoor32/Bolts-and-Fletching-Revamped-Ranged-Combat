package holdenthedoor.boltsfletching.client;

import holdenthedoor.boltsfletching.client.screen.FletchingScreen;
import holdenthedoor.boltsfletching.menu.ModMenus;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screens.MenuScreens;

public class BoltsAndFletchingClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {

		ModModelPredicates.registerModelPredicates();
		MenuScreens.register(ModMenus.FLETCHING, FletchingScreen::new);
	}
}