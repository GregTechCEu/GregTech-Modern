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
    }

    @Override
    public void invalidateStructure(String substructureName) {
        super.invalidateStructure(substructureName);
        if (substructureName.equals("mySubstructurePatternName")) {
            substructurePresent = false;
            getPatternState(DEFAULT_STRUCTURE).setError( // (1)
                    new PatternStringError(Component.literal("Main pattern failing due to invalid substructure")));
            invalidateStructure(DEFAULT_STRUCTURE); // (2)
        }
    }


    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        List<IWidget> widgets = super.getWidgetsForDisplay(syncManager);

        var substructurePresentSyncField = syncManager.getOrCreateSyncHandler("substructurePresent",
                BooleanSyncValue.class,
                () -> new BooleanSyncValue(this::isSubstructurePresent)); // (3)
        widgets.add(
                Text.dynamic(() -> Component.literal( // (4)
                        "Substructure present: " + (substructurePresentSyncField.getValue() ? "True" : "False")
                )).asWidget());

        return widgets;
    }
}

```

1. Set the main structure to error as well with a custom warning 

2. Invalidate the main structure

3. Sync the value of `isSubstructurePresent` to the client

4. `dynamic(...)` so the text shows correctly when the sync value updates

