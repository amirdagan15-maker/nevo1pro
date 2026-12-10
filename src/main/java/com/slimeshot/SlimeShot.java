package com.slimeshot;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class SlimeShot implements ModInitializer {
    public static final String MOD_ID = "slimeshot";

    public static final Item SLIME_BLASTER = Registry.register(
            Registries.ITEM,
            Identifier.of(MOD_ID, "slime_blaster"),
            new SlimeBlasterItem(new Item.Settings().maxCount(1)));

    public static final EntityType<SlimeBlobEntity> SLIME_BLOB = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(MOD_ID, "slime_blob"),
            EntityType.Builder.<SlimeBlobEntity>create(SlimeBlobEntity::new, SpawnGroup.MISC)
                    .dimensions(0.25f, 0.25f)
                    .maxTrackingRange(6)
                    .trackingTickInterval(2)
                    .build("slime_blob"));

    public static final EntityType<SlimePuddleEntity> SLIME_PUDDLE = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(MOD_ID, "slime_puddle"),
            EntityType.Builder.<SlimePuddleEntity>create(SlimePuddleEntity::new, SpawnGroup.MISC)
                    .dimensions(3.0f, 0.1f)
                    .maxTrackingRange(8)
                    .trackingTickInterval(20)
                    .build("slime_puddle"));

    public static final EntityType<SlimeBeamEntity> SLIME_BEAM = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(MOD_ID, "slime_beam"),
            EntityType.Builder.<SlimeBeamEntity>create(SlimeBeamEntity::new, SpawnGroup.MISC)
                    .dimensions(0.5f, 0.5f)
                    .maxTrackingRange(10)
                    .trackingTickInterval(2)
                    .build("slime_beam"));

    @Override
    public void onInitialize() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> entries.add(SLIME_BLASTER));
        ServerTickEvents.END_SERVER_TICK.register(SlimeStream::tick);
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                SlimeBlasterItem.forget(handler.getPlayer().getUuid()));
    }
}
