# Optional Substructures

This example shows how to change multi logic / UI based on whether a substructure is present.

```java

public class OptionalSubstructure extends WorkableElectricMultiblockMachine {

    @Getter
    private boolean substructurePresent = false;

    public OptionalSubstructure(BlockEntityCreationInfo info) {
        super(info);
    }

    @Override
    public void formStructure(String substructureName) {
        super.formStructure(substructureName);
        if (substructureName.equals("mySubstructurePatternName")) {
            substructurePresent = true;

            // any logic here is done if the substructure is present
        }
    }

    @Override
    public void invalidateStructure(String substructureName) {
        super.invalidateStructure(substructureName);
        if (substructureName.equals("mySubstructurePatternName")) {
            substructurePresent = false;
            
            // logic for when the substructure that WAS present no longer is 
        }
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        List<IWidget> widgets = super.getWidgetsForDisplay(syncManager);

        var substructurePresentSyncHandler = syncManager.getOrCreateSyncHandler("substructurePresent",
                BooleanSyncValue.class,
                () -> new BooleanSyncValue(this::isSubstructurePresent)); // (1)!
        widgets.add(
                Text.dynamic(() -> Component.literal( // (2)!
                        "Substructure present: " + (substructurePresentSyncHandler.getValue() ? "True" : "False")
                )).asWidget());

        return widgets;
    }
}


```

1. Sync the value of `isSubstructurePresent` to the client

2. `dynamic(...)` so the text shows correctly when the sync value updates
