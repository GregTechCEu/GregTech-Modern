


```java

public class SimplePredicateMultiblock extends WorkableElectricMultiblockMachine {

    @SyncToClient
    @Getter
    private ICoilType coilType = CoilBlock.CoilType.CUPRONICKEL; // (1)
    @SyncToClient
    @Getter
    private int coilTier = 1; // (8)

    public SimplePredicateMultiblock(BlockEntityCreationInfo info, RecipeLogic recipeLogic) {
        super(info, recipeLogic);
    }

    public SimplePredicateMultiblock(BlockEntityCreationInfo info) {
        super(info);
    }

    @Override
    public void formStructure(@NotNull String substructureName) {
        super.formStructure(substructureName);
        var cache = patternStates.get(substructureName).getCache(); // (2)
        ICoilType coilType = null; // (3)
        for (var entry : cache.long2ObjectEntrySet()) {
            var state = entry.getValue().getBlockState();
            if (state.getBlock() instanceof CoilBlock coil) {
                if (GTCEuAPI.HEATING_COILS.containsKey(coil.coilType)) {
                    if (coilType == null) coilType = coil.coilType; // (4)
                    else {
                        if (coilType != coil.coilType) { // (5)
                            patternStates.get(substructureName).setError(
                                    new CoilMatchingError(BlockPos.of(entry.getLongKey()), coilType, coil.coilType));
                            invalidateStructure(substructureName); // (6)
                            return; // (7)
                        }
                    }
                }
            }
        }
        if (coilType != null) {
            this.coilType = coilType;
            this.coilTier = coilType.getTier();
            getSyncDataHolder().markClientSyncFieldDirty("coilType");
            getSyncDataHolder().markClientSyncFieldDirty("coilTier");
        }
    }

    @Override
    public void buildMainUI(ParentWidget<?> mainWidget, PosGuiData guiData, PanelSyncManager syncManager,
                            UISettings settings) {

        // TODO UI for seeing the data value on client side
    }
}


```