package com.gregtechceu.gtceu.api.item.module;

import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import com.gregtechceu.gtceu.api.capability.IElectricItem;
import com.gregtechceu.gtceu.api.item.module.ui.ItemModuleSettingsBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.value.sync.PanelSyncManager;
import com.mojang.serialization.Codec;
import lombok.Getter;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public abstract class ItemModule {

    @Getter
    private final ResourceLocation id;

    public ItemModule(ResourceLocation id) {
        this.id = id;
    }

    /**
     * A codec used to serialise/deserialise persistent data for this module.<br>
     */
    public Codec<? extends ModuleData> moduleDataCodec() {
        return ModuleData.BASE_CODEC;
    }

    /**
     * The class for the data object which this module uses.<br>
     */
    public Class<? extends ModuleData> moduleDataClass() {
        return ModuleData.BaseData.class;
    }

    /**
     * Creates the default module data for this module.
     */
    public ModuleData defaultModuleData(int slot, ItemModule module, ItemStack moduleStack) {
        return new ModuleData.BaseData(slot, module, moduleStack, true);
    }

    public String getLanguageKey() {
        return id.toLanguageKey("module");
    }

    public String getDescriptionLanguageKey() {
        return id.toLanguageKey("module", "description");
    }

    public boolean isEnabled(ModuleContext moduleContext) {
        return moduleContext.getData().isEnabled();
    }

    public void setEnabled(ModuleContext moduleContext, boolean enabled) {
        moduleContext.setData(moduleContext.getData().withEnabled(enabled));
    }

    @Override
    public String toString() {
        return "ItemModule[%s]".formatted(id);
    }

    public abstract Component getInfo();

    public void onAttach(ModuleContext moduleContext) {}

    public void onRemove(ModuleContext moduleContext) {}

    public void onEquip(ModuleContext moduleContext, LivingEntity entity) {}

    public void onUnequip(ModuleContext moduleContext, LivingEntity entity) {}

    // Called when the module item needs to be updated with new data from the item module
    public void updateModuleItem(ModuleContext moduleContext) {}

    /**
     * Called each tick this item is in an entity's armor slots.
     */
    public void onArmorTick(ModuleContext moduleContext, LivingEntity entity) {
        if (!isEnabled(moduleContext)) return;
        if (entity.level().isClientSide) return;

        IElectricItem electricItem = GTCapabilityHelper.getElectricItem(moduleContext.getAppliedTo());
        long energy = energyUsagePerTick(moduleContext, entity);
        if (electricItem != null && !useEnergyInInventory(moduleContext, entity)) {
            electricItem.discharge(energy, electricItem.getTier(), true, false, false);
        }
    }

    /**
     * Called each tick this item is in a player's armor slots on the client.
     */
    public void clientSideArmorTick(ModuleContext moduleContext, Player entity) {}

    /**
     * Called each tick this item is in a player's inventory or equipment slots
     */
    public void onInventoryTick(ModuleContext moduleContext, Player player) {
        IElectricItem electricItem = GTCapabilityHelper.getElectricItem(moduleContext.getAppliedTo());
        long energy = energyUsagePerTick(moduleContext, player);
        if (electricItem != null && useEnergyInInventory(moduleContext, player)) {
            electricItem.discharge(energy, electricItem.getTier(), true, false, false);
        }
    }

    /**
     * @return name displayed in the modules UI
     */
    public Component getDisplayName(ModuleContext moduleContext) {
        return Component.translatable(getLanguageKey());
    }

    public void appendHoverText(ModuleContext moduleContext, @Nullable Level level, List<Component> tooltips,
                                TooltipFlag isAdvanced) {}

    public boolean useEnergyInInventory(ModuleContext moduleContext, LivingEntity entity) {
        return false;
    }

    public long energyUsagePerTick(ModuleContext moduleContext, LivingEntity entity) {
        return 0;
    }

    public float changeDamage(ModuleContext moduleContext, LivingEntity entity, float damage, DamageSource source) {
        return damage;
    }

    public boolean canRemove(ModuleContext moduleContext) {
        return true;
    }

    public boolean isPPE(ModuleContext moduleContext) {
        return false;
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public boolean canApplyTo(ItemStack stack) {
        IModularItem modularItem = GTCapabilityHelper.getModularItem(stack);
        return modularItem != null && modularItem.getModuleContext(this) == null;
    }

    /**
     * Called when the item this module is attached to is ticked,
     * ignores {@link #isEnabled(ModuleContext)}.
     *
     * @param entity the entity in which the item is, {@code null} if the item is not in one
     * @param pos    the position of the block in which the item is, {@code null} if the item is not in one
     */
    public void onTickRaw(ModuleContext moduleContext, @Nullable Entity entity, Level level,
                          @Nullable BlockPos pos) {}

    public InteractionResultHolder<ItemStack> use(ModuleContext moduleContext, Level level, Player player,
                                                  InteractionHand hand) {
        return InteractionResultHolder.pass(player.getItemInHand(hand));
    }

    public InteractionResult useOn(ModuleContext moduleContext, UseOnContext context) {
        return InteractionResult.PASS;
    }

    public InteractionResult onItemUseFirst(ModuleContext moduleContext, UseOnContext context) {
        return InteractionResult.PASS;
    }

    public InteractionResult interactLivingEntity(ModuleContext moduleContext, Player player,
                                                  LivingEntity interactionTarget, InteractionHand usedHand) {
        return InteractionResult.PASS;
    }

    public ItemModuleSettingsBuilder getSettings(ModuleContext moduleContext, PanelSyncManager psm, int id) {
        ItemModuleSettingsBuilder settings = new ItemModuleSettingsBuilder(psm, id);
        return settings
                .bool(Text.lang("gui.gtceu.item_module.enabled"), () -> isEnabled(moduleContext),
                        b -> setEnabled(moduleContext, b));
    }

    public @Nullable IWidget getShortSettings(ModuleContext moduleContext, PanelSyncManager psm, int id) {
        return null;
    }

    // Allows a custom armour texture to be used.
    public @Nullable ResourceLocation getArmorTexture(ModuleContext context, Entity entity, EquipmentSlot slot,
                                                      String type) {
        return null;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof ItemModule module)
            return getId().equals(module.getId()) && getClass().equals(module.getClass());
        return false;
    }
}
