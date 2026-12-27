package holdenthedoor.boltsfletching.menu;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;

public final class ModMenuTypes {
    public static final MenuType<QuiverMenu> QUIVER = Registry.register(
            BuiltInRegistries.MENU,
            ResourceLocation.fromNamespaceAndPath("bolts-and-fletching", "quiver"),
            new MenuType<>(QuiverMenu::new, FeatureFlags.DEFAULT_FLAGS)
    );

    private ModMenuTypes() {
    }

    public static void register() {
        // Static initialization registers the menu type.
    }
}
