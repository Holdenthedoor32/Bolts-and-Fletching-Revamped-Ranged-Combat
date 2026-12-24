package holdenthedoor.boltsfletching.recipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.SingleItemRecipe;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

public class FletchingRecipe extends SingleItemRecipe {
    public FletchingRecipe(String group, Ingredient ingredient, ItemStack result) {
        super(ModRecipes.FLETCHING_TYPE, ModRecipes.FLETCHING_SERIALIZER, group, ingredient, result);
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return this.ingredient.test(input.item());
    }
}