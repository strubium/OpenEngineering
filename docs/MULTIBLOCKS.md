# Multiblock system

Rectangular multiblocks with a GUI, custom (TESR) rendering and JSON recipes.
Written clean-room style: no Immersive Engineering code or assets were consulted.

## How it works
1. Right-click any block with the Engineer's Hammer. Every definition in `MultiblockRegistry` is tested around that block, in all 4 orientations (the one facing the player first).
2. On success every block becomes `openengie:multiblock_formed` (invisible, one block for all machines). Each position gets a `TileMultiblockPart` that remembers the original block; the master position gets a `TileMultiblockMaster`.
3. The master holds the inventory, ticks recipes, opens the GUI and renders the model. Hoppers/pipes can use *any* part (item capability is forwarded to the master; insert -> inputs/fuel, extract -> outputs).
4. Breaking any part (or Shift+hammer) restores all original blocks and drops the contents.

## Adding a machine
1. `ModMultiblocks.init()`:
```java
MultiblockRegistry.register(MultiblockDefinition.builder(new ResourceLocation(Tags.MOD_ID, "my_machine"), 3, 2, 3)
    .matcher((x, y, z, state) -> y == 0 ? state.getBlock() == ModBlocks.CONCRETE : state.getBlock() == ModBlocks.BLASTBRICK)
    .master(1, 0, 1).slots(2, 2).fuel(false)
    .model(new ResourceLocation(Tags.MOD_ID, "multiblock/my_machine"), 0, 0, 0)
    .build());
```
2. Model: `assets/openengie/models/item/multiblock/my_machine.json`.
   Author it as if the front faces NORTH, origin = min corner of the master block. JSON models may span -16..32 units around the origin; for bigger machines add several `.model(...)` parts with block offsets.
3. Lang: `multiblock.openengie.my_machine=My Machine`.
4. Recipes: `assets/openengie/multiblock_recipes/my_machine/*.json` (recipe type defaults to the multiblock id).

Local coordinates: x runs right (seen from the front), y up, z away from the front; (0,0,0) is front-left-bottom.

## Recipe JSON
```json
{
  "type": "openengie:alloy_kiln",
  "inputs":  [ { "type": "forge:ore_dict", "ore": "ingotCopper" }, { "item": "minecraft:iron_ingot", "count": 2 } ],
  "outputs": [ { "item": "openengie:constantan_ingot", "count": 2 } ],
  "time": 200
}
```
Files in `config/openengie/recipes/` are loaded after the jar and override recipes with the same path-id.
