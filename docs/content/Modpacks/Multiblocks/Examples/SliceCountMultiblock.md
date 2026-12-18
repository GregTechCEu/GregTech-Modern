

```java

public class SliceMultiblock extends WorkableElectricMultiblockMachine {

    private int sliceCount = 0;

    public SliceMultiblock(BlockEntityCreationInfo info, RecipeLogic recipeLogic) {
        super(info, recipeLogic);
    }

    public SliceMultiblock(BlockEntityCreationInfo info) {
        super(info);
    }

    @Override
    public void formStructure(@NotNull String substructureName) {
        var patternState = getPatternState(substructureName);

        // TODO: pass along slice strategy info to the pattern state
        //sliceCount = patternState.

    }


}


}
```