package com.slimeshot.client;

import com.slimeshot.SlimeBeamEntity;
import com.slimeshot.SlimeShot;

import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Draws the straight white slime line as a thin rope that gently wobbles in thickness. */
public class SlimeBeamRenderer extends EntityRenderer<SlimeBeamEntity> {
    private static final Identifier TEX = Identifier.of(SlimeShot.MOD_ID, "textures/entity/slime_puddle.png");

    // change these to make the line thinner or thicker (half-width in blocks)
    private static final float CORE_RADIUS = 0.05f;
    private static final float SHELL_RADIUS = 0.085f;

    public SlimeBeamRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
    }

    @Override
    public Identifier getTexture(SlimeBeamEntity entity) {
        return TEX;
    }

    @Override
    public boolean shouldRender(SlimeBeamEntity entity, Frustum frustum, double x, double y, double z) {
        return true;
    }

    @Override
    public void render(SlimeBeamEntity e, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vcp, int light) {
        Vec3d s = e.getStartOffset();
        Vec3d d = e.getEndOffset().subtract(s);
        double len = d.length();
        if (len < 0.05) {
            return;
        }
        Vec3d dir = d.multiply(1.0 / len);
        Vec3d ref = Math.abs(dir.y) > 0.95 ? new Vec3d(1, 0, 0) : new Vec3d(0, 1, 0);
        Vec3d right = dir.crossProduct(ref).normalize();
        Vec3d up = right.crossProduct(dir).normalize();

        float t = e.age + tickDelta;
        VertexConsumer vc = vcp.getBuffer(RenderLayer.getEntityTranslucent(TEX));
        MatrixStack.Entry m = matrices.peek();
        int glow = LightmapTextureManager.MAX_LIGHT_COORDINATE;

        tube(m, vc, glow, s, dir, right, up, len, SHELL_RADIUS, 0.35f, t);
        tube(m, vc, glow, s, dir, right, up, len, CORE_RADIUS, 0.9f, t);
    }

    private static void tube(MatrixStack.Entry m, VertexConsumer vc, int light, Vec3d s, Vec3d dir,
                             Vec3d right, Vec3d up, double len, float radius, float alpha, float t) {
        int segs = Math.max(1, (int) Math.ceil(len / 0.5));
        double[][] corners = {{1, 1}, {-1, 1}, {-1, -1}, {1, -1}};
        for (int i = 0; i < segs; i++) {
            double a = len * i / segs;
            double b = len * (i + 1) / segs;
            float ra = radius * (1f + 0.18f * MathHelper.sin((float) a * 2.2f - t * 1.1f));
            float rb = radius * (1f + 0.18f * MathHelper.sin((float) b * 2.2f - t * 1.1f));
            for (int k = 0; k < 4; k++) {
                double[] c0 = corners[k];
                double[] c1 = corners[(k + 1) % 4];
                Vec3d n = right.multiply((c0[0] + c1[0]) * 0.5).add(up.multiply((c0[1] + c1[1]) * 0.5)).normalize();
                vertex(m, vc, light, point(s, dir, right, up, a, c0, ra), 0.3f, 0.7f, alpha, n);
                vertex(m, vc, light, point(s, dir, right, up, a, c1, ra), 0.7f, 0.7f, alpha, n);
                vertex(m, vc, light, point(s, dir, right, up, b, c1, rb), 0.7f, 0.3f, alpha, n);
                vertex(m, vc, light, point(s, dir, right, up, b, c0, rb), 0.3f, 0.3f, alpha, n);
            }
        }
    }

    private static Vec3d point(Vec3d s, Vec3d dir, Vec3d right, Vec3d up, double along, double[] c, float r) {
        return s.add(dir.multiply(along)).add(right.multiply(c[0] * r)).add(up.multiply(c[1] * r));
    }

    private static void vertex(MatrixStack.Entry m, VertexConsumer vc, int light, Vec3d p,
                               float u, float v, float a, Vec3d n) {
        vc.vertex(m, (float) p.x, (float) p.y, (float) p.z)
                .color(1f, 1f, 1f, a)
                .texture(u, v)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(light)
                .normal(m, (float) n.x, (float) n.y, (float) n.z);
    }
}
