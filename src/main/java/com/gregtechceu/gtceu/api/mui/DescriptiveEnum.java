package com.gregtechceu.gtceu.api.mui;

import com.gregtechceu.gtceu.common.mui.GTMuiWidgets;

import net.minecraft.network.chat.Component;

/**
 * Interface for enums which are displayed as a set of options in a UI, and have components describing the various options.
 *
 * @see GTMuiWidgets.EnumRowBuilder#fromDescriptiveEnum(Class)
 */
public interface DescriptiveEnum {

    /**
     * Returns a title for this enum as a whole.
     * 
     * @return Title component.
     */
    Component getTitle();

    /**
     * Returns the name of this enum entry.
     * 
     * @return Name component.
     */
    Component getName();

    /**
     * Returns a description for this enum entry.
     * 
     * @return Description component.
     */
    Component getDescription();
}
