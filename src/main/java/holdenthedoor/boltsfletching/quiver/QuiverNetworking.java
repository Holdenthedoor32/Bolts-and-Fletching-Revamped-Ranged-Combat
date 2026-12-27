package holdenthedoor.boltsfletching.quiver;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

/** Client keybind and radial menu requests for changing the selected quiver slot. */
public final class QuiverNetworking {
    private QuiverNetworking() {
    }

    public static void register() {
        PayloadTypeRegistry.playC2S().register(CycleQuiverPayload.TYPE, CycleQuiverPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(SelectQuiverSlotPayload.TYPE, SelectQuiverSlotPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(CycleQuiverPayload.TYPE,
                (payload, context) -> context.server().execute(
                        () -> QuiverManager.cycleSelectedSlot(context.player())));

        ServerPlayNetworking.registerGlobalReceiver(SelectQuiverSlotPayload.TYPE,
                (payload, context) -> context.server().execute(() -> {
                    var quiver = QuiverManager.getActiveQuiver(context.player());
                    if (!quiver.isEmpty()) {
                        QuiverManager.setSelectedSlot(quiver, payload.slot());
                    }
                }));
    }

    public record CycleQuiverPayload() implements CustomPacketPayload {
        public static final CustomPacketPayload.Type<CycleQuiverPayload> TYPE =
                new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("bolts-and-fletching", "cycle_quiver"));
        public static final StreamCodec<RegistryFriendlyByteBuf, CycleQuiverPayload> CODEC =
                StreamCodec.of((buf, value) -> { }, buf -> new CycleQuiverPayload());

        @Override
        public @NotNull Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record SelectQuiverSlotPayload(int slot) implements CustomPacketPayload {
        public static final CustomPacketPayload.Type<SelectQuiverSlotPayload> TYPE =
                new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("bolts-and-fletching", "select_quiver_slot"));
        public static final StreamCodec<RegistryFriendlyByteBuf, SelectQuiverSlotPayload> CODEC =
                StreamCodec.of((buf, value) -> buf.writeVarInt(value.slot),
                        buf -> new SelectQuiverSlotPayload(buf.readVarInt()));

        @Override
        public @NotNull Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
