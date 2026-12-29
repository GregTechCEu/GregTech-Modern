package com.gregtechceu.gtceu.api.multiblock.state;

import com.gregtechceu.gtceu.api.multiblock.pattern.PatternSlice;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@NoArgsConstructor
public class BlockPatternState extends PatternState {

    // Only valid with a formed state
    @Setter
    @Getter
    protected List<PatternSlice> patternSlices = new ArrayList<>();
}
