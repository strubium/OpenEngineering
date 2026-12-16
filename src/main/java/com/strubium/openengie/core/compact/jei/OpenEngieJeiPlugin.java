package com.strubium.openengie.core.compact.jei;

import com.strubium.openengie.core.multi.MultiblockDefinition;
import com.strubium.openengie.core.multi.MultiblockRegistry;
import com.strubium.openengie.core.multi.recipe.MultiblockRecipe;
import com.strubium.openengie.core.multi.recipe.MultiblockRecipeRegistry;
import mezz.jei.api.IJeiRuntime;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.IModRegistry;
import mezz.jei.api.JEIPlugin;
import mezz.jei.api.ingredients.VanillaTypes;
import mezz.jei.api.recipe.IRecipeCategoryRegistration;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import javax.annotation.Nullable;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * JEI / HEI integration (HEI exposes the same API). Only loaded when JEI is present, because JEI
 * discovers {@link JEIPlugin} classes itself. Recipes added or removed later (e.g. by GroovyScript)
 * are pushed into the running JEI instance through a registry listener.
 */
@JEIPlugin
public class OpenEngieJeiPlugin implements IModPlugin {

    @Nullable
    private static IJeiRuntime runtime;
    private static boolean listenerAdded;

    /** One category per distinct recipe type; the first definition using it provides title and icon. */
    private final Map<ResourceLocation, MultiblockDefinition> types = new LinkedHashMap<>();

    @Override
    public void registerCategories(IRecipeCategoryRegistration registry) {
        types.clear();
        for (MultiblockDefinition def : MultiblockRegistry.all()) types.putIfAbsent(def.getRecipeType(), def);
        for (MultiblockDefinition def : types.values()) {
            registry.addRecipeCategories(new MultiblockRecipeCategory(registry.getJeiHelpers().getGuiHelper(), def));
        }
    }

    @Override
    public void register(IModRegistry registry) {
        for (Map.Entry<ResourceLocation, MultiblockDefinition> e : types.entrySet()) {
            String uid = MultiblockRecipeCategory.uidFor(e.getKey());
            List<MultiblockRecipeWrapper> wrappers = MultiblockRecipeRegistry.getRecipes(e.getKey()).stream()
                    .map(MultiblockRecipeWrapper::new).collect(Collectors.toList());
            registry.addRecipes(wrappers, uid);

            for (MultiblockDefinition def : MultiblockRegistry.all()) {
                if (!def.getRecipeType().equals(e.getKey())) continue;
                ItemStack icon = def.getIcon();
                if (!icon.isEmpty()) registry.addRecipeCatalyst(icon, uid);
            }
        }

        if (!listenerAdded) {
            listenerAdded = true;
            MultiblockRecipeRegistry.addListener(new MultiblockRecipeRegistry.Listener() {
                @Override
                public void onAdded(MultiblockRecipe recipe) {
                    if (runtime != null) {
                        runtime.getRecipeRegistry().addRecipe(new MultiblockRecipeWrapper(recipe),
                                MultiblockRecipeCategory.uidFor(recipe.getType()));
                    }
                }

                @Override
                public void onRemoved(MultiblockRecipe recipe) {
                    if (runtime != null) {
                        runtime.getRecipeRegistry().removeRecipe(new MultiblockRecipeWrapper(recipe),
                                MultiblockRecipeCategory.uidFor(recipe.getType()));
                    }
                }
            });
        }
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        runtime = jeiRuntime;
    }
}
