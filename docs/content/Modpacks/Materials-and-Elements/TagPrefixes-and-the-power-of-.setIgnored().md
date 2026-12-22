---
title: TagPrefixes and .setIgnored()
---


# TagPrefixes And The Power Of `.setIgnored()`

## What is a TagPrefix?

TagPrefixes are GTCEu Modern's way of streamlining applying item and block tags to Materials, along with some other
functions. The `TagPrefix` class, available for use in startup and server scripts, contains a number of predefined
TagPrefixes that associate potentially everything from drill heads to flawless gemstones with a material.

A common and easy-to-understand example is `TagPrefix.ingot`, which associates with all Materials that have an
IngotProperty and thus an associated ingot item, including custom ones defined via KubeJS.  
TagPrefixes provide localization, item and block tagging, and influence many crafting recipes, and are integral to the
functioning of GTCEu's material definition system.

!!! tip "What TagPrefixes are there?"
A list of all available TagPrefixes can be found in GTCEu Modern's GitHub, in the class `TagPrefix`.


## What is `.setIgnored()`?

While trawling through GTCEu Modern's codebase, or simply by playing Minecraft, you may have noticed that GTCEu Modern
treats some vanilla materials differently. For example, iron ingots are a vanilla item, yet GTCEu Modern does not create
a duplicate iron ingot, as its Material definition would suggest it is meant to do.

Instead, the GTCEu Modern Material entry for iron treats the vanilla iron ingot as the material's ingot, and thus
produces no duplicates.  
This functionality is governed by TagPrefixes, and can also be harnessed by packmakers for their own custom items, or
when writing compatibility between GTCEu Modern and another mod.


## Okay, but how do I use this?

This functionality can be leveraged in the material modification event, which is a startup event.
The material modification event occurs in Minecraft's boot sequence after Material registration is finalized, but before
the Material registry is closed; you won't be able to define any new Materials using it.

The following calls are available for each TagPrefix:

- `.setIgnored()` with one input parameter:  
  Takes a `Material` as input and prevents GTCEu from associating that specific TagPrefix with that Material.
- `.setIgnored()` with two input parameters:
  Only works for tag prefixes which generate items and not blocks.
  Takes a `Material` and an `Item` or `Holder<Item>` as input;
  causes GTCEu to treat the passed `Item` as whatever item the TagPrefix would have originally generated for the
  Material. Multiple items may also be passed to perform the action on multiple items at once.
- `.setIgnoredBlock()` with two input parameters:  
    Only works for tag prefixes which generate blocks.
    Takes a `Material` and an `Block` or `Holder<Block>` as input;
    causes GTCEu to treat the passed `Block` as whatever block the TagPrefix would have originally generated for the
    Material. Multiple blocks may also be passed to perform the action on multiple items at once.
- `.removeIgnored()`:  
  Takes a `Material` as input and re-enables generation of the item associated with the TagPrefix for that material.

A more illustrative example, using some Applied Energistics 2 items:

=== "Java"
    ```java title="CommonEventListeners.java"
    @SubscribeEvent
    public static void materialModification(PostMaterialEvent event) {
        TagPrefix.gemChipped.setIgnored(AddonMaterials.FLUIX_CRYSTAL);// (2)
        TagPrefix.rock.setIgnoredBlock(AddonMaterials.SKY_STONE, AEBlocks.SKY_STONE_BLOCK); // (3)
        TagPrefix.ingot.get().removeIgnored(GTMaterials.Iron);// (4)
    }
    ```
=== "JavaScript"

    ```js title="setignored_usage_example.js"
    const AEBlocks = Java.loadClass("appeng.core.definitions.AEBlocks")

    GTCEuStartupEvents.materialModification(event => { // (1)
        TagPrefix.gemChipped.setIgnored(GTRegistries.MATERIALS.get(GTCEu.id("fluix_crystal"))) // (2)
        TagPrefix.rock.setIgnoredBlock(GTRegistries.MATERIALS.get(GTCEu.id("sky_stone")), AEBlocks.SKY_STONE_BLOCK) // (3)
        TagPrefix.ingot.get().removeIgnored(GTMaterials.Iron.get()) // (4)
    })
    ```

1. This event has no methods such as `event.create()`, as it is not intended to be used to create anything, only tweak
   pre-existing Material associations. In fact, this event has no accessible methods whatsoever.
2. This call prevents GTCEu Modern from creating a chipped gem variant of the custom `fluix_crystal` Material.
3. This call makes GTCEu Modern associate AE2's Sky Stone block as a rock type (like vanilla stone is associated with
   the GTCEu Modern stone `Material`) with the custom `sky_stone` Material. It may be necessary to manually load
   whatever data definition class contains the `ItemLike` you wish to associate with your `Material`, depending on how
   the mod's author has provided KubeJS access to the mod's classes.
4. This call makes GTCEu Modern de-associate vanilla iron ingots from GTCEu Modern's iron Material entry, causing it to
   generate a duplicate iron ingot.

The `Material` for which you are adjusting the TagPrefix must be registered in GTCEu Modern's material registry; if this
material is custom, this is done using `GTCEuStartupEvents.registry()`, as depicted in these docs.


## What about fluids?

Fluids are treated differently to items, their inclusion in a material is a property rather than a TagPrefix or MaterialFlag. 
This makes replacing the fluid of a material with a fluid that you or another mod have created require a different approach than setIgnored. 
The way to do this is using `GTFluids.handleNonMaterialFluids()` which can be found in the [``GTFluids`` class](https://github.com/GregTechCEu/GregTech-Modern/blob/1.21/src/main/java/com/gregtechceu/gtceu/common/data/GTFluids.java)

`GTFluids.handleNonMaterialFluids()` takes in a `Material` and a `Fluid` or `Supplier<Fluid>` to replace the liquid of the material with the provided fluid.
Assure that the material is registered with a liquid before attempting to replace it with your new fluid. An example is below.

!!! note "This may differ!"
    Depending on the way your fluid is registered you may need to change how you pass the `Fluid` argument, check how it is registered in the mod you are working with.

    ```java title="ExampleMaterials.java"
    public static void register() {
        GLUGG_BRINE = REGISTRATE.material("glugg_brine", builder -> builder.liquid(new FluidBuilder()));
    }

    @SubscribeEvent
    public static void modifyMaterials(PostMaterialEvent event) {
        GTFluids.handleNonMaterialFluids(GLUGG_BRINE.value(), () -> PVFluidRegistry.BRINE_FLUID_SOURCE.get());
    }
    ```
