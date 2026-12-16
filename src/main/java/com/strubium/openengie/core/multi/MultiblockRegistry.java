package com.strubium.openengie.core.multi;

import net.minecraft.util.ResourceLocation;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Holds every registered {@link MultiblockDefinition}. Register during preInit. */
public final class MultiblockRegistry {
    private static final Map<ResourceLocation, MultiblockDefinition> DEFINITIONS = new LinkedHashMap<>();

    private MultiblockRegistry() {}

    public static MultiblockDefinition register(MultiblockDefinition def) {
        if (DEFINITIONS.putIfAbsent(def.getId(), def) != null) {
            throw new IllegalStateException("Duplicate multiblock id: " + def.getId());
        }
        return def;
    }

    @Nullable
    public static MultiblockDefinition get(@Nullable ResourceLocation id) {
        return id == null ? null : DEFINITIONS.get(id);
    }

    public static Collection<MultiblockDefinition> all() {
        return Collections.unmodifiableCollection(DEFINITIONS.values());
    }
}
