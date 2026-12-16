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
        ResourceLocation typeId = type.contains(":") ? new ResourceLocation(type) : new ResourceLocation(Tags.MOD_ID, type);
        List<MultiblockRecipe.Input> in = new ArrayList<>();
        for (IIngredient i : inputs) in.add(new MultiblockRecipe.Input(i.toMcIngredient(), Math.max(1, i.getAmount())));
        ResourceLocation id = new ResourceLocation(Tags.MOD_ID, "groovy/" + typeId.getPath() + "_" + counter++);

        MultiblockRecipe old = MultiblockRecipeRegistry.get(id);
        if (old != null) overwritten.add(old);
        MultiblockRecipeRegistry.add(new MultiblockRecipe(id, typeId, in, outputs, time));
        added.add(id);
    }

    @MethodDescription(type = MethodDescription.Type.REMOVAL)
    public boolean remove(String id) {
        MultiblockRecipe r = MultiblockRecipeRegistry.remove(new ResourceLocation(id.contains(":") ? id : Tags.MOD_ID + ":" + id));
        if (r == null) return false;
        removed.add(r);
        return true;
    }

    @MethodDescription(type = MethodDescription.Type.REMOVAL)
    public void removeByType(String type) {
        removed.addAll(MultiblockRecipeRegistry.removeByType(new ResourceLocation(type.contains(":") ? type : Tags.MOD_ID + ":" + type)));
    }

    @Override
    public void onReload() {
        for (ResourceLocation id : added) MultiblockRecipeRegistry.remove(id);
        for (MultiblockRecipe r : removed) MultiblockRecipeRegistry.add(r);
        for (MultiblockRecipe r : overwritten) MultiblockRecipeRegistry.add(r);
        added.clear();
        removed.clear();
        overwritten.clear();
        counter = 0;
    }

    @Override
    public void afterScriptLoad() {
        // changes are applied immediately; nothing to finalize
    }
}
