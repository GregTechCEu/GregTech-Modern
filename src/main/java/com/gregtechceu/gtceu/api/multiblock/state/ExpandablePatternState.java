package com.gregtechceu.gtceu.api.multiblock.state;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
public class ExpandablePatternState extends PatternState {

    // Only valid with a formed state
    @Getter
    @Setter
    private IntList bounds = new IntArrayList(new int[] { 0, 0, 0, 0, 0, 0 });
}
