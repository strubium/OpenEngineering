package com.strubium.openengie.core.compact.jei;

import com.strubium.openengie.core.multi.recipe.MultiblockRecipe;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.recipe.IRecipeWrapper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** Adapts a {@link MultiblockRecipe} for JEI / HEI. Equality is by recipe id so JEI can remove it again. */
public class MultiblockRecipeWrapper implements IRecipeWrapper {
    public static final int WIDTH = 120;
    public static final int ARROW_X = 44, ARROW_Y = 6, ARROW_W = 28, ARROW_H = 6;

    private final MultiblockRecipe recipe;

    public MultiblockRecipeWrapper(MultiblockRecipe recipe) {
        this.recipe = recipe;
    }

    public MultiblockRecipe getRecipe() { return recipe; }

    public static int inputX(int i) { return 18 * (i % 2); }
    public static int inputY(int i) { return 18 * (i / 2); }
    public static int outputX(int i) { return 84 + 18 * (i % 2); }
    public static int outputY(int i) { return 18 * (i / 2); }

    @Override
    public void getIngredients(IIngredients ingredients) {
        List<List<ItemStack>> inputs = new ArrayList<>();
        for (MultiblockRecipe.Input in : recipe.getInputs()) {
            List<ItemStack> options = new ArrayList<>();
            for (ItemStack s : in.ingredient.getMatchingStacks()) {
                ItemStack c = s.copy();
                c.setCount(in.count);
                options.add(c);
            }
            inputs.add(options);
        }
        ingredients.setInputLists(ItemStack.class, inputs);
        ingredients.setOutputs(ItemStack.class, recipe.getOutputs());
    }

    @Override
    public void drawInfo(Minecraft mc, int recipeWidth, int recipeHeight, int mouseX, int mouseY) {
        Gui.drawRect(ARROW_X, ARROW_Y, ARROW_X + ARROW_W, ARROW_Y + ARROW_H, 0xFF8B8B8B);
        String time = String.format("%.1fs", recipe.getTime() / 20.0F);
        mc.fontRenderer.drawString(time, ARROW_X + (ARROW_W - mc.fontRenderer.getStringWidth(time)) / 2, ARROW_Y + 12, 0xFF808080);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof MultiblockRecipeWrapper && ((MultiblockRecipeWrapper) o).recipe.getId().equals(recipe.getId());
    }

    @Override
    public int hashCode() { return recipe.getId().hashCode(); }
}
