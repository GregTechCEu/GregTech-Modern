# Expandable Bounds Multiblock

This example shows how to use the bounds of an `ExpandablePattern`-based multiblock (like a Cleanroom) in your multiblock code. In this example it gets displayed in the UI.

```java

public class ExpandableBoundsMultiblock extends WorkableElectricMultiblockMachine {

    public ExpandableBoundsMultiblock(BlockEntityCreationInfo info, RecipeLogic recipeLogic) {
        super(info, recipeLogic);
    }

    private String getBoundsString(){
        if (!isFormed()) return "";
        var bounds = ((ExpandablePatternState)this.getDefaultPatternState()).getBounds(); // (1)!
        var joiner = new StringJoiner(", ");
        for(var bound : bounds){
            joiner.add(String.valueOf(bound));
        }
        return joiner.toString();
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        BooleanSyncValue isFormed = syncManager.getOrCreateSyncHandler("isFormed", BooleanSyncValue.class,
                () -> new BooleanSyncValue(this::isFormed));
        StringSyncValue boundsString = syncManager.getOrCreateSyncHandler("boundsString", StringSyncValue.class,
                () -> new StringSyncValue(this::getBoundsString)); // (2)!
        var widgets = super.getWidgetsForDisplay(syncManager);
        widgets.add(Text.dynamic(() -> Component.literal("Multiblock bounds: " + boundsString.getStringValue())).asWidget()
                .setEnabledIf($ -> isFormed.getBoolValue())); // (3)!
        return widgets;
    }
}
```

1. Retrieve the bounds the structure was formed with from the multiblock's main structure's pattern state.

2. Sync the bounds string from the server to the client.

3. Add a widget displaying the text to the list of widgets in the multiblock UI, only displaying if the multiblock is formed.

!!! Note 
    This will only work for a multiblock which uses an `ExpandablePattern`, like the Cleanroom and the Charcoal Pile Igniter.