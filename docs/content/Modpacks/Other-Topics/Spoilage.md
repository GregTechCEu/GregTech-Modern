---
title: Spoilage
---

**Spoilage** is a mechanic that allows items to *spoil*.<br>
Spoilable items spoil based on the amount of ticks that passed from their creation,
or, more specifically, from one of these events (due to Minecraft's limitations):

- The item is in a block exposing an item handler capability (`Capabilities.ItemHandler.BLOCK`) that implements `IItemHandlerModifiable`
- The item is in an entity exposing an item handler capability (`Capabilities.ItemHandler.ENTITY`) that implements `IItemHandlerModifiable`
- The item was crafted in a GregTech recipe
- The item was crafted in a crafting table
- The item was in a player's inventory for at least 1 tick
- The item was dropped
- `SpoilUtils.update(ItemStack, SpoilContext)` was called

By default, all blocks with item handlers will be updated by the spoilage handler. To blacklist a block from being updated, call `BlockSpoilTicker.blacklistBlockClass(Class)`.
By default, all AE2 blocks are blacklisted.

The whole spoilage system can be disabled with the `spoilage` option in `config/gtceu-early.properties` (requires a restart).
You can check whether it is enabled with `SpoilUtils.spoilageEnabled()`.

If you want to make an item spoil, you need to attach the `ISpoilableItem` capability to it.
Please note that the spoilage timer still decrements even if the stack is in an unloaded chunk.


### Adding spoilable behaviour

Spoilage behavior for an item is defined using the `SpoilableItemBehavior` class.

Spoilable data is attached as a [Data Map](https://docs.neoforged.net/docs/1.21.1/resources/server/datamaps/) to the item registry.

The spoilage behavior for an item consists of two components:

- A `SpoilDurationProvider` that calculates how long an item will stay fresh for.
- One or multiple `SpoilResultProvider`(s), which determine what happens when the item spoils.

GT has the following spoilage providers by default:

- `ConstantSpoilDuration`: `SpoilDurationProvider` that simply makes the stack spoil after a specific number of ticks.
- `ItemSpoilResult`: a `SpoilResultProvider` that replaces the spoiling item stack with a new item stack.
- `EntitySpoilResult`: a `SpoilResultProvider` that spawns entities when the item spoils.

#### Datamap generation via Java Datagen 

The following code shows an example of generating datamaps using Registrate.
For an example using normal NeoForge datagen without registrate, see the [NeoForge docs](https://docs.neoforged.net/docs/1.21.1/resources/server/datamaps/#data-generation)

```java title="AddonDataMapsProvider.java"
public class AddonDataMapsProvider {

    public static void init(RegistrateDataMapProvider provider) {

        DataMapProvider.Builder<SpoilableItemBehavior, Item> spoilables = provider.builder(GTDataMaps.SPOILABLE_BEHAVIOR);

        spoilables.add(AddonItems.CUSTOM_SPOILABLE, SpoilableItemBehavior.builder()
                .ticks(20 * 60) // How long the item should stay fresh for in ticks
                .result(Items.DRAGON_EGG, 3) // Adds an item result to this spoilable, which will convert the stack to dragon eggs with a 3x multiplier.
                .entityResult(EntityType.PIG.builtInRegistryHolder(), 3) // Adds an entity result to this spoilable, which will spawn 3 pigs.
                .build(),
                false); // If this datamap entry should replace an existing one from another mod. Data load conditions can also be passed as additional arguments.
    }

}
```

Remember to initialise the data generator somewhere in your mod's initialisation:

```java
public class MyMod {
    
    public static final String MOD_ID = "my_mod";

    public static final GTRegistrate REGISTRATE = GTRegistrate.create(MyMod.MOD_ID);

    public MyMod(IEventBus modBus, FMLModContainer container) {
        REGISTRATE.addDataGenerator(ProviderType.DATA_MAP, AddonDataMapsProvider::init);
    }
}
```

#### Datamap definition using JSON/KubeJS

See the [NeoForge docs](https://docs.neoforged.net/docs/1.21.1/resources/server/datamaps/#json-structure) for more information about the datamap JSON structure.

To define a spoilable using JSON, create a file at `data/gtceu/data_maps/item/spoilable_behavior.json`:
!!! note "resource path"
    The file must be _exactly_ at the specified path to be loaded. You cannot change the namespace to your own!

```json5 title="spoilable_behavior.json"
{
    "values": {
        "my_mod:custom_spoilable": { // The item ID to add spoilable behavior to. May also be a tag.
            "duration": 10, // The number of ticks until the item should spoil, or a custom spoilable duration provider object.
            "results": [
                {
                    // Adds an item result to this spoilable, which will convert the stack to dragon eggs with a 3x multiplier. 
                    "type": "gtceu:item", 
                    "item": {
                        "count": 3,
                        "id": "minecraft:dragon_egg"
                    }
                    // A custom item modifier can also be added.
                    // "modifier": {} 
                },
                {
                    // Adds an entity result to this spoilable, which will spawn 3 pigs.
                    "type": "gtceu:entity",
                    "count": 3,
                    "entity_type": "minecraft:pig"
                }
            ]
        }
    }
}
```

To define a datamap using KubeJS, listen to the `ServerEvents.generateData` event:

```js
ServerEvents.generateData("after_mods", event => {

    const $GT_DATA_MAPS = Java.loadClass('com.gregtechceu.gtceu.common.data.GTDataMaps')

    event.dataMap('gtceu:spoilable_behavior', map => {
    map.add($GT_DATA_MAPS.SPOILABLE_BEHAVIOR, { // The item ID to add spoilable behavior to. May also be a tag.
        duration: 10, // The number of ticks until the item should spoil, or a custom spoilable duration provider object.
        results: [
            {
                // Adds an item result to this spoilable, which will convert the stack to dragon eggs with a 3x multiplier. 
                type: "gtceu:item",
                item: {
                    count: 3,
                    id: "minecraft:dragon_egg"
                },
                // A custom loot item function can also be added.
                // modifier: {} 
            },
            {
                // Adds an entity result to this spoilable, which will spawn 3 pigs.
                type: "gtceu:entity",
                count: 3,
                entity_type: "minecraft:pig"
            }
        ]
    })
  })
})
```

#### Behavior builder

The `SpoilableItemBehavior.Builder` class provides a builder for creating spoilable behavior.

It has the following methods:

- `.ticks(long)`
  Used to specify ticks until spoiled.
- `.duration(SpoilDurationProvider)`
  Used to specify a custom `SpoilDurationProvider`, which allows for advanced logic when calculating how long an item should remain fresh for.
  Custom SpoilDurationProviders must be registered to the `gtceu:spoil_duration_provider_type` registry on startup.
- `.result(ItemStack)`
  Used to specify the result item stack.
- `.result(ItemLike)`
  Used to specify the result item.
- `.result(ItemLike, int)`
  Used to specify the result item and count.
- `.entityResult(Holder<EntityType<?>>)`
  Used to add an entity result.
- `.entityResult(Holder<EntityType<?>>, int)`
  Used to add an entity result that spawns more than one entity.
- `.result(SpoilResultProvider)`
  Used to specify a custom `SpoilResultProvider`, which allows for advanced logic when calculating the spoilage result.
  Custom SpoilResultProviders must be registered to the `gtceu:spoil_result_provider_type` registry on startup.

### SpoilContext
A `SpoilContext` is an object that represents the environment in which an item spoils.
It may contain:

- Nothing, if the environment is unavailable.
- A block (contains `Level` and `BlockPos`)
- An entity, usually a player (contains `Level`, `BlockPos`, `Entity`)

The `SpoilContext` must also have a way to set the result stack, typically by setting the slot in the handler where the stack is located.

This info is used to spawn entities when the item spoils, or do something more complex.

### SpoilUtils
`SpoilUtils` is a utility class with some static methods for updating items and blocks:

- `update`
    makes an item start spoiling with the specified `SpoilContext`
- `updateBlock`
    updates all items in any found `IItemHandler` capabilities of the specified block,
    the `SpoilContext` is generated automatically

!!! example
    ```java
    public class Example {
             
        public void getAndSetValuesAndStuff(ItemStack stack) {
            ISpoilableItem spoilable = GTCapabilityHelper.getSpoilable(stack);
            // If spoilable is null, it means the stack cannot spoil
            if (spoilable != null) {
                // Get amount of ticks until a completely fresh stack spoils
                long totalTicks = spoilable.getSpoilTicks();
                // Get amount of ticks until this stack spoils (may be more than the previous value in some cases)
                long ticksRemaining = spoilable.getTicksUntilSpoiled();
                // Get the stack this stack spoils into (simulate = true, so no entities are spawned)
                ItemStack spoilResult = spoilable.getSpoilResult(SpoilContext.EMPTY, 0, true);
                // Get whether this stack should START spoiling
                boolean shouldStartSpoiling = spoilable.shouldSpoil();
                // Set the amount of ticks until this stack spoils (may be more than spoilable.getSpoilTicks())
                spoilable.setTicksUntilSpoiled(12345);
                // Freeze the spoiling progress of this stack
                spoilable.freezeSpoiling();
                // Unfreeze the spoiling progress of this stack
                spoilable.unfreezeSpoiling();
            }
        }
        
        public void makeStackStartSpoiling(ItemStack stack, Level level, BlockPos pos, IItemHandlerModifiable handler, int slot) {
            // If for some reason the stack still hasn't started spoiling, you can start the spoiling progress using this
            // That may happen if it is the result of a non-GT recipe and not a crafting result for example
            SpoilUtils.update(stack, new SpoilContext(level, pos, handler, slot));
        }
    }
    ```

!!! warning "Items may spoil in other mods' filters (even if they are phantom slots)."

### Frozen stacks

To freeze a stack's spoiling progress, you can use `spoilable.freezeSpoiling()`, and `spoilable.unfreezeSpoiling()`
to unfreeze. While frozen, the stack stores its remaining time in place of its creation time,
so its freshness does not change, and spoiling resumes from that value when it is unfrozen.
Currently, a stack is frozen only if it is in a phantom slot (in a GregTech filter).
!!! warning "`ItemHandlerHelper.insertItemStacked` behaviour is different for spoilables"

    Before comparing data components, `ItemHandlerHelper.insertItemStacked` calls `SpoilUtils.mergeSpoilables`:

    - If neither stack is frozen, **their spoiling progress (creation tick) is averaged, weighted by stack size, and written to both stacks** before the equality check
    - If either stack is frozen, nothing is modified, so a frozen and a non-frozen stack will not stack

    If you need to compare two stacks while ignoring all spoilage-related data (e.g. for filtering), use `SpoilUtils.isSameItemSameComponentsIgnoringSpoilable(a, b)`.
    **Please prevent the player from having direct access to frozen stacks, as they could use them to bypass the spoiling system entirely.**

### Spoilables in recipes

If a GT recipe that does not have spoilable ingredients outputs a spoilable, it is outputted at full freshness.
If a GT recipe that has spoilable ingredients outputs a spoilable, it outputs it at the freshness level equal to the average
freshness of the ingredients. This can be overridden by setting `keepSpoilingProgress` (a parameter of the GTRecipe) to `false`.
<br><br>
Results of crafts in a crafting table are always outputted fully fresh.

!!! note

    Items will spoil in machine inputs, and there's no way to automatically remove items from inputs.
