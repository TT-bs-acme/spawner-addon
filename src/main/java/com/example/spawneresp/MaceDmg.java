package com.example.spawneresp;

import meteordevelopment.meteorclient.events.entity.player.AttackEntityEvent;
import meteordevelopment.meteorclient.mixininterface.IServerboundMovePlayerPacket;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.MaceItem;

public class MaceDmg extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<Double> height = sgGeneral.add(new DoubleSetting.Builder()
        .name("height")
        .description("Fake fall height in blocks. Lower it if hits do not get stronger.")
        .defaultValue(22)
        .range(2, 22)
        .sliderRange(2, 22)
        .build()
    );

    public MaceDmg() {
        super(Categories.Combat, "mace-dmg", "Makes mace hits count as a long fall.");
    }

    @EventHandler
    private void onAttack(AttackEntityEvent event) {
        if (!(event.entity instanceof LivingEntity)) return;
        if (!(mc.player.getMainHandItem().getItem() instanceof MaceItem)) return;
        if (mc.player.isFallFlying() || mc.player.isInWater()) return;

        // Extra packets first, so the server accepts the long move that follows.
        for (int i = 0; i < 4; i++) sendPosition(0);

        sendPosition(height.get());
        sendPosition(0);
    }

    private void sendPosition(double offset) {
        ServerboundMovePlayerPacket packet = new ServerboundMovePlayerPacket.Pos(
            mc.player.getX(), mc.player.getY() + offset, mc.player.getZ(), false, false
        );

        // Same tag Criticals uses, so other Meteor modules leave the packet alone.
        ((IServerboundMovePlayerPacket) packet).meteor$setTag(1337);
        mc.player.connection.send(packet);
    }
}
