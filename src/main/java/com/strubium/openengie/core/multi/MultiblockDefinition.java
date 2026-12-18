package com.strubium.openengie.core.multi;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Describes one rectangular multiblock machine.
 *
 * <h3>Coordinate system</h3>
 * Local coordinates are always relative to the <b>front</b> of the structure:
 * <ul>
 *   <li>x = 0..sizeX-1, runs to the right, as seen by someone looking at the front</li>
 *   <li>y = 0..sizeY-1, runs up</li>
 *   <li>z = 0..sizeZ-1, runs away from the front (depth)</li>
 * </ul>
 * so local (0,0,0) is the front-left-bottom corner.
 *
 * <h3>Model authoring space</h3>
 * {@link ModelPart}s are authored as if the structure's front faced NORTH, with the origin at the
 * min corner of the master block. The renderer rotates them to the real orientation.
 * With front = NORTH, local +x is world -X and local +z is world +Z, so a master placed at local
 * (sizeX-1, 0, 0) makes the structure occupy +X / +Y / +Z from the master block's min corner,
 * which is the most convenient layout for model authors.
 */
public final class MultiblockDefinition {

    /** Decides whether a block state is acceptable at a given local position. */
    @FunctionalInterface
    public interface BlockMatcher {
        boolean matches(int x, int y, int z, IBlockState state);
    }

    /** One baked model drawn by the master's renderer. Offsets are in blocks. */
    public static final class ModelPart {
        public final ResourceLocation model;
        @Nullable
        public final ResourceLocation activeModel;
        public final double dx, dy, dz;

        public ModelPart(ResourceLocation model, @Nullable ResourceLocation activeModel, double dx, double dy, double dz) {
            this.model = model;
            this.activeModel = activeModel;
            this.dx = dx;
            this.dy = dy;
            this.dz = dz;
        }
    }

    /** Result of a successful structure search. */
    public static final class Match {
        /** World position of local (0,0,0). */
        public final BlockPos base;
        public final EnumFacing front;

        public Match(BlockPos base, EnumFacing front) {
            this.base = base;
            this.front = front;
        }
    }

    private final ResourceLocation id;
    private final int sizeX, sizeY, sizeZ;
    private final BlockMatcher matcher;
    private final BlockPos masterLocal;
    private final int inputSlots, outputSlots;
    private final boolean usesFuel;
    private final ResourceLocation recipeType;
    private final List<ModelPart> modelParts;
    private final Supplier<ItemStack> icon;
    private final int fluidTankCapacity;

    private MultiblockDefinition(Builder b) {
        this.id = b.id;
        this.sizeX = b.sizeX;
        this.sizeY = b.sizeY;
        this.sizeZ = b.sizeZ;
        this.matcher = b.matcher;
        this.masterLocal = new BlockPos(b.masterX, b.masterY, b.masterZ);
        this.inputSlots = b.inputSlots;
        this.outputSlots = b.outputSlots;
        this.usesFuel = b.usesFuel;
        this.recipeType = b.recipeType != null ? b.recipeType : b.id;
        this.modelParts = Collections.unmodifiableList(new ArrayList<>(b.modelParts));
        this.icon = b.icon;
        this.fluidTankCapacity = b.fluidTankCapacity;
    }

    public static Builder builder(ResourceLocation id, int sizeX, int sizeY, int sizeZ) {
        return new Builder(id, sizeX, sizeY, sizeZ);
    }

    // ------------------------------------------------------------------ getters

    public ResourceLocation getId() { return id; }
    public int getSizeX() { return sizeX; }
    public int getSizeY() { return sizeY; }
    public int getSizeZ() { return sizeZ; }
    public BlockPos getMasterLocal() { return masterLocal; }
    public int getInputSlots() { return inputSlots; }
    public int getOutputSlots() { return outputSlots; }
    public boolean usesFuel() { return usesFuel; }
    public ResourceLocation getRecipeType() { return recipeType; }
    public List<ModelPart> getModelParts() { return modelParts; }

    /** Stack shown as the machine's icon / catalyst in recipe viewers. */
    public ItemStack getIcon() { return icon.get(); }

    public int getFluidTankCapacity() {
        return fluidTankCapacity;
    }

    public boolean hasFluidTank() {
        return fluidTankCapacity > 0;
    }

    /** Translation key used for the GUI title. */
    public String getTranslationKey() {
        return "multiblock." + id.getNamespace() + "." + id.getPath();
    }

    // ------------------------------------------------------------------ geometry

    /** Local -> world. */
    public BlockPos toWorld(BlockPos base, EnumFacing front, int x, int y, int z) {
        EnumFacing depth = front.getOpposite();
        EnumFacing right = depth.rotateY();
        return base.offset(right, x).offset(depth, z).up(y);
    }

    /** Given the world position of a local position, returns the world position of local (0,0,0). */
    public BlockPos baseFromLocal(BlockPos world, EnumFacing front, int x, int y, int z) {
        EnumFacing depth = front.getOpposite();
        EnumFacing right = depth.rotateY();
        return world.offset(right, -x).offset(depth, -z).down(y);
    }

    public BlockPos masterWorldPos(BlockPos base, EnumFacing front) {
        return toWorld(base, front, masterLocal.getX(), masterLocal.getY(), masterLocal.getZ());
    }

    public boolean matches(int x, int y, int z, IBlockState state) {
        return matcher.matches(x, y, z, state);
    }

    /** Bounding box (in world space) of the whole structure, slightly inflated for model overhang. */
    public AxisAlignedBB getBounds(BlockPos base, EnumFacing front) {
        BlockPos a = toWorld(base, front, 0, 0, 0);
        BlockPos b = toWorld(base, front, sizeX - 1, sizeY - 1, sizeZ - 1);
        return new AxisAlignedBB(a).union(new AxisAlignedBB(b)).grow(1.0);
    }

    // ------------------------------------------------------------------ matching

    /** True if the state is acceptable at <i>any</i> local position (used to decide whether to nag with "incorrect placement"). */
    public boolean couldBePart(IBlockState state) {
        for (int x = 0; x < sizeX; x++)
            for (int y = 0; y < sizeY; y++)
                for (int z = 0; z < sizeZ; z++)
                    if (matcher.matches(x, y, z, state)) return true;
        return false;
    }

    public boolean matchesAt(World world, BlockPos base, EnumFacing front) {
        for (int x = 0; x < sizeX; x++) {
            for (int y = 0; y < sizeY; y++) {
                for (int z = 0; z < sizeZ; z++) {
                    BlockPos p = toWorld(base, front, x, y, z);
                    if (!world.isBlockLoaded(p)) return false;
                    if (!matcher.matches(x, y, z, world.getBlockState(p))) return false;
                }
            }
        }
        return true;
    }

    /**
     * Searches for a valid structure that contains {@code clicked}, trying every horizontal orientation
     * (the preferred front first).
     */
    @Nullable
    public Match findMatch(World world, BlockPos clicked, @Nullable EnumFacing preferredFront) {
        IBlockState clickedState = world.getBlockState(clicked);
        if (!couldBePart(clickedState)) return null;

        List<EnumFacing> order = new ArrayList<>(4);
        if (preferredFront != null && preferredFront.getAxis().isHorizontal()) order.add(preferredFront);
        for (EnumFacing f : EnumFacing.Plane.HORIZONTAL) if (!order.contains(f)) order.add(f);

        for (EnumFacing front : order) {
            for (int x = 0; x < sizeX; x++) {
                for (int y = 0; y < sizeY; y++) {
                    for (int z = 0; z < sizeZ; z++) {
                        if (!matcher.matches(x, y, z, clickedState)) continue;
                        BlockPos base = baseFromLocal(clicked, front, x, y, z);
                        if (matchesAt(world, base, front)) return new Match(base, front);
                    }
                }
            }
        }
        return null;
    }

    // ------------------------------------------------------------------ builder

    public static final class Builder {
        private final ResourceLocation id;
        private final int sizeX, sizeY, sizeZ;
        private BlockMatcher matcher = (x, y, z, s) -> false;
        private int masterX, masterY, masterZ;
        private int inputSlots = 1, outputSlots = 1;
        private boolean usesFuel;
        private ResourceLocation recipeType;
        private final List<ModelPart> modelParts = new ArrayList<>();
        private Supplier<ItemStack> icon = () -> ItemStack.EMPTY;
        private int fluidTankCapacity = 0;

        private Builder(ResourceLocation id, int sizeX, int sizeY, int sizeZ) {
            if (sizeX < 1 || sizeY < 1 || sizeZ < 1) throw new IllegalArgumentException("All dimensions must be >= 1");
            this.id = id;
            this.sizeX = sizeX;
            this.sizeY = sizeY;
            this.sizeZ = sizeZ;
        }

        /** Every position must be exactly this block. */
        public Builder matchBlock(Block block) {
            this.matcher = (x, y, z, s) -> s.getBlock() == block;
            return this;
        }

        /** Every position must satisfy the predicate. */
        public Builder matchAll(Predicate<IBlockState> predicate) {
            this.matcher = (x, y, z, s) -> predicate.test(s);
            return this;
        }

        /** Fully custom per-position matcher (e.g. different blocks on the frame and in the middle). */
        public Builder matcher(BlockMatcher matcher) {
            this.matcher = matcher;
            return this;
        }

        /** Local position of the master block (holds the inventory, ticks, opens the GUI, renders the model). */
        public Builder master(int x, int y, int z) {
            if (x < 0 || x >= sizeX || y < 0 || y >= sizeY || z < 0 || z >= sizeZ)
                throw new IllegalArgumentException("Master position is outside the structure");
            this.masterX = x;
            this.masterY = y;
            this.masterZ = z;
            return this;
        }

        public Builder slots(int inputs, int outputs) {
            this.inputSlots = inputs;
            this.outputSlots = outputs;
            return this;
        }

        /** Adds a fuel slot; recipes only progress while fuel is burning. */
        public Builder fuel(boolean usesFuel) {
            this.usesFuel = usesFuel;
            return this;
        }

        /** Recipe type id used in the "type" field of recipe JSON files. Defaults to the multiblock id. */
        public Builder recipeType(ResourceLocation type) {
            this.recipeType = type;
            return this;
        }

        /** Adds a model drawn by the master's renderer, see class docs for the authoring space. */
        public Builder model(ResourceLocation model, double dx, double dy, double dz) {
            this.modelParts.add(new ModelPart(model, null, dx, dy, dz));
            return this;
        }
        public Builder model(ResourceLocation model, @Nullable ResourceLocation activeModel, double dx, double dy, double dz) {
            this.modelParts.add(new ModelPart(model, activeModel, dx, dy, dz));
            return this;
        }

        /** Item used as icon/catalyst in JEI (lazy, items may not exist yet when definitions are built). */
        public Builder icon(Supplier<ItemStack> icon) {
            this.icon = icon;
            return this;
        }

        /**
         * Adds an internal fluid tank to this multiblock.
         *
         * @param capacity Capacity in millibuckets (1000 = 1 bucket).
         */
        public Builder fluidTank(int capacity) {
            if (capacity < 0) {
                throw new IllegalArgumentException("Fluid tank capacity cannot be negative");
            }

            this.fluidTankCapacity = capacity;
            return this;
        }

        public MultiblockDefinition build() {
            return new MultiblockDefinition(this);
        }
    }
}
