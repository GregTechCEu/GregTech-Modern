package com.gregtechceu.gtceu.api.multiblock.state;

import it.unimi.dsi.fastutil.ints.IntList;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
public class ExpandablePatternState extends PatternState {

    @Getter
    @Setter
    private IntList bounds;
}
