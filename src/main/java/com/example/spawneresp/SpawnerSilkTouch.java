package com.example.spawneresp;

import meteordevelopment.meteorclient.events.entity.player.StartBreakingBlockEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.Utils;
import meteordevelopment.meteorclient.utils.player.FindItemResult;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import meteordevelopment.orbit.EventHandler;
import meteordevelopment.orbit.EventPriority;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;

public class SpawnerSilkTouch extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<Boolean> swapBack = sgGeneral.add(new BoolSetting.Builder()
        .name("swap-back")
        .description("Returns to your previous item afterwards.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> protect = sgGeneral.add(new BoolSetting.Builder()
        .name("protect-spawners")
        .description("Stops you mining a spawner if no Silk Touch pickaxe is in your hotbar.")
        .defaultValue(true)
        .build()
    );

    private BlockPos target;
    private BlockPos warned;
    private boolean swapped;

    public SpawnerSilkTouch() {
        super(Categories.Player, "spawner-silk-touch", "Uses a Silk Touch pickaxe when you mine a spawner.");
    }

    @Override
    public void onActivate() {
        target = null;
        warned = null;
        swapped = false;
    }

    // Lowest priority, so this runs after AutoTool and has the last word.
    @EventHandler(priority = EventPriority.LOWEST)
    private void onStartBreakingBlock(StartBreakingBlockEvent event) {
        if (mc.player.isCreative()) return;
        if (!mc.level.getBlockState(event.blockPos).is(Blocks.SPAWNER)) return;

        if (isSilkPickaxe(mc.player.getMainHandItem())) return;

        FindItemResult pickaxe = InvUtils.findInHotbar(this::isSilkPickaxe);

        if (pickaxe.isHotbar()) {
            target = event.blockPos.immutable();
            InvUtils.swap(pickaxe.slot(), swapBack.get());
            swapped = swapBack.get();
        }
        else if (protect.get()) {
            if (!event.blockPos.equals(warned)) {
                warned = event.blockPos.immutable();
                warning("No Silk Touch pickaxe in your hotbar.");
            }
            event.cancel();
        }
    }

    @EventHandler
    private void onTick(TickEvent.Post event) {
        if (!swapped || mc.level == null) return;

        if (!mc.options.keyAttack.isDown() || !mc.level.getBlockState(target).is(Blocks.SPAWNER)) {
            InvUtils.swapBack();
            swapped = false;
        }
    }

    private boolean isSilkPickaxe(ItemStack stack) {
        return stack.is(ItemTags.PICKAXES) && Utils.hasEnchantments(stack, Enchantments.SILK_TOUCH);
    }
}
