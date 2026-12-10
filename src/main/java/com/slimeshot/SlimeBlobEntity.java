package com.slimeshot;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** A small white slime droplet that flies off where the line hits, falls, and leaves a tiny splat. */
public class SlimeBlobEntity extends ThrownItemEntity {
    public SlimeBlobEntity(EntityType<? extends SlimeBlobEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected Item getDefaultItem() {
        return Items.SLIME_BALL;
    }

    @Override
    public void tick() {
        super.tick();
        if (!getWorld().isClient && age > 40) {
            discard();
        }
    }

    @Override
    protected void onCollision(HitResult hit) {
        super.onCollision(hit);
        if (getWorld() instanceof ServerWorld sw) {
            if (hit instanceof BlockHitResult bhit && bhit.getSide() == Direction.UP) {
                SlimeSplash.puddle(sw, hit.getPos(), 0.4f);
            }
            discard();
        }
    }
}
