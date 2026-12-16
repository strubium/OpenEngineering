package com.strubium.openengie.core.multi.recipe;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.strubium.openengie.OpenEngineering;
import com.strubium.openengie.Tags;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.JsonContext;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ModContainer;
import net.minecraftforge.items.IItemHandler;
import org.apache.commons.io.FilenameUtils;

import javax.annotation.Nullable;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Loads recipes from
 * <ol>
 *   <li>{@code assets/openengie/multiblock_recipes/**.json} inside the mod jar</li>
 *   <li>{@code config/openengie/recipes/**.json} (loaded second, same id = override, so modpacks can tweak recipes)</li>
 * </ol>
 * The recipe id is the file path without extension.
 */
public final class MultiblockRecipeRegistry {
    private static final Gson GSON = new Gson();
    private static final Map<ResourceLocation, MultiblockRecipe> RECIPES = new LinkedHashMap<>();

    private MultiblockRecipeRegistry() {}

    /** Notified whenever a recipe is added or removed (used by JEI to stay in sync with scripts). */
    public interface Listener {
        void onAdded(MultiblockRecipe recipe);
        void onRemoved(MultiblockRecipe recipe);
    }

    private static final List<Listener> LISTENERS = new ArrayList<>();

    public static void addListener(Listener listener) {
        LISTENERS.add(listener);
    }

    public static void add(MultiblockRecipe recipe) {
        MultiblockRecipe old = RECIPES.put(recipe.getId(), recipe);
        if (old != null) for (Listener l : LISTENERS) l.onRemoved(old);
        for (Listener l : LISTENERS) l.onAdded(recipe);
    }

    @Nullable
    public static MultiblockRecipe get(ResourceLocation id) {
        return RECIPES.get(id);
    }

    @Nullable
    public static MultiblockRecipe remove(ResourceLocation id) {
        MultiblockRecipe old = RECIPES.remove(id);
        if (old != null) for (Listener l : LISTENERS) l.onRemoved(old);
        return old;
    }

    /** Removes every recipe of a type and returns them (so scripts can restore them on reload). */
    public static List<MultiblockRecipe> removeByType(ResourceLocation type) {
        List<MultiblockRecipe> removed = getRecipes(type);
        for (MultiblockRecipe r : removed) remove(r.getId());
        return removed;
    }

    public static List<MultiblockRecipe> getRecipes(ResourceLocation type) {
        return RECIPES.values().stream().filter(r -> r.getType().equals(type)).collect(Collectors.toList());
    }

    /** First recipe of the given type whose inputs are satisfied by slots [start, start+count). */
    @Nullable
    public static MultiblockRecipe find(ResourceLocation type, IItemHandler inv, int start, int count) {
        for (MultiblockRecipe r : RECIPES.values()) {
            if (r.getType().equals(type) && r.matchSlots(inv, start, count) != null) return r;
        }
        return null;
    }

    public static void loadAll() {
        RECIPES.clear();
        loadFromJar();
        loadFromConfig();
        OpenEngineering.LOGGER.info("Loaded {} multiblock recipes", RECIPES.size());
    }

    private static void loadFromJar() {
        ModContainer mod = Loader.instance().getIndexedModList().get(Tags.MOD_ID);
        if (mod == null) return;
        JsonContext ctx = new JsonContext(Tags.MOD_ID);
        CraftingHelper.findFiles(mod, "assets/" + Tags.MOD_ID + "/multiblock_recipes", root -> true, (root, file) -> {
            if (!"json".equals(FilenameUtils.getExtension(file.toString()))) return true;
            String name = FilenameUtils.removeExtension(root.relativize(file).toString()).replace('\\', '/');
            readRecipe(new ResourceLocation(Tags.MOD_ID, name), file, ctx);
            return true;
        }, true, true);
    }

    private static void loadFromConfig() {
        File dir = new File("config/" + Tags.MOD_ID + "/recipes");
        if (!dir.isDirectory()) return;
        Path root = dir.toPath();
        JsonContext ctx = new JsonContext(Tags.MOD_ID);
        try (Stream<Path> files = Files.walk(root)) {
            files.filter(p -> p.toString().endsWith(".json")).forEach(file -> {
                String name = FilenameUtils.removeExtension(root.relativize(file).toString()).replace('\\', '/');
                readRecipe(new ResourceLocation(Tags.MOD_ID, name), file, ctx);
            });
        } catch (IOException e) {
            OpenEngineering.LOGGER.error("Failed to scan config recipes", e);
        }
    }

    private static void readRecipe(ResourceLocation id, Path file, JsonContext ctx) {
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            JsonObject json = JsonUtils.fromJson(GSON, reader, JsonObject.class);
            add(MultiblockRecipe.fromJson(id, json, ctx));
        } catch (Exception e) {
            OpenEngineering.LOGGER.error("Skipping broken multiblock recipe {} ({})", id, file, e);
        }
    }
}
