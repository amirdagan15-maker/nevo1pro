package com.slimeshot.client;

import com.slimeshot.SlimePuddleEntity;
import com.slimeshot.SlimeShot;

import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/** Draws a flat, irregular, rippling, see-through white puddle with a brighter wet core and glints. */
public class SlimePuddleRenderer extends EntityRenderer<SlimePuddleEntity> {
    private static final Identifier TEX = Identifier.of(SlimeShot.MOD_ID, "textures/entity/slime_puddle.png");
    private static final int SIDES = 14;

    public SlimePuddleRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
    }

    @Override
    public Identifier getTexture(SlimePuddleEntity entity) {
        return TEX;
    }

    @Override
    public void render(SlimePuddleEntity e, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vcp, int light) {
        float fade = MathHelper.clamp((e.getTicksLeft() - tickDelta) / 25f, 0f, 1f);
        if (fade <= 0f) {
            return;
        }
        float t = e.age + tickDelta;
        float growT = MathHelper.clamp(t / 5f, 0f, 1f);
        float grow = 1f - (1f - growT) * (1f - growT); // quick splat outwards
        float radius = e.getSize() * 0.9f * grow * (0.6f + 0.4f * fade);
        int seed = e.getId();

        VertexConsumer vc = vcp.getBuffer(RenderLayer.getEntityTranslucent(TEX));
        MatrixStack.Entry m = matrices.peek();

        disc(m, vc, light, radius, seed, t, 0f, 0f, 0.012f, 0.42f * fade);                     // wide thin film
        disc(m, vc, light, radius * 0.62f, seed + 1, t, 0f, 0f, 0.016f, 0.38f * fade);         // wetter core
        for (int i = 0; i < 3; i++) {                                                         // glints
            float ox = (rand(seed, 40 + i) - 0.5f) * radius * 1.0f;
            float oz = (rand(seed, 50 + i) - 0.5f) * radius * 1.0f;
            disc(m, vc, light, radius * 0.1f, seed + 2 + i, t, ox, oz, 0.02f, 0.75f * fade);
        }
    }

    private static void disc(MatrixStack.Entry m, VertexConsumer vc, int light, float radius, int seed,
                             float t, float cx, float cz, float y, float alpha) {
        float[] px = new float[SIDES + 1];
        float[] pz = new float[SIDES + 1];
        for (int i = 0; i <= SIDES; i++) {
            int k = i % SIDES;
            float ang = k * MathHelper.TAU / SIDES;
            float r = radius * (0.7f + 0.3f * rand(seed, k)) * (1f + 0.05f * MathHelper.sin(t * 0.35f + k));
            px[i] = cx + MathHelper.cos(ang) * r;
            pz[i] = cz + MathHelper.sin(ang) * r;
        }
        float inv = radius > 0.0001f ? 0.5f / (radius * 1.3f) : 0f;
        for (int i = 0; i < SIDES; i++) {
            vertex(m, vc, light, cx, y, cz, 0.5f, 0.5f, alpha);
            vertex(m, vc, light, px[i], y, pz[i], 0.5f + (px[i] - cx) * inv, 0.5f + (pz[i] - cz) * inv, alpha);
            vertex(m, vc, light, px[i + 1], y, pz[i + 1], 0.5f + (px[i + 1] - cx) * inv, 0.5f + (pz[i + 1] - cz) * inv, alpha);
            vertex(m, vc, light, px[i + 1], y, pz[i + 1], 0.5f + (px[i + 1] - cx) * inv, 0.5f + (pz[i + 1] - cz) * inv, alpha);
        }
    }

    private static void vertex(MatrixStack.Entry m, VertexConsumer vc, int light,
                               float x, float y, float z, float u, float v, float a) {
        vc.vertex(m, x, y, z)
                .color(1f, 1f, 1f, a)
                .texture(MathHelper.clamp(u, 0f, 1f), MathHelper.clamp(v, 0f, 1f))
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(light)
                .normal(m, 0f, 1f, 0f);
    }

    /** Deterministic pseudo-random 0..1 so a puddle keeps the same shape every frame. */
    private static float rand(int seed, int k) {
        int h = seed * 374761393 + k * 668265263;
        h = (h ^ (h >>> 13)) * 1274126177;
        h ^= h >>> 16;
        return (h & 0xFFFF) / 65535f;
    }
}
