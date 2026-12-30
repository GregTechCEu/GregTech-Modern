# Matching Predicate Multiblock

This example shows how to make sure all blocks of a certain type are the same type.

```java

public class MatchingPredicateMultiblock extends WorkableElectricMultiblockMachine {

    @Getter
    private ICoilType coilType = CoilBlock.CoilType.CUPRONICKEL;

    public MatchingPredicateMultiblock(BlockEntityCreationInfo info) {
        super(info);
    }

    @Override
    public void formStructure(String substructureName) {
        super.formStructure(substructureName);
        var cache = patternStates.get(substructureName).getCache(); // (1)!
        ICoilType coilType = null;
        for (var entry : cache.long2ObjectEntrySet()) {
            var state = entry.getValue().getBlockState();
            if (state.getBlock() instanceof CoilBlock coil) {
                if (GTCEuAPI.HEATING_COILS.containsKey(coil.coilType)) {
                    if (coilType == null) coilType = coil.coilType;
                    else {
                        if (coilType != coil.coilType) { // (2)!
                            patternStates.get(substructureName).setError(
                                    new CoilMatchingError(BlockPos.of(entry.getLongKey()), coilType, coil.coilType));
                            invalidateStructure(substructureName);
                            return;
                        }
                    }
                }
            }
        }
        if (coilType != null) {
            this.coilType = coilType; // (3)!
        }
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        List<IWidget> widgets = super.getWidgetsForDisplay(syncManager);

        var coilTierSyncHandler = syncManager.getOrCreateSyncHandler("coilTier",
                IntSyncValue.class,
                () -> new IntSyncValue(() -> this.coilType.getTier())); // (4)!
        widgets.add(
                Text.dynamic(() -> Component.literal( // (5)
                        "Coil tier: " + coilTierSyncHandler.getValue()
                )).asWidget());


        return widgets;
    }
}


```

1. The blockStates in the cache are the ones present in the multiblock 

2. If the coiltype differs from the one we already found, invalidate the structure, set a custom error and return

3. Set the field value according to the type of block in the structure

4. Sync the value of `coilTier` to the client

5. `dynamic(...)` so the text shows correctly when the sync value updates
