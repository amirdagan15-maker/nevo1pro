package com.slimeshot.client;

import com.slimeshot.SlimeBlobEntity;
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

/** Small, glossy, see-through white slime droplet with a squishy wobble. */
public class SlimeBlobRenderer extends EntityRenderer<SlimeBlobEntity> {
    private static final Identifier SLIME_TEX = Identifier.of(SlimeShot.MOD_ID, "textures/entity/slime_blob.png");

    public SlimeBlobRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
    }

    @Override
    public Identifier getTexture(SlimeBlobEntity entity) {
        return SLIME_TEX;
    }

    @Override
    public void render(SlimeBlobEntity e, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vcp, int light) {
        matrices.push();
        float t = e.age + tickDelta;
        float wob = MathHelper.sin(t * 1.6f) * 0.2f;
        matrices.translate(0.0, 0.06, 0.0);
        matrices.scale(1f - wob * 0.5f, 1f + wob, 1f - wob * 0.5f);
        MatrixStack.Entry entry = matrices.peek();
        VertexConsumer vc = vcp.getBuffer(RenderLayer.getEntityTranslucent(SLIME_TEX));
        cube(entry, vc, 0.07f, light, 0.9f);
        cube(entry, vc, 0.085f, light, 0.35f);
        matrices.pop();
    }

    private static void cube(MatrixStack.Entry m, VertexConsumer vc, float s, int light, float a) {
        quad(m, vc, light, a, 0, 0, 1,   -s, -s, s,   s, -s, s,   s, s, s,   -s, s, s);
        quad(m, vc, light, a, 0, 0, -1,  s, -s, -s,  -s, -s, -s,  -s, s, -s,  s, s, -s);
        quad(m, vc, light, a, 1, 0, 0,   s, -s, s,   s, -s, -s,  s, s, -s,   s, s, s);
        quad(m, vc, light, a, -1, 0, 0,  -s, -s, -s, -s, -s, s,  -s, s, s,   -s, s, -s);
        quad(m, vc, light, a, 0, 1, 0,   -s, s, s,   s, s, s,    s, s, -s,   -s, s, -s);
        quad(m, vc, light, a, 0, -1, 0,  -s, -s, -s, s, -s, -s,  s, -s, s,   -s, -s, s);
    }

    private static void quad(MatrixStack.Entry m, VertexConsumer vc, int light, float a,
                             float nx, float ny, float nz,
                             float x1, float y1, float z1, float x2, float y2, float z2,
                             float x3, float y3, float z3, float x4, float y4, float z4) {
        vertex(m, vc, x1, y1, z1, 0f, 1f, a, light, nx, ny, nz);
        vertex(m, vc, x2, y2, z2, 1f, 1f, a, light, nx, ny, nz);
        vertex(m, vc, x3, y3, z3, 1f, 0f, a, light, nx, ny, nz);
        vertex(m, vc, x4, y4, z4, 0f, 0f, a, light, nx, ny, nz);
    }

    private static void vertex(MatrixStack.Entry m, VertexConsumer vc, float x, float y, float z,
                               float u, float v, float a, int light, float nx, float ny, float nz) {
        vc.vertex(m, x, y, z)
                .color(1f, 1f, 1f, a)
                .texture(u, v)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(light)
                .normal(m, nx, ny, nz);
    }
}
