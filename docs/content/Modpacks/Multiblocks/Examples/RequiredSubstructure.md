

```java

public class RequiredSubstructure extends WorkableElectricMultiblockMachine {
    @Getter
    private boolean substructurePresent = false;

    public RequiredSubstructure(BlockEntityCreationInfo info, RecipeLogic recipeLogic) {
        super(info, recipeLogic);
    }

    public RequiredSubstructure(BlockEntityCreationInfo info) {
        super(info);
    }

    @Override
    public void formStructure(@NotNull String substructureName) {
        super.formStructure(substructureName);
        var patternState = getPatternState(substructureName);
        if (substructureName.equals("mySubstructurePatternName") && patternState.hasErrors()) { // (1)
            substructurePresent = false;
            getPatternState(DEFAULT_STRUCTURE).setError( // (2)
                    new PatternStringError(Component.literal("Main pattern failing due to invalid substructure")));
            invalidateStructure(DEFAULT_STRUCTURE); // (3)
        }
    }

    @Override
    public void buildMainUI(ParentWidget<?> mainWidget, PosGuiData guiData, PanelSyncManager syncManager, UISettings settings) {
        var substructurePresentSyncField = syncManager.getOrCreateSyncHandler("substructurePresent",
                BooleanSyncValue.class,
                () -> new BooleanSyncValue(this::isSubstructurePresent));
        mainWidget.child(
                Text.of(
                        Component.literal(
                                (substructurePresentSyncField.getValue() ? "True" : "False")))
                        .asWidget());
    }
}

```

