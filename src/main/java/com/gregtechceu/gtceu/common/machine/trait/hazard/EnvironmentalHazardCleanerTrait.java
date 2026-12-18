package com.gregtechceu.gtceu.common.machine.trait.hazard;

import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import com.gregtechceu.gtceu.api.data.medicalcondition.MedicalCondition;
import com.gregtechceu.gtceu.api.machine.trait.MachineTrait;
import com.gregtechceu.gtceu.api.machine.trait.feature.IRecipeLogicModifierTrait;
import com.gregtechceu.gtceu.common.blockentity.DuctPipeBlockEntity;
import com.gregtechceu.gtceu.common.medicalcondition.LevelEnvironmentalHazards;
import com.gregtechceu.gtceu.utils.GTUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;

import lombok.Getter;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiPredicate;

public class EnvironmentalHazardCleanerTrait extends MachineTrait implements IRecipeLogicModifierTrait {

    @Getter
    protected float removedLastSecond;

    @Getter
    protected float amountPerOperation;
    @Getter
    protected MedicalCondition conditionToRemove;
    @Getter
    protected int cleaningRadius;
    @Getter
    private boolean cleaningOperationInProgress;

    private final @Nullable BiPredicate<MedicalCondition, Float> cleaningHandler;

    public EnvironmentalHazardCleanerTrait(int cleaningRadius,
                                           @Nullable BiPredicate<MedicalCondition, Float> validateCleaningOperation) {
        super();
        this.cleaningRadius = cleaningRadius;
        this.cleaningHandler = validateCleaningOperation;
    }

    @Override
    public boolean onWorking() {
        cleanHazard();
        return true;
    }

    @Override
    public void afterWorking() {
        endCleaningOperation();
    }

    public boolean cleanHazard(MedicalCondition condition, float totalAmountToRemove) {
        if (cleaningHandler == null) return beginCleaningOperation(condition, totalAmountToRemove);
        return cleaningHandler.test(condition, totalAmountToRemove);
    }

    public boolean beginCleaningOperation(MedicalCondition condition, float amountPerOperation) {
        if (cleaningOperationInProgress) return false;

        this.conditionToRemove = condition;
        this.amountPerOperation = amountPerOperation;
        this.cleaningOperationInProgress = true;
        return true;
    }

    public void endCleaningOperation() {
        this.cleaningOperationInProgress = false;
    }

    public void cleanHazard() {
        if (!cleaningOperationInProgress) return;
        if (getMachine().getOffsetTimer() % 20 == 0) {
            removedLastSecond = 0;

            for (Direction dir : GTUtil.DIRECTIONS) {
                BlockPos offset = getBlockPos().relative(dir);
                if (GTCapabilityHelper.getHazardContainer(getLevel(), offset, dir.getOpposite()) != null) {
                    if (getLevel().getBlockEntity(offset) instanceof DuctPipeBlockEntity duct &&
                            !duct.isConnected(dir.getOpposite())) {
                        continue;
                    }
                    return;
                }
            }

            final ServerLevel serverLevel = (ServerLevel) getLevel();
            LevelEnvironmentalHazards levelHazards = LevelEnvironmentalHazards.get(serverLevel);

            final SectionPos pos = SectionPos.of(getBlockPos());
            if (cleaningRadius <= 0) {
                // LV scrubber can only process the chunk it's in
                cleanSectionHazard(pos, 1.0f, levelHazards);
            } else {
                for (int x = -cleaningRadius; x <= cleaningRadius; ++x) {
                    for (int y = -cleaningRadius; y <= cleaningRadius; ++y) {
                        for (int z = -cleaningRadius; z <= cleaningRadius; ++z) {
                            cleanSectionHazard(pos.offset(x, y, z), (float) (Math.cbrt(Mth.abs(x * y * z)) + 1.0D), levelHazards);
                        }
                    }
                }
            }
        }
    }

    protected void cleanSectionHazard(SectionPos pos, float distance, LevelEnvironmentalHazards levelHazards) {
        levelHazards.compute(pos, zone -> {
            if (zone == null || zone.strength() <= 0.0f) {
                return null;
            }

            float toClean = this.amountPerOperation / distance;
            this.removedLastSecond += toClean;
            zone = zone.removeStrength(toClean);
            if (zone == null) {
                levelHazards.removeZone(pos);
            }
            return zone;
        });
    }
}
