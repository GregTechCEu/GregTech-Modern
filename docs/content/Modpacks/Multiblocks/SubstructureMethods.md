# Substructure Methods
Here we will describe commonly used (sub)structure methods and concepts you can use in your multiblock logic.

## Concepts
- A `PatternState` holds the current information about everything related to a multiblock structure's formation, including if it's formed and the list of errors.
- An `IBlockPattern` describes a pattern that can be used to check if a structure is formed in the world. It can either be a `BlockPattern` for "normal" multiblocks with layers, or an `ExpandablePattern` for patterns like the cleanroom that can expand in multiple directions.
- A multiblock has a map of `structureName -> patternState` to store the information about the (sub)structures of the multiblock.
- A multiblock has a static (global) map of `multiblockMachineDefinition -> structureName -> IBlockPattern` to store the patterns.
- The multiblock's main structure is called `DEFAULT_STRUCTURE` or `"main"`

## Methods
### [MultiblockControllerMachine.java](https://github.com/GregTechCEu/GregTech-Modern/blob/1.20.1/src/main/java/com/gregtechceu/gtceu/api/machine/multiblock/MultiblockControllerMachine.java)
- #### `public void checkAndFormStructure()`
This method iterates through all the structures, checks if they are valid. If not, it calls `checkStructurePattern(structureName)`. Then, if the substructure's patternState is now valid, it calls `formStructure(structureName)`.  
Call this when you want to force a structure check.

- #### `public void invalidateMainStructure()`
Invalidates the main structure, see `invalidateStructure(String name)`  

- #### `public void invalidateAllStructures()`
Invalidates the all structures, see `invalidateStructure(String name)`

- #### `public void invalidateStructure(String name)`
TODO

- #### etc, add other methods here
TODO

### [PatternState.java](https://github.com/GregTechCEu/GregTech-Modern/blob/1.20.1/src/main/java/com/gregtechceu/gtceu/api/multiblock/pattern/PatternState.java)
TODO
