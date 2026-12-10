package com.slimeshot;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import net.minecraft.block.ShapeContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

/** Shoots one straight white line of slime for about a second. The direction is locked when you fire. */
public final class SlimeStream {
    private static final int DURATION_TICKS = 20;
    private static final double RANGE = 40.0;

    private static final List<Burst> BURSTS = new ArrayList<>();

    private static class Burst {
        final ServerPlayerEntity player;
        final Vec3d dir;
        final SlimeBeamEntity beam;
        int ticksLeft = DURATION_TICKS;

        Burst(ServerPlayerEntity player, Vec3d dir, SlimeBeamEntity beam) {
            this.player = player;
            this.dir = dir;
            this.beam = beam;
        }
    }

    private SlimeStream() {}

    private static Vec3d origin(ServerPlayerEntity p, Vec3d dir) {
        return new Vec3d(p.getX(), p.getY() + 1.0, p.getZ()).add(dir.multiply(0.5));
    }

    public static void start(ServerPlayerEntity player) {
        ServerWorld world = (ServerWorld) player.getWorld();
        Vec3d hip = new Vec3d(player.getX(), player.getY() + 1.0, player.getZ());
        // aim at whatever the crosshair points at, then lock one straight direction from the hips
        HitResult target = player.raycast(64.0, 1.0f, false);
        Vec3d dir = target.getPos().subtract(hip);
        if (dir.length() < 0.5) {
            dir = player.getRotationVec(1.0f);
        }
        dir = dir.normalize();

        SlimeBeamEntity beam = new SlimeBeamEntity(SlimeShot.SLIME_BEAM, world);
        Vec3d o = origin(player, dir);
        beam.setPosition(o.x, o.y, o.z);
        beam.setLine(o, o.add(dir));
        world.spawnEntity(beam);
        BURSTS.add(new Burst(player, dir, beam));
    }

    public static void tick(MinecraftServer server) {
        Iterator<Burst> it = BURSTS.iterator();
        while (it.hasNext()) {
            Burst b = it.next();
            if (b.ticksLeft <= 0 || b.player.isRemoved() || !b.player.isAlive() || b.beam.isRemoved()) {
                b.beam.discard();
                it.remove();
                continue;
            }
            b.ticksLeft--;
            ServerWorld world = (ServerWorld) b.player.getWorld();
            Vec3d origin = origin(b.player, b.dir);
            Vec3d far = origin.add(b.dir.multiply(RANGE));

            BlockHitResult bh = world.raycast(new RaycastContext(origin, far,
                    RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, ShapeContext.absent()));
            boolean hitBlock = bh.getType() != HitResult.Type.MISS;
            Vec3d end = hitBlock ? bh.getPos() : far;

            EntityHitResult eh = ProjectileUtil.raycast(b.player, origin, end, new Box(origin, end).expand(1.0),
                    e -> e instanceof LivingEntity && e.isAlive() && !e.isSpectator() && e != b.player,
                    end.squaredDistanceTo(origin));
            Entity hitEntity = null;
            if (eh != null) {
                hitEntity = eh.getEntity();
                end = eh.getPos();
            }

            b.beam.setLine(origin, end);

            Vec3d back = b.dir.negate();
            if (hitEntity != null) {
                ((LivingEntity) hitEntity).addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 40, 1));
                if (b.ticksLeft % 2 == 0) {
                    SlimeSplash.spray(world, end, back, 2);
                }
                if (b.ticksLeft % 3 == 0) {
                    Vec3d ground = SlimeSplash.groundBelow(world, hitEntity.getPos());
                    if (ground != null) {
                        SlimeSplash.puddle(world, ground, 0.8f);
                    }
                }
            } else if (hitBlock) {
                Vec3d n = Vec3d.of(bh.getSide().getVector());
                if (b.ticksLeft % 2 == 0) {
                    SlimeSplash.spray(world, end.add(n.multiply(0.05)), n, 2);
                }
                if (b.ticksLeft % 3 == 0) {
                    if (bh.getSide() == Direction.UP) {
                        SlimeSplash.puddle(world, end, 1.0f);
                    } else {
                        Vec3d ground = SlimeSplash.groundBelow(world, end.add(n.multiply(0.25)));
                        if (ground != null) {
                            SlimeSplash.puddle(world, ground, 0.7f);
                        }
                    }
                }
            }

            if (b.ticksLeft % 4 == 0) {
                b.player.swingHand(Hand.MAIN_HAND, true); // keep both arms pumping
            }
            if (b.ticksLeft % 4 == 0) {
                world.playSound(null, b.player.getX(), b.player.getY(), b.player.getZ(),
                        SoundEvents.ENTITY_SLIME_SQUISH_SMALL, SoundCategory.PLAYERS, 0.9f,
                        0.7f + world.getRandom().nextFloat() * 0.2f);
            }
            if (b.ticksLeft % 6 == 0 && (hitBlock || hitEntity != null)) {
                SlimeSplash.sound(world, end);
            }
        }
    }
}
