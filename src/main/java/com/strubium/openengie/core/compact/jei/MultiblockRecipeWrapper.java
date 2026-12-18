
package com.strubium.openengie.core.compact.jei;

import com.strubium.openengie.core.multi.recipe.MultiblockRecipe;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.recipe.IRecipeWrapper;
import mezz.jei.api.ingredients.VanillaTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;

public class MultiblockRecipeWrapper implements IRecipeWrapper {

    public static final int WIDTH = 120;
    public static final int ARROW_X = 44;
    public static final int ARROW_Y = 6;
    public static final int ARROW_W = 28;
    public static final int ARROW_H = 6;

    private final MultiblockRecipe recipe;

    public MultiblockRecipeWrapper(MultiblockRecipe recipe) {
        this.recipe = recipe;
    }

    public MultiblockRecipe getRecipe() {
        return recipe;
    }

    public static int inputX(int i) {
        return 18 * (i % 2);
    }

    public static int inputY(int i) {
        return 18 * (i / 2);
    }

    public static int outputX(int i) {
        return 84 + 18 * (i % 2);
    }

    public static int outputY(int i) {
        return 18 * (i / 2);
    }

    @Override
    public void getIngredients(IIngredients ingredients) {
        // Item inputs
        List<List<ItemStack>> inputs = new ArrayList<>();

        for (MultiblockRecipe.Input in : recipe.getInputs()) {
            List<ItemStack> options = new ArrayList<>();

            for (ItemStack stack : in.ingredient.getMatchingStacks()) {
                ItemStack copy = stack.copy();
                copy.setCount(in.count);
                options.add(copy);
            }

            inputs.add(options);
        }

        ingredients.setInputLists(ItemStack.class, inputs);
        ingredients.setOutputs(ItemStack.class, recipe.getOutputs());

        // Fluid inputs
        List<FluidStack> fluidInputs = new ArrayList<>();
        for (FluidStack fluid : recipe.getFluidInputs()) {
            fluidInputs.add(fluid.copy());
        }

        // Fluid outputs
        List<FluidStack> fluidOutputs = new ArrayList<>();
        for (FluidStack fluid : recipe.getFluidOutputs()) {
            fluidOutputs.add(fluid.copy());
        }

        ingredients.setInputs(VanillaTypes.FLUID, fluidInputs);
        ingredients.setOutputs(VanillaTypes.FLUID, fluidOutputs);
    }

    @Override
    public void drawInfo(
            Minecraft mc,
            int recipeWidth,
            int recipeHeight,
            int mouseX,
            int mouseY
    ) {
        Gui.drawRect(
                ARROW_X,
                ARROW_Y,
                ARROW_X + ARROW_W,
                ARROW_Y + ARROW_H,
                0xFF8B8B8B
        );

        String time = String.format("%.1fs", recipe.getTime() / 20.0F);

        mc.fontRenderer.drawString(
                time,
                ARROW_X + (ARROW_W - mc.fontRenderer.getStringWidth(time)) / 2,
                ARROW_Y + 12,
                0xFF808080
        );
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof MultiblockRecipeWrapper
                && ((MultiblockRecipeWrapper) o).recipe.getId().equals(recipe.getId());
    }

    @Override
    public int hashCode() {
        return recipe.getId().hashCode();
    }
}
