
package com.strubium.openengie.core.multi.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.JsonContext;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.items.IItemHandler;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class MultiblockRecipe {

    public static final class Input {
        public final Ingredient ingredient;
        public final int count;

        public Input(Ingredient ingredient, int count) {
            this.ingredient = ingredient;
            this.count = count;
        }

        public boolean test(ItemStack stack) {
            return !stack.isEmpty()
                    && stack.getCount() >= count
                    && ingredient.apply(stack);
        }
    }

    private final ResourceLocation id;
    private final ResourceLocation type;
    private final List<Input> inputs;
    private final List<ItemStack> outputs;
    private final List<FluidStack> fluidInputs;
    private final List<FluidStack> fluidOutputs;
    private final int time;

    public MultiblockRecipe(
            ResourceLocation id,
            ResourceLocation type,
            List<Input> inputs,
            List<ItemStack> outputs,
            List<FluidStack> fluidInputs,
            List<FluidStack> fluidOutputs,
            int time
    ) {
        this.id = id;
        this.type = type;
        this.inputs = Collections.unmodifiableList(new ArrayList<>(inputs));
        this.outputs = Collections.unmodifiableList(new ArrayList<>(outputs));
        this.fluidInputs = Collections.unmodifiableList(new ArrayList<>(fluidInputs));
        this.fluidOutputs = Collections.unmodifiableList(new ArrayList<>(fluidOutputs));
        this.time = Math.max(1, time);
    }

    public ResourceLocation getId() { return id; }
    public ResourceLocation getType() { return type; }
    public List<Input> getInputs() { return inputs; }
    public List<ItemStack> getOutputs() { return outputs; }
    public List<FluidStack> getFluidInputs() { return fluidInputs; }
    public List<FluidStack> getFluidOutputs() { return fluidOutputs; }
    public int getTime() { return time; }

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

    public static MultiblockRecipe fromJson(
            ResourceLocation id,
            JsonObject json,
            JsonContext ctx
    ) {
        ResourceLocation type = new ResourceLocation(
                JsonUtils.getString(json, "type")
        );

        // Item inputs
        List<Input> inputs = new ArrayList<>();

        for (JsonElement e : JsonUtils.getJsonArray(json, "inputs")) {
            if (!e.isJsonObject()) {
                throw new JsonSyntaxException("Recipe input must be an object");
            }

            JsonObject o = e.getAsJsonObject();

            Ingredient ingredient;

            if (o.has("item")) {
                String itemName = JsonUtils.getString(o, "item");
                ResourceLocation itemId = new ResourceLocation(itemName);

                Item item = ForgeRegistries.ITEMS.getValue(itemId);

                if (item == null) {
                    throw new JsonSyntaxException(
                            "Unknown item: " + itemName
                    );
                }

                int meta = JsonUtils.getInt(o, "data", 0);

                ingredient = Ingredient.fromStacks(
                        new ItemStack(item, 1, meta)
                );

            } else {
                // Support Forge ingredient formats too
                ingredient = CraftingHelper.getIngredient(o, ctx);
            }

            inputs.add(new Input(
                    ingredient,
                    Math.max(1, JsonUtils.getInt(o, "count", 1))
            ));
        }

        if (inputs.isEmpty()) {
            throw new JsonSyntaxException("Recipe has no item inputs");
        }

        // Item outputs
        List<ItemStack> outputs = new ArrayList<>();
        JsonArray outArr = JsonUtils.getJsonArray(json, "outputs");

        for (JsonElement e : outArr) {
            if (!e.isJsonObject()) {
                throw new JsonSyntaxException("Recipe output must be an object");
            }

            ItemStack stack = CraftingHelper.getItemStack(e.getAsJsonObject(), ctx);

            if (stack.isEmpty()) {
                throw new JsonSyntaxException("Recipe output is empty");
            }

            outputs.add(stack);
        }

        if (outputs.isEmpty()) {
            throw new JsonSyntaxException("Recipe has no outputs");
        }

        // Fluid inputs
        List<FluidStack> fluidInputs = parseFluids(json, "fluid_inputs");

        // Fluid outputs
        List<FluidStack> fluidOutputs = parseFluids(json, "fluid_outputs");

        int time = JsonUtils.getInt(json, "time", 200);

        return new MultiblockRecipe(
                id,
                type,
                inputs,
                outputs,
                fluidInputs,
                fluidOutputs,
                time
        );
    }

    /**
     * Parses a fluid array.
     *
     * Format:
     * { "fluid": "water", "amount": 1000 }
     */
    private static List<FluidStack> parseFluids(
            JsonObject json,
            String key
    ) {
        List<FluidStack> fluids = new ArrayList<>();

        if (!json.has(key)) return fluids;

        JsonElement element = json.get(key);

        if (!element.isJsonArray()) {
            throw new JsonSyntaxException(key + " must be an array");
        }

        for (JsonElement e : element.getAsJsonArray()) {
            if (!e.isJsonObject()) {
                throw new JsonSyntaxException(
                        "Fluid entry must be an object"
                );
            }

            JsonObject o = e.getAsJsonObject();

            String name = JsonUtils.getString(o, "fluid");
            int amount = JsonUtils.getInt(o, "amount");

            if (amount <= 0) {
                throw new JsonSyntaxException(
                        "Fluid amount must be greater than zero"
                );
            }

            Fluid fluid = FluidRegistry.getFluid(name);

            if (fluid == null) {
                throw new JsonSyntaxException(
                        "Unknown fluid: " + name
                );
            }

            fluids.add(new FluidStack(fluid, amount));
        }

        return fluids;
    }
}
