package com.slimeshot;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/**
 * Pump the item (right-click) PUMPS_NEEDED times in a row and a straight line of slime shoots out.
 * Both arms are drawn pumping forward and up on every click.
 */
public class SlimeBlasterItem extends Item {
    // change this number to change how many pumps it takes
    private static final int PUMPS_NEEDED = 5;
    private static final int PUMP_TIMEOUT_TICKS = 30;

    private static final Map<UUID, PumpState> STATES = new HashMap<>();

    private static class PumpState {
        int count;
        long lastTick;
    }

    public SlimeBlasterItem(Settings settings) {
        super(settings);
    }

    public static void forget(UUID id) {
        STATES.remove(id);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);

        if (!world.isClient && player instanceof ServerPlayerEntity sp) {
            long now = world.getTime();
            PumpState state = STATES.computeIfAbsent(player.getUuid(), k -> new PumpState());
            if (now - state.lastTick > PUMP_TIMEOUT_TICKS) {
                state.count = 0;
            }
            state.count++;
            state.lastTick = now;

            if (state.count >= PUMPS_NEEDED) {
                state.count = 0;
                SlimeStream.start(sp);
                player.getItemCooldownManager().set(this, 40);
            } else {
                player.getItemCooldownManager().set(this, 5);
                world.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.BLOCK_SLIME_BLOCK_PLACE, SoundCategory.PLAYERS,
                        0.7f, 0.7f + state.count * 0.12f);
            }
        }
        return TypedActionResult.success(stack, world.isClient());
    }
}
