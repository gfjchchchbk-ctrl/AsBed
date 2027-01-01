package com.bedas.addon.modules;

import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.player.FindItemResult;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import meteordevelopment.meteorclient.utils.world.BlockUtils;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.util.math.BlockPos;

public class TleAS extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final Setting<Boolean> autoJump = sgGeneral.add(new BoolSetting.Builder()
        .name("auto-jump").description("Jumps automatically while moving forward.")
        .defaultValue(true).build());
    private final Setting<Boolean> autoPlace = sgGeneral.add(new BoolSetting.Builder()
        .name("auto-place").description("Places a block below the player when a safe placement position is available.")
        .defaultValue(true).build());
    private final Setting<Integer> delay = sgGeneral.add(new IntSetting.Builder()
        .name("place-delay").description("Ticks between automatic placement attempts.")
        .defaultValue(2).min(1).max(10).sliderRange(1, 10).build());

    private int ticks;

    public TleAS() {
        super(Categories.Movement, "TleAS", "Basic automatic jump and underfoot block placement for bridging.");
    }

    @Override
    public void onActivate() {
        ticks = 0;
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;
        if (!mc.options.forwardKey.isPressed()) return;

        if (autoJump.get() && mc.player.isOnGround()) mc.player.jump();
        if (!autoPlace.get() || ++ticks < delay.get()) return;
        ticks = 0;

        FindItemResult blocks = InvUtils.findInHotbar(stack -> !stack.isEmpty() && stack.getItem() instanceof net.minecraft.item.BlockItem);
        if (!blocks.found()) return;

        BlockPos placePos = mc.player.getBlockPos().offset(mc.player.getHorizontalFacing().getOpposite()).down();
        if (mc.world.getBlockState(placePos).isAir() && BlockUtils.canPlace(placePos)) {
            BlockUtils.place(placePos, blocks, true, 50, true, false, false);
        }
    }
}
