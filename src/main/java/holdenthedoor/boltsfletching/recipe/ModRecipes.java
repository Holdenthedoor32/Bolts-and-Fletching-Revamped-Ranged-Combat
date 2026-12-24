package holdenthedoor.boltsfletching.recipe;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleItemRecipe;

public class ModRecipes {
    public static final RecipeType<FletchingRecipe> FLETCHING_TYPE = Registry.register(
            BuiltInRegistries.RECIPE_TYPE,
            ResourceLocation.fromNamespaceAndPath("bolts-and-fletching", "fletching"),
            new RecipeType<FletchingRecipe>() {
                @Override
                public String toString() {
                    return "bolts-and-fletching:fletching";
                }
            }
    );

    public static final RecipeSerializer<FletchingRecipe> FLETCHING_SERIALIZER = Registry.register(
            BuiltInRegistries.RECIPE_SERIALIZER,
            ResourceLocation.fromNamespaceAndPath("bolts-and-fletching", "fletching"),
            new SingleItemRecipe.Serializer<>(FletchingRecipe::new) {}
    );

    public static void register() {}

}
