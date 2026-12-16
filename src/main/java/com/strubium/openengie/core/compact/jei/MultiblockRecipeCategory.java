package com.strubium.openengie.core.compact.jei;

import com.strubium.openengie.Tags;
import com.strubium.openengie.core.multi.MultiblockDefinition;
import mezz.jei.api.IGuiHelper;
import mezz.jei.api.gui.IDrawable;
import mezz.jei.api.gui.IGuiItemStackGroup;
import mezz.jei.api.gui.IRecipeLayout;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.recipe.IRecipeCategory;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/** One JEI category per recipe type (several multiblocks may share a type). */
public class MultiblockRecipeCategory implements IRecipeCategory<MultiblockRecipeWrapper> {

    private final MultiblockDefinition def;
    private final IDrawable background;

    public MultiblockRecipeCategory(IGuiHelper gui, MultiblockDefinition def) {
        this.def = def;
        int rows = Math.max(2, Math.max((def.getInputSlots() + 1) / 2, (def.getOutputSlots() + 1) / 2));
        this.background = gui.createBlankDrawable(MultiblockRecipeWrapper.WIDTH, 18 * rows + 4);
    }

    public static String uidFor(ResourceLocation recipeType) {
        return Tags.MOD_ID + ".multiblock." + recipeType.getNamespace() + "." + recipeType.getPath();
    }

    public MultiblockDefinition getDefinition() { return def; }

    @Override
    public String getUid() { return uidFor(def.getRecipeType()); }

    @Override
    public String getTitle() { return I18n.format(def.getTranslationKey()); }

    @Override
    public String getModName() { return Tags.MOD_NAME; }

    @Override
    public IDrawable getBackground() { return background; }

    @Override
    public void setRecipe(IRecipeLayout layout, MultiblockRecipeWrapper wrapper, IIngredients ingredients) {
        IGuiItemStackGroup stacks = layout.getItemStacks();
        int slot = 0;
        int inputs = wrapper.getRecipe().getInputs().size();
        int outputs = wrapper.getRecipe().getOutputs().size();
        for (int i = 0; i < inputs; i++) {
            stacks.init(slot++, true, MultiblockRecipeWrapper.inputX(i), MultiblockRecipeWrapper.inputY(i));
        }
        for (int i = 0; i < outputs; i++) {
            stacks.init(slot++, false, MultiblockRecipeWrapper.outputX(i), MultiblockRecipeWrapper.outputY(i));
        }
        stacks.set(ingredients);
    }
}
