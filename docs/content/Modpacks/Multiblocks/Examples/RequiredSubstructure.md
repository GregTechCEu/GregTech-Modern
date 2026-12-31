# Required Substructures

This example shows how to unform the main multiblock if a required substructure isn't valid.

```java

public class RequiredSubstructure extends WorkableElectricMultiblockMachine {
    @Getter
    private boolean substructurePresent = false;

    public RequiredSubstructure(BlockEntityCreationInfo info) {
        super(info);
    }

    @Override
    public void formStructure(String substructureName) {
        super.formStructure(substructureName);
        if (substructureName.equals("mySubstructurePatternName")) {
            substructurePresent = true;
        }
        if (substructureName.equals(DEFAULT_STRUCTURE) && getPatternState("mySubstructurePatternName").hasErrors()) { // (1)!
            substructurePresent = false;
            getPatternState(DEFAULT_STRUCTURE).setError(
                    new PatternStringError(Component.literal("Main pattern failing due to invalid substructure")));
            invalidateStructure(substructureName);
        }
    }

    @Override
    public void invalidateStructure(String substructureName) {
        super.invalidateStructure(substructureName);
        if (substructureName.equals("mySubstructurePatternName")) {
            substructurePresent = false;
            getPatternState(DEFAULT_STRUCTURE).setError( // (2)!
                    new PatternStringError(Component.literal("Main pattern failing due to invalid substructure")));
            invalidateStructure(DEFAULT_STRUCTURE); // (3)!
        }
    }


    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        List<IWidget> widgets = super.getWidgetsForDisplay(syncManager);

        var substructurePresentSyncHandler = syncManager.getOrCreateSyncHandler("substructurePresent",
                BooleanSyncValue.class,
                () -> new BooleanSyncValue(this::isSubstructurePresent)); // (4)!
        widgets.add(
                Text.dynamic(() -> Component.literal( // (5)!
                        "Substructure present: " + (substructurePresentSyncHandler.getValue() ? "True" : "False")
                )).asWidget());

        return widgets;
    }
}

```

1. Since we don't guarantee the order structures are checked in, add a case for if main is checked after the substructure

2. Set the main structure to error as well with a custom warning 

3. Invalidate the main structure

4. Sync the value of `isSubstructurePresent` to the client

5. `dynamic(...)` so the text shows correctly when the sync value updates

