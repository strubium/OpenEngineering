package com.strubium.openengie.core.multi.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.JsonContext;
import net.minecraftforge.items.IItemHandler;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A data-driven multiblock recipe.
 *
 * <pre>
 * {
 *   "type": "openengie:alloy_kiln",
 *   "inputs": [
 *     { "type": "forge:ore_dict", "ore": "ingotCopper", "count": 1 },
 *     { "item": "minecraft:iron_ingot", "count": 2 }
 *   ],
 *   "outputs": [ { "item": "openengie:constantan_ingot", "count": 2 } ],
 *   "time": 200
 * }
 * </pre>
 * Ingredients use Forge's standard ingredient JSON, plus an optional "count".
 */
public final class MultiblockRecipe {

    public static final class Input {
        public final Ingredient ingredient;
        public final int count;

        public Input(Ingredient ingredient, int count) {
            this.ingredient = ingredient;
            this.count = count;
        }

        public boolean test(ItemStack stack) {
            return !stack.isEmpty() && stack.getCount() >= count && ingredient.apply(stack);
        }
    }

    private final ResourceLocation id;
    private final ResourceLocation type;
    private final List<Input> inputs;
    private final List<ItemStack> outputs;
    private final int time;

    public MultiblockRecipe(ResourceLocation id, ResourceLocation type, List<Input> inputs, List<ItemStack> outputs, int time) {
        this.id = id;
        this.type = type;
        this.inputs = Collections.unmodifiableList(new ArrayList<>(inputs));
        this.outputs = Collections.unmodifiableList(new ArrayList<>(outputs));
        this.time = Math.max(1, time);
    }

    public ResourceLocation getId() { return id; }
    public ResourceLocation getType() { return type; }
    public List<Input> getInputs() { return inputs; }
    public List<ItemStack> getOutputs() { return outputs; }
    public int getTime() { return time; }

    /**
     * Finds one distinct slot per recipe input inside [start, start+count).
     * @return slot indices (same order as {@link #getInputs()}) or null if the recipe doesn't match.
     */
    @Nullable
    public int[] matchSlots(IItemHandler inv, int start, int count) {
        int[] result = new int[inputs.size()];
        boolean[] used = new boolean[count];
        for (int i = 0; i < inputs.size(); i++) {
            int found = -1;
            for (int s = 0; s < count; s++) {
                if (used[s]) continue;
                if (inputs.get(i).test(inv.getStackInSlot(start + s))) {
                    found = s;
                    break;
                }
            }
            if (found < 0) return null;
            used[found] = true;
            result[i] = start + found;
        }
        return result;
    }

    public static MultiblockRecipe fromJson(ResourceLocation id, JsonObject json, JsonContext ctx) {
        ResourceLocation type = new ResourceLocation(JsonUtils.getString(json, "type"));

        List<Input> inputs = new ArrayList<>();
        for (JsonElement e : JsonUtils.getJsonArray(json, "inputs")) {
            if (!e.isJsonObject()) throw new JsonSyntaxException("Recipe input must be an object");
            JsonObject o = e.getAsJsonObject();
            Ingredient ing = CraftingHelper.getIngredient(o, ctx);
            inputs.add(new Input(ing, Math.max(1, JsonUtils.getInt(o, "count", 1))));
        }
        if (inputs.isEmpty()) throw new JsonSyntaxException("Recipe has no inputs");

        List<ItemStack> outputs = new ArrayList<>();
        JsonArray outArr = JsonUtils.getJsonArray(json, "outputs");
        for (JsonElement e : outArr) {
            if (!e.isJsonObject()) throw new JsonSyntaxException("Recipe output must be an object");
            ItemStack stack = CraftingHelper.getItemStack(e.getAsJsonObject(), ctx);
            if (stack.isEmpty()) throw new JsonSyntaxException("Recipe output is empty");
            outputs.add(stack);
        }
        if (outputs.isEmpty()) throw new JsonSyntaxException("Recipe has no outputs");

        int time = JsonUtils.getInt(json, "time", 200);
        return new MultiblockRecipe(id, type, inputs, outputs, time);
    }
}
