package com.slimeshot.client;

import com.slimeshot.SlimeShot;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class SlimeShotClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(SlimeShot.SLIME_BLOB, SlimeBlobRenderer::new);
        EntityRendererRegistry.register(SlimeShot.SLIME_PUDDLE, SlimePuddleRenderer::new);
        EntityRendererRegistry.register(SlimeShot.SLIME_BEAM, SlimeBeamRenderer::new);
    }
}
