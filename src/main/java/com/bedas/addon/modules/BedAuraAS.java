
package com.bedas.addon.modules;

import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.block.BlockState;
import net.minecraft.block.BedBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class BedAuraAS extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<Integer> range = sgGeneral.add(
        new IntSetting.Builder()
            .name("range")
            .description("Maximum distance to search for beds.")
            .defaultValue(5).min(1).max(8).sliderRange(1, 8).build()
    );

    private final Setting<Boolean> autoBreak = sgGeneral.add(
        new BoolSetting.Builder()
            .name("auto-break")
            .description("Automatically starts breaking the nearest detected bed.")
            .defaultValue(true).build()
    );

    private BlockPos target;
    private BlockPos breakingTarget;

    public BedAuraAS() {
        super(Categories.World, "BedAuraAS",
            "Finds nearby beds and can start breaking the nearest one.");
    }

    @Override
    public String getInfoString() {
        return target == null ? "No bed" : "Bed found";
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.player == null || mc.world == null ||
            mc.interactionManager == null) return;

        target = findNearestBed();

        if (target == null || !autoBreak.get()) {
            breakingTarget = null;
            return;
        }

        if (!target.equals(breakingTarget)) {
            mc.interactionManager.attackBlock(target, Direction.UP);
            breakingTarget = target.toImmutable();
        } else {
            mc.interactionManager.updateBlockBreakingProgress(
                target, Direction.UP
            );
        }
    }

    private BlockPos findNearestBed() {
        BlockPos origin = mc.player.getBlockPos();
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        int r = range.get();

        for (int x = -r; x <= r; x++) {
            for (int y = -r; y <= r; y++) {
                for (int z = -r; z <= r; z++) {
                    BlockPos pos = origin.add(x, y, z);
                    BlockState state = mc.world.getBlockState(pos);

                    if (!(state.getBlock() instanceof BedBlock)) continue;

                    double distance = mc.player.squaredDistanceTo(
                        pos.getX() + 0.5,
                        pos.getY() + 0.5,
                        pos.getZ() + 0.5
                    );

                    if (distance < bestDistance) {
                        bestDistance = distance;
                        best = pos.toImmutable();
                    }
                }
            }
        }

        return best;
    }
}
