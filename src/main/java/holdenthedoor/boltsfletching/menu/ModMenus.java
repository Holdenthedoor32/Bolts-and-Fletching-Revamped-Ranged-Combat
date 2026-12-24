package holdenthedoor.boltsfletching.menu;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;

public class ModMenus {
    public static final MenuType<FletchingMenu> FLETCHING = Registry.register(
            BuiltInRegistries.MENU,
            ResourceLocation.fromNamespaceAndPath("bolts-and-fletching", "fletching"),
            new MenuType<>(FletchingMenu::new, FeatureFlags.VANILLA_SET)
    );

    public static void register() {}
}