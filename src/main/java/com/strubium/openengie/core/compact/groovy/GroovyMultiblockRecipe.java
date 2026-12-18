
package com.strubium.openengie.core.compact.groovy;

import com.cleanroommc.groovyscript.api.IIngredient;
import com.cleanroommc.groovyscript.api.IScriptReloadable;
import com.cleanroommc.groovyscript.api.documentation.annotations.MethodDescription;
import com.cleanroommc.groovyscript.registry.NamedRegistry;
import com.strubium.openengie.Tags;
import com.strubium.openengie.core.multi.recipe.MultiblockRecipe;
import com.strubium.openengie.core.multi.recipe.MultiblockRecipeRegistry;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;

/**
 * GroovyScript access to multiblock recipes:
 * <pre>
 * mods.openengie.multiblock.add('alloy_kiln', [ore('ingotCopper'), item('minecraft:iron_ingot') * 2], [item('minecraft:gold_ingot')], 200)
 * mods.openengie.multiblock.remove('openengie:alloy_kiln/constantan')
 * mods.openengie.multiblock.removeByType('openengie:alloy_kiln')
 * </pre>
 * Everything a script changes is reverted on reload.
 */
public class GroovyMultiblockRecipe extends NamedRegistry implements IScriptReloadable {

    private final List<ResourceLocation> added = new ArrayList<>();
    private final List<MultiblockRecipe> removed = new ArrayList<>();
    private final List<MultiblockRecipe> overwritten = new ArrayList<>();
    private int counter = 0;

    @MethodDescription(type = MethodDescription.Type.ADDITION)
    public void add(String type, List<IIngredient> inputs, List<ItemStack> outputs, int time) {
        add(type, inputs, outputs, new ArrayList<>(), new ArrayList<>(), time);
    }

    @MethodDescription(type = MethodDescription.Type.ADDITION)
    public void add(
            String type,
            List<IIngredient> inputs,
            List<ItemStack> outputs,
            List<FluidStack> fluidInputs,
            List<FluidStack> fluidOutputs,
            int time
    ) {
        ResourceLocation typeId = parseId(type);

        List<MultiblockRecipe.Input> in = new ArrayList<>();
        for (IIngredient ingredient : inputs) {
            in.add(new MultiblockRecipe.Input(
                    ingredient.toMcIngredient(),
                    Math.max(1, ingredient.getAmount())
            ));
        }

        ResourceLocation id = new ResourceLocation(
                Tags.MOD_ID,
                "groovy/" + typeId.getPath() + "_" + counter++
        );

        MultiblockRecipe old = MultiblockRecipeRegistry.get(id);
        if (old != null) {
            overwritten.add(old);
        }

        MultiblockRecipe recipe = new MultiblockRecipe(
                id,
                typeId,
                in,
                outputs,
                fluidInputs,
                fluidOutputs,
                time
        );

        MultiblockRecipeRegistry.add(recipe);
        added.add(id);
    }

    private ResourceLocation parseId(String id) {
        return id.contains(":")
                ? new ResourceLocation(id)
                : new ResourceLocation(Tags.MOD_ID, id);
    }

    @MethodDescription(type = MethodDescription.Type.REMOVAL)
    public boolean remove(String id) {
        MultiblockRecipe recipe = MultiblockRecipeRegistry.remove(parseId(id));
        if (recipe == null) {
            return false;
        }

        removed.add(recipe);
        return true;
    }

    @MethodDescription(type = MethodDescription.Type.REMOVAL)
    public void removeByType(String type) {
        removed.addAll(MultiblockRecipeRegistry.removeByType(parseId(type)));
    }

    @Override
    public void onReload() {
        for (ResourceLocation id : added) {
            MultiblockRecipeRegistry.remove(id);
        }

        for (MultiblockRecipe recipe : removed) {
            MultiblockRecipeRegistry.add(recipe);
        }

        for (MultiblockRecipe recipe : overwritten) {
            MultiblockRecipeRegistry.add(recipe);
        }

        added.clear();
        removed.clear();
        overwritten.clear();
        counter = 0;
    }

    @Override
    public void afterScriptLoad() {
        // Changes are applied immediately.
    }
}
