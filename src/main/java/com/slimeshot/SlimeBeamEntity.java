package com.slimeshot;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** One straight, white, slimy line from the shooter to whatever it hits. Drawn by SlimeBeamRenderer. */
public class SlimeBeamEntity extends Entity {
    private static final TrackedData<Float> SX = DataTracker.registerData(SlimeBeamEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Float> SY = DataTracker.registerData(SlimeBeamEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Float> SZ = DataTracker.registerData(SlimeBeamEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Float> EX = DataTracker.registerData(SlimeBeamEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Float> EY = DataTracker.registerData(SlimeBeamEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Float> EZ = DataTracker.registerData(SlimeBeamEntity.class, TrackedDataHandlerRegistry.FLOAT);

    public SlimeBeamEntity(EntityType<? extends SlimeBeamEntity> type, World world) {
        super(type, world);
        this.noClip = true;
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        builder.add(SX, 0f);
        builder.add(SY, 0f);
        builder.add(SZ, 0f);
        builder.add(EX, 0f);
        builder.add(EY, 0f);
        builder.add(EZ, 1f);
    }

    /** Sets the line, stored relative to this entity's position. */
    public void setLine(Vec3d start, Vec3d end) {
        Vec3d base = getPos();
        this.dataTracker.set(SX, (float) (start.x - base.x));
        this.dataTracker.set(SY, (float) (start.y - base.y));
        this.dataTracker.set(SZ, (float) (start.z - base.z));
        this.dataTracker.set(EX, (float) (end.x - base.x));
        this.dataTracker.set(EY, (float) (end.y - base.y));
        this.dataTracker.set(EZ, (float) (end.z - base.z));
    }

    public Vec3d getStartOffset() {
        return new Vec3d(this.dataTracker.get(SX), this.dataTracker.get(SY), this.dataTracker.get(SZ));
    }

    public Vec3d getEndOffset() {
        return new Vec3d(this.dataTracker.get(EX), this.dataTracker.get(EY), this.dataTracker.get(EZ));
    }

    @Override
    public void tick() {
        super.tick();
        if (!getWorld().isClient && this.age > 80) {
            discard(); // safety net, the stream normally removes it
        }
    }

    /** The line can be long, so never distance-cull it. */
    @Override
    public boolean shouldRender(double distance) {
        return true;
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {}

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {}
}
