---
title: Spoilage
---

**Spoilage** is a mechanic that allows items to *spoil*.<br>
Spoilable items spoil based on the amount of ticks that passed from their creation,
or, more specifically, from one of these events (due to Minecraft's limitations):

- The item is in a block entity exposing an `IItemHandlerModifiable` capability (if the block entity is not blacklisted for spoilage updates)
- The item is in an entity exposing an `IItemHandlerModifiable` capability (if the entity is whitelisted for spoilage updates)
- The item was crafted in a GregTech recipe
- The item was crafted in a crafting table
- The item was in a player's inventory for at least 1 tick
- The item was dropped
- `SpoilUtils.update(ItemStack, SpoilContext)` was called

By default, all block entities with item handlers will be updated by the spoilage handler. 
To blacklist a block entity class (and it's subclasses) from being updated, call `SpoilUtils.blacklistBlockEntityClass(Class)`.
By default, all AE2 block entities are blacklisted.

By default, only item entities will be have spoilage updates. 
To whitelist an entity class (and it's subclasses) for spoilage updates, call `SpoilUtils.whitelistEntityClass(Class)`

The whole spoilage system can be disabled with the `spoilage` option in `config/gtceu-early.properties` (requires a restart).
You can check whether it is enabled with `SpoilUtils.spoilageEnabled()`.

If you want to make an item spoil, you need to attach the `ISpoilableItem` capability to it.
Please note that the spoilage timer still decrements even if the stack is in an unloaded chunk.

### SpoilContext
A `SpoilContext` is an object that represents the environment in which an item spoils.
It may contain:

- Nothing, if the environment is unavailable.
- A block (contains `Level` and `BlockPos`)
- An entity, usually a player (contains `Level`, `BlockPos`, `Entity`)

The `SpoilContext` must also have a way to set the result stack, typically by setting the slot in the handler where the stack is located.

This info is used to spawn entities when the item spoils, or do something more complex.
The `SpoilableBehavior.builder()` can accept a function as a `result`, so you can do whatever you want there :)

### SpoilableBehavior
`SpoilableBehavior` is a helper class used to make items spoilable.

`SpoilableBehavior` builders can be obtained from a `RegisterSpoilablesEvent` and are used to create behaviors, currently they have the following methods:

- `.ticks(long)`
    used to specify ticks until spoiled
- `.ticks(ToLongFunction<ItemStack>)`
    used to specify a ticks until spoiled value that may depend on the stack itself, for example having more items in the stack may make it spoil slower
- `.result(ItemLike)`
    used to specify the resulting item
- `.result(ItemStack)`
    used to specify the resulting stack (may have NBT, but not count)
- `.result(Function<ItemStack, ItemStack>)`
    used to specify the resulting stack that may depend on the original stack
- `.result(EntityType<? extends Mob>)`
    used to specify the mob into which the item will spoil (it can still spoil into an item as well, but the item has to be specified first)
- `.result(Supplier<? extends EntityType<? extends Mob>>`
    same as `.result(EntityType<? extends Mob>)`, exists for convenience
- `.result(SpoilResultProvider)`
    used to specify a result function ((`ItemStack`, `SpoilContext`, `ticksOverdue`, `simulate`) -> `ItemStack`) for custom spoiling logic
- `.multiplyResult(int)`
    multiply all previously specified results (spoil into multiple items, spawn multiple mobs, etc.)
- `.tooltip(Component)`
    used to specify things to show in `Spoils into: ...` in the tooltip
- `.tooltip(Function<ItemStack, Component>)`
    same as `.tooltip(Component)`, but can depend on the stack

To attach a `SpoilableBehavior` to an item, you can use the `attachTo(ItemLike)` method.
It can be chained if you want to make multiple items spoil using the same behavior.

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
            
        // Make diamonds spoil into dirt and a dragon in 100 seconds, apples into jigsaws in 35 seconds
        @SubscribeEvent
        public static void attachSpoilables(RegisterSpoilablesEvent event) {
            event.getBuilder()
                    .ticks(20*100)
                    .result(Items.DIRT)
                    .result(EntityType.ENDER_DRAGON)
                    .build().attachTo(Items.DIAMOND);
            event.getBuilder()
                    .ticks(20*35)
                    .result(Items.JIGSAW)
                    .build().attachTo(Items.APPLE);
        }
        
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
!!! warning "`ItemHandlerHelper.canItemStacksStack` behaviour is different for spoilables"

    Before comparing NBT, `ItemHandlerHelper.canItemStacksStack` (and `canItemStacksStackRelaxed`) calls `SpoilUtils.mergeSpoilables`:

    - If neither stack is frozen, **their spoiling progress (creation tick) is averaged, weighted by stack size, and written to both stacks** before the equality check
    - If either stack is frozen, nothing is modified, so a frozen and a non-frozen stack will not stack

    If you need to compare two stacks while ignoring all spoilage-related NBT (e.g. for filtering), use `SpoilUtils.isSameItemSameTagsSpoilable(a, b)`.
    **Please prevent the player from having direct access to frozen stacks, as they could use them to bypass the spoiling system entirely.**

### Spoilables in recipes

If a GT recipe that does not have spoilable ingredients outputs a spoilable, it is outputted at full freshness.
If a GT recipe that has spoilable ingredients outputs a spoilable, it outputs it at the freshness level equal to the average
freshness of the ingredients. This can be overridden by setting `keepSpoilingProgress` (a parameter of the GTRecipe) to `false`.
<br><br>
Results of crafts in a crafting table are always outputted fully fresh.

!!! note

    Items will spoil in machine inputs, and there's no way to automatically remove items from inputs.
