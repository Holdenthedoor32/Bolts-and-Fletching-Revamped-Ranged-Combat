package holdenthedoor.boltsfletching.client;

import holdenthedoor.boltsfletching.client.quiver.QuiverScreen;
import holdenthedoor.boltsfletching.client.screen.FletchingScreen;
import holdenthedoor.boltsfletching.menu.ModMenuTypes;
import holdenthedoor.boltsfletching.menu.ModMenus;
import holdenthedoor.boltsfletching.client.quiver.QuiverClientHandler;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screens.MenuScreens;

public class BoltsAndFletchingClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {

		ModModelPredicates.registerModelPredicates();
		QuiverClientHandler.register();

		MenuScreens.register(ModMenuTypes.QUIVER, QuiverScreen::new);
		MenuScreens.register(ModMenus.FLETCHING, FletchingScreen::new);
	}
}