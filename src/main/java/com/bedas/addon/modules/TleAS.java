
package com.bedas.addon.modules;

import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.player.FindItemResult;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import meteordevelopment.meteorclient.utils.world.BlockUtils;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.item.BlockItem;
import net.minecraft.util.math.BlockPos;

public class TleAS extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<Boolean> autoJump = sgGeneral.add(
        new BoolSetting.Builder().name("auto-jump")
            .defaultValue(true).build());

    private final Setting<Boolean> autoPlace = sgGeneral.add(
        new BoolSetting.Builder().name("auto-place")
            .defaultValue(true).build());

    private final Setting<Boolean> autoSprint = sgGeneral.add(
        new BoolSetting.Builder().name("auto-sprint")
            .defaultValue(true).build());

    private final Setting<Boolean> autoCamera = sgGeneral.add(
        new BoolSetting.Builder().name("auto-camera")
            .defaultValue(true).build());

    private final Setting<Double> cameraPitch = sgGeneral.add(
        new DoubleSetting.Builder().name("camera-pitch")
            .defaultValue(78).min(55).max(89)
            .sliderRange(55, 89).build());

    private final Setting<Integer> delay = sgGeneral.add(
        new IntSetting.Builder().name("place-delay")
            .defaultValue(1).min(1).max(10)
            .sliderRange(1, 10).build());

    private int ticks;
    private float oldPitch;
    private boolean changedPitch;

    public TleAS() {
        super(Categories.Movement, "TleAS",
            "Basic automatic bridging while holding forward.");
    }

    @Override
    public void onActivate() {
        ticks = 0;
        changedPitch = false;
        if (mc.player != null) oldPitch = mc.player.getPitch();
    }

    @Override
    public void onDeactivate() {
        restorePitch();
        if (mc.player != null) mc.player.setSprinting(false);
    }

    private void restorePitch() {
        if (changedPitch && mc.player != null) {
            mc.player.setPitch(oldPitch);
            changedPitch = false;
        }
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.player == null || mc.world == null ||
            mc.interactionManager == null) return;

        if (!mc.options.forwardKey.isPressed()) {
            restorePitch();
            return;
        }

        if (autoCamera.get()) {
            if (!changedPitch) {
                oldPitch = mc.player.getPitch();
                changedPitch = true;
            }
            mc.player.setPitch(cameraPitch.get().floatValue());
        }

        if (autoSprint.get()) mc.player.setSprinting(true);
        if (autoJump.get() && mc.player.isOnGround()) mc.player.jump();

        if (!autoPlace.get() || ++ticks < delay.get()) return;
        ticks = 0;

        FindItemResult blocks = InvUtils.findInHotbar(
            stack -> !stack.isEmpty() && stack.getItem() instanceof BlockItem
        );

        if (!blocks.found()) return;

        BlockPos placePos = mc.player.getBlockPos()
            .offset(mc.player.getHorizontalFacing().getOpposite()).down();

        if (mc.world.getBlockState(placePos).isAir()
            && BlockUtils.canPlace(placePos)) {
            BlockUtils.place(placePos, blocks, true, 50, true, false, false);
        }
    }
}
