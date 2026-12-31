package com.example.spawneresp;

import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.phys.Vec3;

public class ExtraElytra extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<Boolean> instantFly = sgGeneral.add(new BoolSetting.Builder()
        .name("instant-fly")
        .description("Jump once and hold to start flying, without double jumping.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> speedControl = sgGeneral.add(new BoolSetting.Builder()
        .name("speed-control")
        .description("Forward speeds you up and back slows you down.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Double> acceleration = sgGeneral.add(new DoubleSetting.Builder()
        .name("acceleration")
        .description("Speed added or removed each tick.")
        .defaultValue(0.05)
        .range(0.01, 0.2)
        .sliderRange(0.01, 0.2)
        .visible(speedControl::get)
        .build()
    );

    private final Setting<Boolean> heightControl = sgGeneral.add(new BoolSetting.Builder()
        .name("height-control")
        .description("Jump moves you up and sneak moves you down.")
        .defaultValue(false)
        .build()
    );

    private final Setting<Boolean> stopInWater = sgGeneral.add(new BoolSetting.Builder()
        .name("stop-in-water")
        .description("Stops flying when you touch water.")
        .defaultValue(true)
        .build()
    );

    public ExtraElytra() {
        super(Categories.Movement, "extra-elytra", "Makes elytra flying easier.");
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.player == null) return;
        if (!mc.player.getItemBySlot(EquipmentSlot.CHEST).has(DataComponents.GLIDER)) return;

        if (mc.player.isFallFlying()) {
            if (stopInWater.get() && mc.player.isInWater()) {
                sendStartStop();
                return;
            }

            controlFlight();
        }
        else if (instantFly.get() && mc.options.keyJump.isDown() && !mc.player.onGround() && !mc.player.getAbilities().flying) {
            if (mc.player.tryToStartFallFlying()) sendStartStop();
        }
    }

    private void controlFlight() {
        Vec3 velocity = mc.player.getDeltaMovement();
        double x = velocity.x;
        double y = velocity.y;
        double z = velocity.z;

        if (speedControl.get()) {
            double yaw = Math.toRadians(mc.player.getYRot());
            double direction = 0;
            if (mc.options.keyUp.isDown()) direction += 1;
            if (mc.options.keyDown.isDown()) direction -= 1;

            x -= Math.sin(yaw) * acceleration.get() * direction;
            z += Math.cos(yaw) * acceleration.get() * direction;
        }

        if (heightControl.get()) {
            if (mc.options.keyJump.isDown()) y += 0.08;
            if (mc.options.keyShift.isDown()) y -= 0.04;
        }

        mc.player.setDeltaMovement(x, y, z);
    }

    // The server uses the same packet to start flying and to stop again.
    private void sendStartStop() {
        mc.getConnection().send(new ServerboundPlayerCommandPacket(mc.player, ServerboundPlayerCommandPacket.Action.START_FALL_FLYING));
    }
}
