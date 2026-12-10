package com.slimeshot;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

/** A white, see-through slime puddle that lies on the ground for a few seconds, then fades. */
public class SlimePuddleEntity extends Entity {
    public static final int LIFETIME_TICKS = 100; // 5 seconds
    private static final float MAX_SIZE = 1.6f;

    private static final TrackedData<Float> SIZE =
            DataTracker.registerData(SlimePuddleEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Integer> EXPIRE =
            DataTracker.registerData(SlimePuddleEntity.class, TrackedDataHandlerRegistry.INTEGER);

    public SlimePuddleEntity(EntityType<? extends SlimePuddleEntity> type, World world) {
        super(type, world);
        this.noClip = true;
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        builder.add(SIZE, 1.0f);
        builder.add(EXPIRE, 0);
    }

    public float getSize() {
        return this.dataTracker.get(SIZE);
    }

    public int getTicksLeft() {
        return this.dataTracker.get(EXPIRE) - (int) getWorld().getTime();
    }

    public void setup(float size) {
        this.dataTracker.set(SIZE, size);
        this.dataTracker.set(EXPIRE, (int) getWorld().getTime() + LIFETIME_TICKS);
    }

    /** More slime landed on the same spot: grow a little and last longer. */
    public void refresh(float extra) {
        this.dataTracker.set(SIZE, Math.min(MAX_SIZE, getSize() + extra));
        this.dataTracker.set(EXPIRE, (int) getWorld().getTime() + LIFETIME_TICKS);
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient) {
            return;
        }
        if (getTicksLeft() <= 0) {
            discard();
            return;
        }
        // sticky ground: anything standing in it is slowed
        if (this.age % 5 == 0) {
            double r = getSize() * 0.8;
            Box box = new Box(getX() - r, getY() - 0.1, getZ() - r, getX() + r, getY() + 0.6, getZ() + r);
            List<LivingEntity> inside = getWorld().getEntitiesByClass(LivingEntity.class, box, LivingEntity::isAlive);
            for (LivingEntity e : inside) {
                e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 20, 1, false, false));
            }
        }
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {}

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {}
}
