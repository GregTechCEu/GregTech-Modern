package com.gregtechceu.gtceu.api.registry.registrate;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.block.OreBlock;
import com.gregtechceu.gtceu.api.cover.CoverDefinition;
import com.gregtechceu.gtceu.api.data.chemical.Element;
import com.gregtechceu.gtceu.api.data.chemical.material.MaterialBuilder;
import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialIconSet;
import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialIconType;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.MachineInstanceFactory;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.recipe.category.GTRecipeCategory;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.api.registry.registrate.builder.*;
import com.gregtechceu.gtceu.api.registry.registrate.builder.medicalcondition.*;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MedicalConditionEntry;
import com.gregtechceu.gtceu.client.renderer.cover.ICoverRenderer;
import com.gregtechceu.gtceu.client.renderer.cover.SimpleCoverRenderer;
import com.gregtechceu.gtceu.core.mixins.registrate.AbstractRegistrateAccessor;
import com.gregtechceu.gtceu.data.GTProviderTypes;
import com.gregtechceu.gtceu.integration.recipeviewer.CategoryIcon;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.RegisterEvent;

import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.builders.Builder;
import com.tterrag.registrate.builders.NoConfigBuilder;
import com.tterrag.registrate.providers.DataProviderInitializer;
import com.tterrag.registrate.providers.ProviderType;
import com.tterrag.registrate.util.OneTimeEventReceiver;
import com.tterrag.registrate.util.entry.ItemEntry;
import com.tterrag.registrate.util.entry.RegistryEntry;
import com.tterrag.registrate.util.nullness.NonNullFunction;
import com.tterrag.registrate.util.nullness.NonNullSupplier;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

@SuppressWarnings("unused")
public class GTRegistrate extends AbstractRegistrate<GTRegistrate> {

    private static final Map<String, GTRegistrate> EXISTING_REGISTRATES = new Object2ObjectOpenHashMap<>();

    private final AtomicBoolean registered = new AtomicBoolean(false);

    protected GTRegistrate(String modId) {
        super(modId);
    }

    public ResourceLocation makeResourceLocation(String path) {
        return ResourceLocation.fromNamespaceAndPath(this.getModid(), path);
    }

    /**
     * Get or create a new {@link GTRegistrate} and register event listeners for registration and data generation.
     * A new {@code GTRegistrate} instance is only made if one doesn't already exist in the cache.
     *
     * @param modId The mod ID for which objects will be registered
     * @return The {@link GTRegistrate} instance
     */
    public static GTRegistrate create(String modId) {
        return create(modId, true);
    }

    /**
     * Get or create a new {@link GTRegistrate} and conditionally register event listeners.
     * A new {@code GTRegistrate} instance is only made if one doesn't already exist in the cache.
     * <br>
     * Note that if you do not allow event listeners to be registered automatically, you <strong>must</strong>
     * call {@link #registerEventListeners(IEventBus)} yourself with your {@link IEventBus mod event bus}.
     *
     * @param modId          The mod ID for which objects will be registered
     * @param registerEvents Whether to register required event listeners.
     * @return The {@link GTRegistrate} instance
     */
    public static GTRegistrate create(String modId, boolean registerEvents) {
        return innerCreate(modId, registerEvents, registerEvents);
    }

    /**
     * Get or create a new {@link GTRegistrate} and register event listeners for registration and data generation.
     * A new {@code GTRegistrate} instance is only made if one doesn't already exist in the cache.
     * <br>
     * Completely skips all mod id validity messages and defaults to GT's bus instead. <b>ADDON DEVS DO NOT USE.</b>
     *
     * @param modId The mod ID for which objects will be registered
     * @return The {@link GTRegistrate} instance
     */
    @ApiStatus.Internal
    public static GTRegistrate createIgnoringListenerErrors(String modId) {
        return innerCreate(modId, true, false);
    }

    private static GTRegistrate innerCreate(String modId, boolean registerEvents, boolean requireValidEventBus) {
        var existing = EXISTING_REGISTRATES.get(modId);
        if (existing != null) return existing;
        var registrate = new GTRegistrate(modId);

        if (registerEvents) {
            Optional<IEventBus> modEventBus = ModList.get().getModContainerById(modId).map(ModContainer::getEventBus);
            if (requireValidEventBus) {
                modEventBus.ifPresentOrElse(registrate::registerEventListeners, () -> {
                    String message = "# [GTRegistrate] Failed to register eventListeners for mod " + modId +
                            ", This should be reported to this mod's dev #";
                    String hashtags = "#".repeat(message.length());
                    GTCEu.LOGGER.fatal(hashtags);
                    GTCEu.LOGGER.fatal(message);
                    GTCEu.LOGGER.fatal(hashtags);
                });
            } else {
                registrate.registerEventListeners(Objects.requireNonNull(
                        modEventBus.orElse(ModLoadingContext.get().getActiveContainer().getEventBus())));
            }
        }
        EXISTING_REGISTRATES.put(modId, registrate);
        return registrate;
    }

    @Override
    public GTRegistrate registerEventListeners(IEventBus bus) {
        if (registered.getAndSet(true)) {
            // early exit if event listeners are already registered
            return this;
        }
        if (this.getModEventBus() == null) {
            this.setModEventBus(bus);
        }
        // recreate the super method so we can register the event listener with LOW priority.
        Consumer<RegisterEvent> onRegister = this::onRegister;
        Consumer<RegisterEvent> onRegisterLate = this::onRegisterLate;
        bus.addListener(EventPriority.LOW, onRegister);
        bus.addListener(EventPriority.LOWEST, onRegisterLate);

        // Fired multiple times when ever tabs need contents rebuilt (changing op tab perms for example)
        bus.addListener(this::onBuildCreativeModeTabContents);
        // Register events fire multiple times, so clean them up on common setup
        OneTimeEventReceiver.addModListener(this, FMLCommonSetupEvent.class, $ -> {
            OneTimeEventReceiver.unregister(this, onRegister, RegisterEvent.class);
            OneTimeEventReceiver.unregister(this, onRegisterLate, RegisterEvent.class);
        });
        if (((AbstractRegistrateAccessor) this).getDoDatagen().get()) {
            this.addAdditionalDataProviders();
            OneTimeEventReceiver.addModListener(this, GatherDataEvent.class, this::onData);
        }
        return this;
    }

    protected void addAdditionalDataProviders() {
        DataProviderInitializer initializer = getDataGenInitializer();

        initializer.add(Registries.DAMAGE_TYPE, ctx -> MedicalConditionEntry.DamageTypeProvider.registerDamageTypes(this, ctx));

        initializer.addDependency(GTProviderTypes.DAMAGE_TYPE_TAGS, ProviderType.DYNAMIC);
    }

    /// Machine Builders

    @SuppressWarnings("unchecked")
    public <MACHINE extends MetaMachine, S extends MachineBuilder<MachineDefinition, MACHINE, S>> S machine(String name,
                                                                                                            MachineInstanceFactory<MACHINE> blockEntityFactory) {
        return entry(name,
                callback -> (S) new MachineBuilder<>(this, name, callback, blockEntityFactory));
    }

    public <MACHINE extends MultiblockControllerMachine> MultiblockMachineBuilder<MACHINE> multiblock(String name,
                                                                                                      MachineInstanceFactory<MACHINE> blockEntityFactory) {
        return entry(name, callback -> new MultiblockMachineBuilder<>(this, name, callback, blockEntityFactory));
    }

    /// Element Registration

    public RegistryEntry<Element, Element> element(String name, long protons, long neutrons, double halfLifeSeconds,
                                                   @Nullable String decayTo,
                                                   String displayName, String symbol, boolean isIsotope) {
        return simple(name, GTRegistries.Keys.ELEMENT,
                () -> new Element(protons, neutrons, halfLifeSeconds, decayTo, name, symbol, isIsotope));
    }

    public RegistryEntry<Element, Element> element(String name, long protons, long neutrons,
                                                   String displayName, String symbol, boolean isIsotope) {
        return element(name, protons, neutrons, -1, null, displayName, symbol, isIsotope);
    }

    public RegistryEntry<Element, Element> element(String name, long protons, long neutrons, double halfLifeSeconds,
                                                   String displayName, String symbol, boolean isIsotope) {
        return element(name, protons, neutrons, halfLifeSeconds, null, displayName, symbol, isIsotope);
    }

    public RegistryEntry<Element, Element> element(String name, long protons, long neutrons,
                                                   String displayName, String symbol) {
        return element(name, protons, neutrons, -1, null, displayName, symbol, false);
    }

    /// Material builder

    public MaterialRegistryEntry material(String name, UnaryOperator<MaterialBuilder> materialBuilderCallback) {
        return entry(name,
                callback -> new RegistrateMaterialBuilderWrapper(this, name, callback, materialBuilderCallback))
                .register();
    }

    /// TagPrefix Builder

    public TagPrefixBuilder tagPrefix(String name) {
        return entry(name, callback -> new TagPrefixBuilder(this, name, callback));
    }

    public TagPrefixBuilder oreTagPrefix(String name, TagKey<Block> miningToolTag) {
        return entry(name, callback -> new TagPrefixBuilder(this, name, callback)
                .defaultTagPath("ores/%s")
                .prefixOnlyTagPath("ores_in_ground/%s")
                .unformattedTagPath("ores")
                .materialIconType(MaterialIconType.ore)
                .miningToolTag(miningToolTag)
                .unificationEnabled(true)
                .blockConstructor(OreBlock::new)
                .generationCondition(TagPrefix.Conditions.hasOreProperty));
    }

    /// Material Icon Set registration

    /**
     * Create a new MaterialIconSet whose parent is {@link MaterialIconSet#DULL}
     *
     * @param name the name of the iconset
     */
    public RegistryEntry<MaterialIconSet, MaterialIconSet> materialIconSet(String name) {
        return simple(name, GTRegistries.Keys.MATERIAL_ICON_SET, () -> new MaterialIconSet(makeResourceLocation(name)));
    }

    public RegistryEntry<MaterialIconSet, MaterialIconSet> materialIconSet(String name,
                                                                           @Nullable Holder<MaterialIconSet> parentIconSet) {
        return simple(name, GTRegistries.Keys.MATERIAL_ICON_SET,
                () -> new MaterialIconSet(makeResourceLocation(name), parentIconSet, parentIconSet == null));
    }

    /// Cover Registration

    public RegistryEntry<CoverDefinition, CoverDefinition> cover(String name,
                                                                 CoverDefinition.CoverBehaviourProvider behaviorCreator,
                                                                 Supplier<Supplier<ICoverRenderer>> coverRenderer) {
        return simple(name, GTRegistries.Keys.COVER,
                () -> new CoverDefinition(makeResourceLocation(name), behaviorCreator, coverRenderer));
    }

    public RegistryEntry<CoverDefinition, CoverDefinition> cover(String name,
                                                                 CoverDefinition.CoverBehaviourProvider behaviorCreator) {
        return cover(name, behaviorCreator, () -> () -> new SimpleCoverRenderer(
                ResourceLocation.fromNamespaceAndPath(getModid(), "block/cover/" + name)));
    }

    /// Sound Builder

    public SoundEntryBuilder<GTRegistrate> sound(String name) {
        return sound(this, name);
    }

    public <P> SoundEntryBuilder<P> sound(P parent, String name) {
        return entry(name, callback -> new SoundEntryBuilder<>(this, parent, name, callback));
    }

    /// Block Builder

    @Override
    public <T extends Block> GTBlockBuilder<T, GTRegistrate> block(NonNullFunction<BlockBehaviour.Properties, T> factory) {
        return block(this, factory);
    }

    @Override
    public <T extends Block> GTBlockBuilder<T, GTRegistrate> block(String name,
                                                                   NonNullFunction<BlockBehaviour.Properties, T> factory) {
        return block(this, name, factory);
    }

    @Override
    @SuppressWarnings("NullableProblems")
    public <T extends Block, P> GTBlockBuilder<T, P> block(@NotNull P parent,
                                                           NonNullFunction<BlockBehaviour.Properties, T> factory) {
        return block(parent, currentName(), factory);
    }

    @Override
    @SuppressWarnings("NullableProblems")
    public <T extends Block, P> GTBlockBuilder<T, P> block(@NotNull P parent, String name,
                                                           NonNullFunction<BlockBehaviour.Properties, T> factory) {
        return (GTBlockBuilder<T, P>) entry(name,
                callback -> GTBlockBuilder.create(this, parent, name, callback, factory));
    }

    /// Recipe Type Builder

    public GTRecipeTypeBuilder recipeType(String name, String group, RecipeType<?>... proxyRecipes) {
        return entry(name, callback -> new GTRecipeTypeBuilder(this, name, callback, group, proxyRecipes));
    }

    public RegistryEntry<GTRecipeCategory, GTRecipeCategory> recipeCategory(String name,
                                                                            Supplier<GTRecipeType> recipeType,
                                                                            @Nullable CategoryIcon icon,
                                                                            boolean isXEIVisible,
                                                                            String lang) {
        return generic(name, GTRegistries.Keys.RECIPE_CATEGORY,
                () -> new GTRecipeCategory(makeResourceLocation(name), recipeType)
                        .setIcon(icon)
                        .setXEIVisible(isXEIVisible))
                .lang(GTRecipeCategory::getLanguageKey, lang)
                .register();
    }

    public RegistryEntry<GTRecipeCategory, GTRecipeCategory> recipeCategory(String name,
                                                                            Supplier<GTRecipeType> recipeType,
                                                                            @Nullable CategoryIcon icon,
                                                                            boolean isXEIVisible) {
        return simple(name, GTRegistries.Keys.RECIPE_CATEGORY,
                () -> new GTRecipeCategory(makeResourceLocation(name), recipeType)
                        .setIcon(icon)
                        .setXEIVisible(isXEIVisible));
    }

    public RegistryEntry<GTRecipeCategory, GTRecipeCategory> recipeCategory(String name,
                                                                            Supplier<GTRecipeType> recipeType,
                                                                            @Nullable CategoryIcon icon) {
        return recipeCategory(name, recipeType, icon, true);
    }

    public RegistryEntry<GTRecipeCategory, GTRecipeCategory> recipeCategory(String name,
                                                                            Supplier<GTRecipeType> recipeType,
                                                                            @Nullable CategoryIcon icon, String lang) {
        return recipeCategory(name, recipeType, icon, true, lang);
    }

    public RegistryEntry<GTRecipeCategory, GTRecipeCategory> recipeCategory(String name,
                                                                            Supplier<GTRecipeType> recipeType) {
        return recipeCategory(name, recipeType, null, true);
    }

    public RegistryEntry<GTRecipeCategory, GTRecipeCategory> recipeCategory(String name,
                                                                            Supplier<GTRecipeType> recipeType,
                                                                            String lang) {
        return recipeCategory(name, recipeType, null, true, lang);
    }

    // Medical Conditions

    public MedicalConditionBuilder<GTRegistrate> medicalCondition() {
        return medicalCondition(this, currentName());
    }

    public MedicalConditionBuilder<GTRegistrate> medicalCondition(String name) {
        return medicalCondition(this, name);
    }

    public <P> MedicalConditionBuilder<P> medicalCondition(P parent) {
        return medicalCondition(parent, currentName());
    }

    public <P> MedicalConditionBuilder<P> medicalCondition(P parent, String name) {
        return entry(name, callback -> new MedicalConditionBuilder<>(this, parent, name, callback));
    }

    public SymptomBuilder<GTRegistrate> symptom() {
        return symptom(this, currentName());
    }

    public SymptomBuilder<GTRegistrate> symptom(String name) {
        return symptom(this, name);
    }

    public <P> SymptomBuilder<P> symptom(P parent) {
        return symptom(parent, currentName());
    }

    public <P> SymptomBuilder<P> symptom(P parent, String name) {
        return entry(name, callback -> new SymptomBuilder<>(this, parent, name, callback));
    }

    /// Creative Mode Tabs

    private @Nullable RegistryEntry<CreativeModeTab, ? extends CreativeModeTab> currentTab;
    private static final Map<RegistryEntry<?, ?>, @Nullable RegistryEntry<CreativeModeTab, ? extends CreativeModeTab>> TAB_LOOKUP = new IdentityHashMap<>();

    public @Nullable RegistryEntry<CreativeModeTab, ? extends CreativeModeTab> creativeModeTab() {
        return this.currentTab;
    }

    public void creativeModeTab(Supplier<@Nullable RegistryEntry<CreativeModeTab, ? extends CreativeModeTab>> currentTab) {
        this.currentTab = currentTab.get();
    }

    public void resetCreativeModeTab() {
        this.currentTab = null;
    }

    public void creativeModeTab(RegistryEntry<CreativeModeTab, ? extends CreativeModeTab> currentTab) {
        this.currentTab = currentTab;
    }

    public boolean isInCreativeTab(RegistryEntry<?, ?> entry,
                                   RegistryEntry<CreativeModeTab, ? extends CreativeModeTab> tab) {
        return TAB_LOOKUP.get(entry) == tab;
    }

    public void setCreativeTab(RegistryEntry<?, ?> entry,
                               @Nullable RegistryEntry<CreativeModeTab, ? extends CreativeModeTab> tab) {
        TAB_LOOKUP.put(entry, tab);
    }

    protected <R, T extends R> RegistryEntry<R, T> accept(String name, ResourceKey<? extends Registry<R>> type,
                                                          Builder<R, T, ?, ?> builder,
                                                          NonNullSupplier<? extends T> creator,
                                                          NonNullFunction<DeferredHolder<R, T>, ? extends RegistryEntry<R, T>> entryFactory) {
        RegistryEntry<R, T> entry = super.accept(name, type, builder, creator, entryFactory);

        if (this.currentTab != null) {
            TAB_LOOKUP.put(entry, this.currentTab);
        }

        return entry;
    }

    protected <P> NoConfigBuilder<CreativeModeTab, CreativeModeTab, P> createCreativeModeTab(P parent, String name,
                                                                                             Consumer<CreativeModeTab.Builder> config) {
        return this.generic(parent, name, Registries.CREATIVE_MODE_TAB, () -> {
            var builder = CreativeModeTab.builder()
                    .icon(() -> getAll(Registries.ITEM).stream().findFirst().map(ItemEntry::cast)
                            .map(ItemEntry::asStack).orElse(new ItemStack(Items.AIR)));
            config.accept(builder);
            return builder.build();
        });
    }

    @Override
    @SuppressWarnings("NullableProblems")
    public <P> NoConfigBuilder<CreativeModeTab, CreativeModeTab, P> defaultCreativeTab(@NotNull P parent, String name,
                                                                                       Consumer<CreativeModeTab.Builder> config) {
        return createCreativeModeTab(parent, name, config);
    }
}
