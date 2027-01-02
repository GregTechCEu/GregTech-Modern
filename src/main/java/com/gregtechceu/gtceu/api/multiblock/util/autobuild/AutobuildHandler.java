package com.gregtechceu.gtceu.api.multiblock.util.autobuild;

import net.minecraft.server.level.ServerLevel;

public class AutobuildHandler {

    public static AutobuildHandler get(ServerLevel level) {
        return new AutobuildHandler();
    }

    public void tick() {}

    public void beginAutobuild(AutobuildPlan plan) {}
}
