package com.gregtechceu.gtceu.api.item;

import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import com.gregtechceu.gtceu.api.capability.IElectricItem;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.DustProperty;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.ToolProperty;
import com.gregtechceu.gtceu.api.data.chemical.material.stack.MaterialEntry;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.item.capability.ElectricItem;
import com.gregtechceu.gtceu.api.item.component.ElectricStats;
import com.gregtechceu.gtceu.api.item.component.IComponentCapability;
import com.gregtechceu.gtceu.api.item.datacomponents.AoESymmetrical;
import com.gregtechceu.gtceu.api.item.datacomponents.GTTool;
import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.api.item.tool.IGTToolDefinition;
import com.gregtechceu.gtceu.api.item.tool.TreeFellingHelper;
import com.gregtechceu.gtceu.api.item.tool.behavior.IToolBehavior;
import com.gregtechceu.gtceu.api.item.tool.behavior.IToolUIBehavior;
import com.gregtechceu.gtceu.api.mui.GTGuiScreen;
import com.gregtechceu.gtceu.api.sound.SoundEntry;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTToolBehaviors;
import com.gregtechceu.gtceu.common.data.item.GTDataComponents;
import com.gregtechceu.gtceu.common.item.datacomponents.ResolvableItemEnchantments;
import com.gregtechceu.gtceu.config.ConfigHolder;
import com.gregtechceu.gtceu.data.recipe.VanillaRecipeHelper;
import com.gregtechceu.gtceu.utils.GTUtil;
import com.gregtechceu.gtceu.utils.lang.FormattingUtil;
import com.gregtechceu.gtceu.utils.lang.GTCommonComponents;

import net.minecraft.ChatFormatting;
import net.minecraft.core.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.*;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.ItemAbility;

import brachy.modularui.api.IUIHolder;
import brachy.modularui.factory.PlayerInventoryGuiData;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.screen.ModularScreen;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.PanelSyncManager;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.stream.Collectors;

import static com.gregtechceu.gtceu.api.item.tool.ToolHelper.*;
import static com.gregtechceu.gtceu.data.recipe.generated.ToolRecipeHandler.powerUnitItems;

public interface IGTTool extends IUIHolder<PlayerInventoryGuiData<?>>, ItemLike {

    GTToolType getToolType();

    Material getMaterial();

    boolean isElectric();

    int getElectricTier();

    Tier getTier();

    IGTToolDefinition getToolStats();

    @Nullable
    Holder<SoundEntry> getSound();

    boolean playSoundOnBlockDestroy();

    default Item asItem() {
        return (Item) this;
    }

    default ItemStack getRaw() {
        ItemStack stack = new ItemStack(asItem());
        stack.set(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        stack.set(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        stack.set(GTDataComponents.INNATE_ENCHANTMENTS, ResolvableItemEnchantments.EMPTY);
        stack.set(GTDataComponents.AOE, AoESymmetrical.ZERO);
        stack.set(GTDataComponents.MAX_AOE, AoESymmetrical.ZERO);
        stack.set(GTDataComponents.GT_TOOL, GTTool.EMPTY);

        stack.remove(DataComponents.MAX_DAMAGE);
        stack.remove(DataComponents.DAMAGE);
        stack.remove(DataComponents.UNBREAKABLE);
        stack.remove(GTDataComponents.RELOCATE_MINED_BLOCKS);
        stack.remove(GTDataComponents.RELOCATE_MOB_DROPS);
        return stack;
    }

    default ItemStack get() {
        return new ItemStack(asItem());
    }

    default ItemStack get(long defaultCharge, long defaultMaxCharge) {
        ItemStack stack = get();
        if (isElectric()) {
            ElectricItem electricItem = (ElectricItem) GTCapabilityHelper.getElectricItem(stack);
            if (electricItem != null) {
                electricItem.setMaxChargeOverride(defaultMaxCharge);
                electricItem.setCharge(defaultCharge);
            }
        }
        return stack;
    }

    default ItemStack get(long defaultMaxCharge) {
        return get(defaultMaxCharge, defaultMaxCharge);
    }

    default Material getToolMaterial(ItemStack stack) {
        if (stack.getItem() instanceof IGTTool tool) {
            return tool.getMaterial();
        }

        return GTMaterials.Iron.value();
    }

    default @Nullable ToolProperty getToolProperty() {
        return getMaterial().getProperty(PropertyKey.TOOL);
    }

    default @Nullable DustProperty getDustProperty(ItemStack stack) {
        return getToolMaterial(stack).getProperty(PropertyKey.DUST);
    }

    default float getMaterialToolSpeed() {
        ToolProperty toolProperty = getToolProperty();
        return toolProperty == null ? 0F : toolProperty.getHarvestSpeed();
    }

    default float getMaterialAttackDamage() {
        ToolProperty toolProperty = getToolProperty();
        return toolProperty == null ? 0F : toolProperty.getAttackDamage();
    }

    default float getMaterialAttackSpeed() {
        ToolProperty toolProperty = getToolProperty();
        return toolProperty == null ? 0F : toolProperty.getAttackSpeed();
    }

    default int getMaterialDurability() {
        ToolProperty toolProperty = getToolProperty();
        return toolProperty == null ? 0 : toolProperty.getDurability() * toolProperty.getDurabilityMultiplier();
    }

    default int getMaterialEnchantability() {
        ToolProperty toolProperty = getToolProperty();
        return toolProperty == null ? 0 : toolProperty.getEnchantability();
    }

    default int getMaterialHarvestLevel() {
        ToolProperty toolProperty = getToolProperty();
        return toolProperty == null ? 0 : toolProperty.getHarvestLevel();
    }

    default int getProspectingDepth() {
        ToolProperty toolProperty = getToolProperty();
        return toolProperty == null ? 1 : toolProperty.getProspectingDepth();
    }

    @SuppressWarnings("DataFlowIssue")
    default long getMaxCharge(ItemStack stack) {
        if (isElectric()) {
            if (stack.has(GTDataComponents.ENERGY_CONTENT)) {
                return stack.get(GTDataComponents.ENERGY_CONTENT).maxCharge();
            }
        }
        return -1L;
    }

    @SuppressWarnings("DataFlowIssue")
    default long getCharge(ItemStack stack) {
        if (isElectric()) {
            if (stack.has(GTDataComponents.ENERGY_CONTENT)) {
                return stack.get(GTDataComponents.ENERGY_CONTENT).charge();
            }
        }
        return -1L;
    }

    default float getTotalToolSpeed() {
        return getToolStats().getEfficiencyMultiplier() * getMaterialToolSpeed() +
                getToolStats().getBaseEfficiency();
    }

    default float getTotalAttackDamage() {
        float baseDamage = getToolStats().getBaseDamage();
        final float attackDamage;
        // represents a tool that should always have an attack damage value of 0
        // formatted like this to have attackDamage be final for the lambda.
        if (baseDamage != Float.MIN_VALUE) {
            attackDamage = getMaterialAttackDamage() + baseDamage;
        } else {
            attackDamage = 0;
        }
        return attackDamage;
    }

    default float getTotalAttackSpeed() {
        return getMaterialAttackSpeed() + getToolStats().getAttackSpeed();
    }

    @SuppressWarnings("DataFlowIssue")
    default int getTotalMaxDurability(ItemStack stack) {
        if (stack.has(DataComponents.MAX_DAMAGE)) {
            return stack.get(DataComponents.MAX_DAMAGE);
        }

        IGTToolDefinition toolStats = getToolStats();
        int maxDurability = getMaterialDurability();
        int builderDurability = (int) (toolStats.getBaseDurability() * toolStats.getDurabilityMultiplier());

        // If there is no durability set in the tool builder, multiply the builder AOE multiplier to the material
        // durability
        maxDurability = builderDurability == 0 ? (int) (maxDurability * toolStats.getDurabilityMultiplier()) :
                maxDurability + builderDurability;
        stack.set(DataComponents.MAX_DAMAGE, maxDurability);
        return maxDurability;
    }

    @SuppressWarnings("DataFlowIssue")
    default int getTotalEnchantability(ItemStack stack) {
        if (stack.has(GTDataComponents.GT_TOOL) && stack.get(GTDataComponents.GT_TOOL).enchantability().isPresent()) {
            return stack.get(GTDataComponents.GT_TOOL).enchantability().get();
        }
        int enchantability = getMaterialEnchantability();
        stack.update(GTDataComponents.GT_TOOL, GTTool.EMPTY, tool -> tool.setEnchantability(enchantability));
        return enchantability;
    }

    default int getTotalHarvestLevel() {
        return getMaterialHarvestLevel() + getToolStats().getBaseQuality();
    }

    default boolean definition$hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        getBehaviorsComponent(stack).behaviors()
                .forEach((key, behavior) -> behavior.hitEntity(stack, target, attacker));
        damageItem(stack, attacker, getToolStats().getToolDamagePerAttack(stack));
        return true;
    }

    default void definition$onBlockStartBreak(ItemStack stack, BlockPos pos, Player player) {
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        if (player.isShiftKeyDown()) return;

        getBehaviorsComponent(stack).behaviors()
                .forEach((type, behavior) -> behavior.onBlockStartBreak(stack, pos, player));

        // prevent exploits with instantly breakable blocks
        BlockState state = player.level().getBlockState(pos);

        if (!isToolEffective(stack, state)) {
            return;
        }
        if (!areaOfEffectBlockBreakRoutine(stack, serverPlayer, pos)) {
            var behavior = getBehaviorsComponent(stack).getBehavior(GTToolBehaviors.TREE_FELLING.value());
            if (behavior != null && behavior.isEnabled() && state.is(BlockTags.LOGS)) {
                TreeFellingHelper.fellTree(stack, player.level(), state, pos, player);
            }
        }
        if (playSoundOnBlockDestroy()) {
            playSound(player);
        }
    }

    default void definition$mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos,
                                      LivingEntity entity) {
        if (level.isClientSide) {
            return;
        }
        getToolStats().getBehaviors()
                .forEach(behavior -> behavior.onBlockDestroyed(stack, level, state, pos, entity));

        if (state.getDestroySpeed(level, pos) != 0.0) {
            damageItem(stack, entity, getToolStats().getToolDamagePerBlockBreak(stack));
        }
        if (entity instanceof Player player && playSoundOnBlockDestroy()) {
            // sneaking disables AOE, which means it is okay to play the sound
            // not checking this means the sound will play for every AOE broken block, which is very loud
            if (entity.isShiftKeyDown()) {
                playSound(player);
            }
        }
    }

    default boolean definition$isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        // full durability tools in the left slot are not repairable
        // this is needed so enchantment merging works when both tools are full durability
        if (toRepair.getDamageValue() == 0) return false;
        if (repair.getItem() instanceof IGTTool gtTool) {
            return getToolMaterial(toRepair) == gtTool.getToolMaterial(repair);
        }
        MaterialEntry entry = ChemicalHelper.getMaterialEntry(repair.getItem());
        if (entry == null) return false;
        if (entry.material() == getToolMaterial(toRepair)) {
            // special case wood to allow Wood Planks
            if (VanillaRecipeHelper.isMaterialWood(entry.material())) {
                return entry.tagPrefix() == TagPrefix.planks.value();
            }
            // Gems can use gem and plate, Ingots can use ingot and plate
            if (entry.tagPrefix() == TagPrefix.plate.value()) {
                return true;
            }
            if (entry.material().hasProperty(PropertyKey.INGOT)) {
                return entry.tagPrefix() == TagPrefix.ingot.value();
            }
            if (entry.material().hasProperty(PropertyKey.GEM)) {
                return entry.tagPrefix() == TagPrefix.gem.value();
            }
        }
        return false;
    }

    default boolean definition$isFoil(ItemStack stack) {
        return stack.isEnchanted() ||
                !stack.getOrDefault(GTDataComponents.INNATE_ENCHANTMENTS, ResolvableItemEnchantments.EMPTY).isEmpty();
    }

    default ItemEnchantments definition$getAllEnchantments(ItemStack stack,
                                                           HolderLookup.RegistryLookup<Enchantment> registry) {
        ResolvableItemEnchantments innate = stack.getOrDefault(GTDataComponents.INNATE_ENCHANTMENTS,
                ResolvableItemEnchantments.EMPTY);

        ItemEnchantments original = stack.getTagEnchantments();
        if (innate.isEmpty()) {
            return original;
        }
        ItemEnchantments.Mutable joined = new ItemEnchantments.Mutable(original);
        for (var entry : innate.resolve(registry).entrySet()) {
            joined.upgrade(entry.getKey(), entry.getIntValue());
        }
        return joined.toImmutable();
    }

    default int definition$getEnchantmentLevel(ItemStack stack, Holder<Enchantment> enchantment) {
        HolderLookup.RegistryLookup<Enchantment> lookup = enchantment.unwrapLookup();
        if (lookup == null) {
            return stack.getTagEnchantments().getLevel(enchantment);
        }
        return definition$getAllEnchantments(stack, lookup).getLevel(enchantment);
    }

    default int definition$getHarvestLevel(ItemStack stack, GTToolType toolClass, @Nullable Player player,
                                           @Nullable BlockState blockState) {
        return getToolClasses(stack).contains(toolClass) ? getTotalHarvestLevel() : -1;
    }

    default boolean definition$canDisableShield(ItemStack stack, ItemStack shield, LivingEntity entity,
                                                LivingEntity attacker) {
        return getBehaviorsComponent(stack).behaviors().values().stream()
                .anyMatch(behavior -> behavior.canDisableShield(stack, shield, entity, attacker));
    }

    default boolean definition$doesSneakBypassUse(ItemStack stack, BlockGetter world, BlockPos pos, Player player) {
        return getToolStats().doesSneakBypassUse();
    }

    default boolean definition$shouldCauseBlockBreakReset(ItemStack oldStack, ItemStack newStack) {
        if (!newStack.is(oldStack.getItem()))
            return true;

        if (!newStack.isDamageableItem() || !oldStack.isDamageableItem())
            return !ItemStack.isSameItemSameComponents(newStack, oldStack);

        DataComponentMap newComponents = newStack.getComponents();
        DataComponentMap oldComponents = oldStack.getComponents();

        if (newComponents.isEmpty() || oldComponents.isEmpty())
            return !(newComponents.isEmpty() && oldComponents.isEmpty());

        Set<DataComponentType<?>> newKeys = new HashSet<>(newComponents.keySet());
        Set<DataComponentType<?>> oldKeys = new HashSet<>(oldComponents.keySet());

        newKeys.remove(DataComponents.DAMAGE);
        oldKeys.remove(DataComponents.DAMAGE);
        newKeys.remove(GTDataComponents.ENERGY_CONTENT.get());
        oldKeys.remove(GTDataComponents.ENERGY_CONTENT.get());

        if (!newKeys.equals(oldKeys))
            return true;

        return !newKeys.stream().allMatch(key -> Objects.equals(newComponents.get(key), oldComponents.get(key)));
    }

    default boolean definition$hasCraftingRemainingItem(ItemStack stack) {
        return !stack.has(GTDataComponents.DISALLOW_CONTAINER_ITEM);
    }

    default ItemStack definition$getCraftingRemainingItem(ItemStack stack) {
        // Sanity-check, callers should really validate with hasContainerItem themselves...
        if (!definition$hasCraftingRemainingItem(stack)) {
            return ItemStack.EMPTY;
        }
        stack = stack.copy();
        Player player = CommonHooks.getCraftingPlayer();
        damageItemWhenCrafting(stack, player);
        playCraftingSound(player, stack);
        // We cannot simply return the copied stack here because Forge's bug
        // Introduced here: https://github.com/MinecraftForge/MinecraftForge/pull/3388
        // Causing PlayerDestroyItemEvent to never be fired under correct circumstances.
        // While preliminarily fixing ItemStack being null in CommonHooks#getContainerItem in the PR
        // The semantics was misunderstood, any stack that are "broken" (damaged beyond maxDamage)
        // Will be "empty" ItemStacks (while not == ItemStack.EMPTY, but isEmpty() == true)
        // PlayerDestroyItemEvent will not be fired correctly because of this oversight.
        if (stack.isEmpty()) { // Equal to listening to PlayerDestroyItemEvent
            return getToolStats().getBrokenStack();
        }
        return stack;
    }

    default boolean definition$shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack,
                                                           boolean slotChanged) {
        if (getCharge(oldStack) != getCharge(newStack)) {
            return slotChanged;
        }
        return !oldStack.equals(newStack);
    }

    default boolean definition$onEntitySwing(LivingEntity entityLiving, ItemStack stack) {
        getToolStats().getBehaviors().forEach(behavior -> behavior.onEntitySwing(entityLiving, stack));
        return false;
    }

    default boolean definition$canDestroyBlockInCreative(Level world, BlockPos pos, ItemStack stack, Player player) {
        return true;
    }

    default double definition$getDurabilityForDisplay(ItemStack stack) {
        int damage = stack.getDamageValue();
        int maxDamage = stack.getMaxDamage();
        if (damage == 0) return 1.0;
        return (double) (maxDamage - damage) / (double) maxDamage;
    }

    default void definition$init() {
        getToolStats().getBehaviors().forEach(behavior -> behavior.init(this));
    }

    default boolean definition$canPerformAction(ItemStack stack, ItemAbility action) {
        if (getToolType().defaultAbilities.contains(action)) {
            return true;
        }
        for (IToolBehavior<?> behavior : getBehaviorsComponent(stack).behaviors().values()) {
            if (behavior.canPerformAction(stack, action)) {
                return true;
            }
        }

        return false;
    }

    default InteractionResult definition$onItemUseFirst(ItemStack stack, UseOnContext context) {
        for (IToolBehavior<?> behavior : getBehaviorsComponent(stack).behaviors().values()) {
            if (behavior.onItemUseFirst(stack, context) == InteractionResult.SUCCESS) {
                return InteractionResult.SUCCESS;
            }
        }

        return InteractionResult.PASS;
    }

    default InteractionResult definition$onItemUse(UseOnContext context) {
        ItemStack stack = context.getItemInHand();
        for (IToolBehavior<?> behavior : getBehaviorsComponent(stack).behaviors().values()) {
            if (behavior.onItemUse(context) == InteractionResult.SUCCESS) {
                return InteractionResult.SUCCESS;
            }
        }

        return InteractionResult.PASS;
    }

    default InteractionResultHolder<ItemStack> definition$use(Level world, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        // TODO: relocate to keybind action when keybind PR happens
        for (IToolBehavior<?> behavior : getBehaviorsComponent(stack).behaviors().values()) {
            if (behavior.onItemRightClick(world, player, hand).getResult() == InteractionResult.SUCCESS) {
                return InteractionResultHolder.success(stack);
            }
        }
        return InteractionResultHolder.pass(stack);
    }

    default InteractionResult definition$interactLivingEntity(ItemStack stack, Player player,
                                                              LivingEntity interactionTarget,
                                                              InteractionHand usedHand) {
        for (IToolBehavior<?> behavior : getToolStats().getBehaviors()) {
            if (behavior.onInteractLivingEntity(stack, player, interactionTarget, usedHand) ==
                    InteractionResult.SUCCESS) {
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }

    default boolean definition$shouldOpenUIAfterUse(UseOnContext context) {
        ItemStack stack = context.getItemInHand();
        for (IToolBehavior<?> behavior : getBehaviorsComponent(stack).behaviors().values()) {
            if (!behavior.shouldOpenUIAfterUse(context)) {
                return false;
            }
        }

        return true;
    }

    default void definition$fillItemCategory(CreativeModeTab category, NonNullList<ItemStack> items) {
        if (isElectric()) {
            int tier = getElectricTier();
            if (!powerUnitItems.containsKey(tier)) {
                items.add(get(Integer.MAX_VALUE));
                return;
            }
            var components = ((ComponentItem) powerUnitItems.get(tier).asItem()).getComponents();
            for (var component : components) {
                if (component instanceof ElectricStats electricStats) {
                    items.add(get(electricStats.maxCharge));
                    return;
                }
            }
            items.add(get(Integer.MAX_VALUE));
        } else {
            items.add(get());
        }
    }

    default void definition$appendHoverText(ItemStack stack, Item.TooltipContext context,
                                            List<Component> tooltip, TooltipFlag flag) {
        if (!(stack.getItem() instanceof IGTTool tool)) return;

        IGTToolDefinition toolStats = tool.getToolStats();

        // electric info
        if (this.isElectric()) {
            IElectricItem.addCurrentChargeTooltip(tooltip, getCharge(stack), getMaxCharge(stack), getElectricTier(),
                    false);
        }

        // durability info
        if (!stack.has(DataComponents.UNBREAKABLE)) {
            // Plus 1 to match vanilla behavior where tools can still be used once at zero durability. We want to not
            // show this
            int damageRemaining = tool.getTotalMaxDurability(stack) - stack.getDamageValue() + 1;
            if (toolStats.isSuitableForCrafting(stack)) {
                var damageStr = FormattingUtil
                        .formatNumbers(damageRemaining / Math.max(1, toolStats.getToolDamagePerCraft(stack)));

                tooltip.add(Component.translatable("tool.gtceu.tooltip.crafting_uses",
                        Component.literal(damageStr).withStyle(ChatFormatting.WHITE))
                        .withStyle(ChatFormatting.GREEN));
            }

            var damageRemainingComp = GTCommonComponents.formattedNumber(damageRemaining).withStyle(ChatFormatting.WHITE);
            var maxDurabilityComp = GTCommonComponents.formattedNumber(tool.getTotalMaxDurability(stack) + 1)
                    .withStyle(ChatFormatting.WHITE);

            tooltip.add(Component.translatable("tool.gtceu.tooltip.general_uses",
                    damageRemainingComp, maxDurabilityComp).withStyle(ChatFormatting.AQUA));

        }

        // attack info
        if (toolStats.isSuitableForAttacking(stack)) {
            var attackDamageComp = Component.literal(FormattingUtil.formatNumbers(2 + tool.getTotalAttackDamage()))
                    .withStyle(ChatFormatting.WHITE);
            var attackSpeedComp = Component.literal(FormattingUtil.formatNumbers(4 + tool.getTotalAttackSpeed()))
                    .withStyle(ChatFormatting.WHITE);

            tooltip.add(Component.translatable("tool.gtceu.tooltip.attack_damage", attackDamageComp)
                    .withStyle(ChatFormatting.RED));
            tooltip.add(Component.translatable("tool.gtceu.tooltip.attack_speed", attackSpeedComp)
                    .withStyle(ChatFormatting.BLUE));
        }

        // mining info
        if (toolStats.isSuitableForBlockBreak(stack)) {
            var miningSpeedComp = Component.literal(FormattingUtil.formatNumbers(tool.getTotalToolSpeed()))
                    .withStyle(ChatFormatting.WHITE);

            tooltip.add(Component.translatable("tool.gtceu.tooltip.mining_speed",
                    miningSpeedComp).withStyle(ChatFormatting.LIGHT_PURPLE));

            int harvestLevel = tool.getTotalHarvestLevel();
            String harvestName = "tool.gtceu.tooltip.harvest_level_name." + harvestLevel;
            if (Language.getInstance().has(harvestName)) { // if there's a defined name for the harvest level, use it
                tooltip.add(Component.empty()
                        .append(Component.translatable("tool.gtceu.tooltip.harvest_level", harvestLevel)
                                .withStyle(ChatFormatting.YELLOW))
                        .append(" (")
                        .append(Component.translatable(harvestName))
                        .append(")"));
            } else {
                tooltip.add(Component.translatable("tool.gtceu.tooltip.harvest_level", harvestLevel)
                        .withStyle(ChatFormatting.YELLOW));
            }
        }

        // behaviors
        boolean addedBehaviorNewLine = false;
        AoESymmetrical aoeDefinition = getAoEDefinition(stack);

        if (!aoeDefinition.isZero()) {
            addedBehaviorNewLine = tooltip.add(CommonComponents.EMPTY);
            tooltip.add(Component.translatable("tool_behavior.gtceu.aoe_mining",
                    aoeDefinition.column() * 2 + 1, aoeDefinition.row() * 2 + 1, aoeDefinition.layer() + 1));
        }

        if (stack.has(GTDataComponents.RELOCATE_MINED_BLOCKS)) {
            if (!addedBehaviorNewLine) {
                addedBehaviorNewLine = tooltip.add(CommonComponents.EMPTY);
            }
            tooltip.add(Component.translatable("tool_behavior.gtceu.relocate_mining"));
        }

        if (!toolStats.getBehaviors().isEmpty()) {
            if (!addedBehaviorNewLine) {
                tooltip.add(CommonComponents.EMPTY);
            }
            toolStats.getBehaviors().forEach(behavior -> behavior.addInformation(stack, context, tooltip, flag));
        }

        // unique tooltip

        Component defaultTooltip = Component.translatable(getToolType().getUnlocalizedName() + ".tooltip");
        if (ComponentUtils.isTranslationResolvable(defaultTooltip)) {
            tooltip.add(defaultTooltip);
        }

        if (stack.has(GTDataComponents.INNATE_ENCHANTMENTS)) {
            tooltip.add(CommonComponents.EMPTY);

            tooltip.add(Component.translatable("tool.gtceu.tooltip.innate_enchantments"));
            stack.addToTooltip(GTDataComponents.INNATE_ENCHANTMENTS, context, tooltip::add, flag);
        }

        tooltip.add(CommonComponents.EMPTY);

        // valid tools
        tooltip.add(Component.translatable("tool.gtceu.tooltip.usable_as",
                getToolClassNames(stack).stream()
                        .filter(s -> Language.getInstance().has("item.gtceu.tool.class." + s))
                        .map(s -> Component.translatable("item.gtceu.tool.class." + s).withStyle(ChatFormatting.WHITE))
                        .collect(Component::empty, FormattingUtil::combineComponents,
                                FormattingUtil::combineComponents))
                .withStyle(ChatFormatting.DARK_GRAY));

        // repair info
        if (!stack.has(DataComponents.UNBREAKABLE)) {
            if (GTUtil.isShiftDown()) {
                Material material = getToolMaterial(stack);

                Collection<MutableComponent> repairItems = new ArrayList<>();
                if (!VanillaRecipeHelper.isMaterialWood(material)) {
                    if (material.hasProperty(PropertyKey.INGOT)) {
                        repairItems.add(TagPrefix.ingot.value().getLocalizedName(material));
                    } else if (material.hasProperty(PropertyKey.GEM)) {
                        repairItems.add(TagPrefix.gem.value().getLocalizedName(material));
                    }
                }
                if (!ChemicalHelper.get(TagPrefix.plate, material).isEmpty()) {
                    repairItems.add(TagPrefix.plate.value().getLocalizedName(material));
                }

                repairItems.forEach(c -> c.withStyle(ChatFormatting.GREEN));

                if (!repairItems.isEmpty()) {
                    tooltip.add(Component.translatable("tool.gtceu.tooltip.repair_material", repairItems.stream()
                            .collect(Component::empty, FormattingUtil::combineComponents,
                                    FormattingUtil::combineComponents))
                            .withStyle(ChatFormatting.DARK_GRAY));
                }
            } else {
                tooltip.add(Component.translatable("tool.gtceu.tooltip.show_repair_info")
                        .withStyle(ChatFormatting.DARK_GRAY));
            }
        }
        if (this.isElectric()) {
            tooltip.add(Component.translatable("tool.gtceu.tooltip.replace_tool_head"));

        }
    }

    // Sound Playing
    default void playCraftingSound(@Nullable Player player, ItemStack stack) {
        // player null check for things like auto-crafters
        if (ConfigHolder.INSTANCE.client.toolCraftingSounds && getSound() != null && player != null) {
            if (canPlaySound(stack)) {
                setLastCraftingSoundTime(stack);
                playSound(player);
            }
        }
    }

    default void setLastCraftingSoundTime(ItemStack stack) {
        stack.update(GTDataComponents.GT_TOOL, GTTool.EMPTY,
                tool -> tool.setLastCraftingUse((int) System.currentTimeMillis()));
    }

    default boolean canPlaySound(ItemStack stack) {
        int lastUse = stack.getOrDefault(GTDataComponents.GT_TOOL, GTTool.EMPTY).lastCraftingUse();
        return Math.abs((int) System.currentTimeMillis() - lastUse) > 1000;
    }

    default void playSound(Player player) {
        if (ConfigHolder.INSTANCE.client.toolUseSounds && getSound() != null) {
            player.level().playSound(null, player, getSound().value().getMainEvent(), SoundSource.PLAYERS, 1F, 1F);
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    default ModularScreen createScreen(PlayerInventoryGuiData<?> data, ModularPanel<?> mainPanel) {
        return new GTGuiScreen(mainPanel);
    }

    @Override
    default @Nullable ModularPanel<?> buildUI(PlayerInventoryGuiData<?> data, PanelSyncManager syncManager,
                                              UISettings settings) {
        for (var behavior : getToolStats().getBehaviors()) {
            if (!(behavior instanceof IToolUIBehavior<?> uiBehavior)) {
                continue;
            }
            if (!uiBehavior.shouldOpenUI(data.getPlayer(), data.getPlayer().getUsedItemHand())) {
                continue;
            }

            return uiBehavior.buildUI(data, syncManager, settings);
        }
        return null;
    }

    default Set<GTToolType> getToolClasses(ItemStack stack) {
        return new HashSet<>(getToolType().toolClasses);
    }

    default SequencedSet<String> getToolClassNames(ItemStack stack) {
        return getToolClasses(stack).stream()
                .flatMap(type -> type.toolClassNames.stream())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    default void attachCapabilities(RegisterCapabilitiesEvent event) {
        for (IToolBehavior<?> behavior : getToolStats().getBehaviors()) {
            if (behavior instanceof IComponentCapability componentCapability) {
                componentCapability.attachCapabilities(event, this.asItem());
            }
        }
        if (this.isElectric()) {
            ElectricStats item = ElectricStats.createElectricItem(0L, getElectricTier());
            item.attachCapabilities(event, this.asItem());
        }
    }

    static int tintColor(ItemStack stack, int index) {
        if (stack.getItem() instanceof IGTTool item) {
            Material material = item.getMaterial();
            // TODO switch around main and secondary color once new textures are added
            return switch (index) {
                case 0, -101 -> {
                    if (item.getToolClasses(stack).contains(GTToolType.CROWBAR)) {
                        if (stack.has(DataComponents.DYED_COLOR)) {
                            // noinspection DataFlowIssue
                            yield stack.get(DataComponents.DYED_COLOR).rgb();
                        }
                    }
                    yield -1;
                }
                case 1, -111 -> material.getMaterialARGB();
                case 2, -121 -> {
                    if (material.getMaterialSecondaryARGB() != -1) {
                        yield material.getMaterialSecondaryARGB();
                    } else {
                        yield material.getMaterialARGB();
                    }
                }
                default -> -1;
            };
        }
        return -1;
    }

    static @Nullable String toolDeathMessageOrNull(ItemStack usedItem) {
        if (usedItem.isEmpty()) return null;
        if (!(usedItem.getItem() instanceof IGTTool tool)) {
            return null;
        }
        String value = "death.attack.gtceu." + tool.getToolType().name;
        if (Language.getInstance().has(value)) {
            return value;
        }
        value = "death.attack.gtceu." + tool.getToolClassNames(usedItem).getFirst();
        if (Language.getInstance().has(value)) {
            return value;
        }
        return null;
    }
}
