package com.slimeshot;

import java.util.List;

import net.minecraft.block.ShapeContext;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.RaycastContext;

/** Helpers for what happens where the slime lands: flying droplets, puddles, sounds. No particles. */
public final class SlimeSplash {
    private SlimeSplash() {}

    /** Finds the ground up to 5 blocks below a point, or null. */
    public static Vec3d groundBelow(ServerWorld w, Vec3d from) {
        BlockHitResult r = w.raycast(new RaycastContext(
                from.add(0, 0.2, 0), from.add(0, -5.0, 0),
                RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, ShapeContext.absent()));
        return r.getType() == HitResult.Type.BLOCK ? r.getPos() : null;
    }

    /** Creates a puddle, or grows/refreshes one that is already there. */
    public static void puddle(ServerWorld w, Vec3d pos, float size) {
        Box box = new Box(pos.x - 0.7, pos.y - 0.3, pos.z - 0.7, pos.x + 0.7, pos.y + 0.4, pos.z + 0.7);
        List<SlimePuddleEntity> near = w.getEntitiesByClass(SlimePuddleEntity.class, box, e -> true);
        if (!near.isEmpty()) {
            near.get(0).refresh(0.08f);
            return;
        }
        SlimePuddleEntity p = new SlimePuddleEntity(SlimeShot.SLIME_PUDDLE, w);
        p.setPosition(pos.x, pos.y, pos.z);
        p.setup(size);
        w.spawnEntity(p);
    }

    /** Throws a few small slime droplets away from the surface. */
    public static void spray(ServerWorld w, Vec3d pos, Vec3d normal, int count) {
        Random r = w.getRandom();
        for (int i = 0; i < count; i++) {
            SlimeBlobEntity drop = new SlimeBlobEntity(SlimeShot.SLIME_BLOB, w);
            drop.setPosition(pos.x, pos.y, pos.z);
            Vec3d v = normal.multiply(0.2 + r.nextDouble() * 0.25)
                    .add((r.nextDouble() - 0.5) * 0.25, 0.05 + r.nextDouble() * 0.2, (r.nextDouble() - 0.5) * 0.25);
            drop.setVelocity(v);
            w.spawnEntity(drop);
        }
    }

    public static void sound(ServerWorld w, Vec3d p) {
        float pitch = 0.8f + w.getRandom().nextFloat() * 0.3f;
        w.playSound(null, p.x, p.y, p.z, SoundEvents.ENTITY_SLIME_SQUISH, SoundCategory.BLOCKS, 1.0f, pitch);
        w.playSound(null, p.x, p.y, p.z, SoundEvents.BLOCK_SLIME_BLOCK_BREAK, SoundCategory.BLOCKS, 0.8f, pitch);
    }
}
