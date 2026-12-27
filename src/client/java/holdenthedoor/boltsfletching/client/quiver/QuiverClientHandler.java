package holdenthedoor.boltsfletching.client.quiver;

import com.mojang.blaze3d.platform.InputConstants;
import holdenthedoor.boltsfletching.quiver.QuiverManager;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public final class QuiverClientHandler {
    public static final KeyMapping OPEN_SELECTOR = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.bolts-and-fletching.quiver_selector",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_V,
            "key.categories.bolts-and-fletching"
    ));
    public static final KeyMapping CYCLE_LEFT = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.bolts-and-fletching.cycle_quiver_left",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_Q,
            "key.categories.bolts-and-fletching"
    ));

    public static final KeyMapping CYCLE_RIGHT = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.bolts-and-fletching.cycle_quiver_right",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_E,
            "key.categories.bolts-and-fletching"
    ));

    private QuiverClientHandler() {
    }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_SELECTOR.consumeClick()) {
                if (client.player != null && client.screen == null
                        && !QuiverManager.getActiveQuiver(client.player).isEmpty()) {
                    client.setScreen(new QuiverRadialScreen());
                }
            }
        });
    }
}