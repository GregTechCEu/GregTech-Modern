# Exclusive Substructure

This example shows how to allow only one substructure to be formed at a time.

```java

public class ExclusiveSubstructure extends WorkableElectricMultiblockMachine {

    @Getter
    private String currentlyFormedStructure = null; // (1)!

    public ExclusiveSubstructure(BlockEntityCreationInfo info) {
        super(info);
    }

    @Override
    public void formStructure(String substructureName) {
        super.formStructure(substructureName);
        if (substructureName.equals(DEFAULT_STRUCTURE)) return;
        if (currentlyFormedStructure == null) currentlyFormedStructure = substructureName;
        else if (!currentlyFormedStructure.equals(substructureName)) invalidateStructure(substructureName);
    }

    @Override
    public void invalidateStructure(String substructureName) {
        super.invalidateStructure(substructureName);
        if (!substructureName.equals(currentlyFormedStructure)) return;
        currentlyFormedStructure = null;
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        List<IWidget> widgets = super.getWidgetsForDisplay(syncManager);

        var currentlyFormedStructureSyncHandler = syncManager.getOrCreateSyncHandler("currentlyFormedStructure",
                StringSyncValue.class,
                () -> new StringSyncValue(this::getCurrentlyFormedStructure)); // (2)!
        widgets.add(
                Text.dynamic(() -> Component.literal( // (3)!
                        "Substructure present: " + currentlyFormedStructureSyncHandler.getStringValue())).asWidget());

        return widgets;
    }
}


```


1. Store the name of the currently formed non-main substructure, or `null` if none are formed.

2. Sync the value of `currentlyFormedStructure` to the client.

3. `dynamic(...)` so the text shows correctly when the sync value updates.
