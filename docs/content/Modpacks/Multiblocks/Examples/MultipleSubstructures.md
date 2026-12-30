# Multiple Substructures

This example shows how to keep track of multiple substructures.

```java

public class MultipleSubstructure extends WorkableElectricMultiblockMachine {

    public MultipleSubstructure(BlockEntityCreationInfo info) {
        super(info);
    }

    private String getFormedStructureNames() {
        var joiner = new StringJoiner(", ");
        for (var name : getStructureNames()) { // (1)!
            if (getPatternState(name).isFormed()) {
                joiner.add(name);
            }
        }
        return joiner.toString();
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        List<IWidget> widgets = super.getWidgetsForDisplay(syncManager);

        var formedStructureNamesSyncHandler = syncManager.getOrCreateSyncHandler("formedStructureNames",
                StringSyncValue.class,
                () -> new StringSyncValue(this::getFormedStructureNames)); // (2)!
        widgets.add(
                Text.dynamic(() -> Component.literal( // (3)!
                        "Substructures present: " + formedStructureNamesSyncHandler.getValue())).asWidget());

        return widgets;
    }
}


```

1. Iterate through the structure names and check which states are formed.

2. Sync the value of `getFormedStructureNames` to the client.

3. `dynamic(...)` so the text shows correctly when the sync value updates.
