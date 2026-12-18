

```java

public class OptionalSubstructure extends WorkableElectricMultiblockMachine {

    @Getter
    private boolean substructurePresent = false; // (1)

    public SliceMultiblock(BlockEntityCreationInfo info, RecipeLogic recipeLogic) {
        super(info, recipeLogic);
    }

    public SliceMultiblock(BlockEntityCreationInfo info) {
        super(info);
    }

    @Override
    public void formStructure(@NotNull String substructureName) {
        super.formStructure(substructureName);
        if (substructureName.equals("mySubstructurePatternName")) {
            substructurePresent = true; // (2)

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
    public void buildMainUI(ParentWidget<?> mainWidget, PosGuiData guiData, PanelSyncManager syncManager, UISettings settings) {
        var substructurePresentSyncField = syncManager.getOrCreateSyncHandler("substructurePresent",
                BooleanSyncValue.class,
                () -> new BooleanSyncValue(this::isSubstructurePresent)); // (3)
        mainWidget.child(
                Text.of(
                                Component.literal(
                                        (substructurePresentSyncField.getValue() ? "True" : "False"))) // (4)
                        .asWidget());
    }
}


```