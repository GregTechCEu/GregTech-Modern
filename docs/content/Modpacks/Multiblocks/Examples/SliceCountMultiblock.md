# Slice Count Multiblock

This example shows how to use the slice count of a `BlockPattern`-based multiblock (like a Distillation Tower) in your multiblock code. In this example it gets displayed in the UI.

```java

public class SliceMultiblock extends WorkableElectricMultiblockMachine {

    public SliceMultiblock(BlockEntityCreationInfo info, RecipeLogic recipeLogic) {
        super(info, recipeLogic);
    }

    private String getSliceCounts(){
        var slices = ((BlockPatternState)this.getDefaultPatternState()).getPatternSlices(); // (1)!
        var joiner = new StringJoiner(", ");
        for(var slice : slices){
            joiner.add(String.valueOf(slice.getActualRepeats()));
        }
        return joiner.toString();
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        BooleanSyncValue isFormed = syncManager.getOrCreateSyncHandler("isFormed", BooleanSyncValue.class,
                () -> new BooleanSyncValue(this::isFormed));
        StringSyncValue sliceNumbers = syncManager.getOrCreateSyncHandler("sliceCountString", StringSyncValue.class,
                () -> new StringSyncValue(this::getSliceCounts)); // (2)!
        var widgets = super.getWidgetsForDisplay(syncManager);
        widgets.add(Text.dynamic(() -> Component.literal("Total slices: " + sliceNumbers.getStringValue())).asWidget()
                .setEnabledIf($ -> isFormed.getBoolValue())); // (3)!
        return widgets;
    }
}
```

1. Retrieve the amount of pattern slices from the multiblock's main structure's pattern state.

2. Sync the slice count string from the server to the client.

3. Add a widget displaying the text to the list of widgets in the multiblock UI, only displaying if the multiblock is formed.

!!! Note
    This will only work for a multiblock which uses a `BlockPattern`, ideally with repeatable slices, like the Distillation Tower.