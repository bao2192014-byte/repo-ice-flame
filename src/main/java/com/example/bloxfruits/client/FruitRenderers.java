package com.example.bloxfruits.client;

import com.example.bloxfruits.BloxFruits;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** Full-bright textured quads for every ability entity. */
public class FruitRenderers<T extends Entity> extends EntityRenderer<T> {
    public enum Shape {
        BULLET("fire_orb"), COLUMN("fire_column"), EMPEROR("flame_emperor"), SPEAR("ice_spear"), BIRD("ice_wing");
        final ResourceLocation texture;
        Shape(String name) { texture = new ResourceLocation(BloxFruits.ID, "textures/entity/" + name + ".png"); }
    }
    private static final ResourceLocation FROST = new ResourceLocation(BloxFruits.ID, "textures/entity/frost_glow.png");

    private final Shape shape;

    public FruitRenderers(EntityRendererProvider.Context context, Shape shape) {
        super(context);
        this.shape = shape;
    }

    @Override
    public void render(T entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        float age = entity.tickCount + partial;
        pose.pushPose();
        pose.translate(0, entity.getBbHeight() / 2, 0);
        switch (shape) {
            case BULLET -> billboard(pose, buffers, shape.texture, 0.9f, age * 30);
            case EMPEROR -> {
                float size = Math.min(5f, 0.8f + age * 0.3f);
                billboard(pose, buffers, shape.texture, size, age * 9);
                billboard(pose, buffers, shape.texture, size * 0.7f, -age * 14);
            }
            case COLUMN -> {
                pose.translate(0, -entity.getBbHeight() / 2, 0);
                float height = Math.min(7f, age * 1.2f);
                float width = 2.4f + Mth.sin(age) * 0.3f;
                VertexConsumer vc = buffers.getBuffer(RenderType.entityTranslucentEmissive(shape.texture));
                for (int i = 0; i < 4; i++) {
                    pose.pushPose();
                    pose.mulPose(Axis.YP.rotationDegrees(i * 45 + age * 20));
                    quad(pose, vc, -width / 2, 0, 0, width / 2, 0, 0, width / 2, height, 0, -width / 2, height, 0);
                    pose.popPose();
                }
            }
            case SPEAR -> {
                aim(pose, entity);
                VertexConsumer vc = buffers.getBuffer(RenderType.entityTranslucentEmissive(shape.texture));
                for (int i = 0; i < 2; i++) {
                    pose.pushPose();
                    pose.mulPose(Axis.ZP.rotationDegrees(i * 90 + 45));
                    // Texture runs along +Z, the direction of flight
                    quad(pose, vc, 0, -0.25f, -1.4f, 0, -0.25f, 1.0f, 0, 0.25f, 1.0f, 0, 0.25f, -1.4f);
                    pose.popPose();
                }
            }
            case BIRD -> {
                aim(pose, entity);
                float flap = Mth.sin(age * 0.8f) * 30;
                VertexConsumer vc = buffers.getBuffer(RenderType.entityTranslucentEmissive(shape.texture));
                for (int side = -1; side <= 1; side += 2) {
                    pose.pushPose();
                    pose.mulPose(Axis.ZP.rotationDegrees(side * flap));
                    quad(pose, vc, 0, 0, -1.2f, side * 3.2f, 0, -1.2f, side * 3.2f, 0, 0.9f, 0, 0, 0.9f);
                    pose.popPose();
                }
                // Tail
                quad(pose, vc, -0.5f, 0, -0.5f, -0.5f, 0, -2.6f, 0.5f, 0, -2.6f, 0.5f, 0, -0.5f);
                billboard(pose, buffers, FROST, 1.6f, age * 6);
                pose.translate(0, 0.2, 1.1);
                billboard(pose, buffers, FROST, 0.8f, -age * 10);
            }
        }
        pose.popPose();
        super.render(entity, yaw, partial, pose, buffers, light);
    }

    private static void aim(PoseStack pose, Entity entity) {
        pose.mulPose(Axis.YP.rotationDegrees(entity.getYRot()));
        pose.mulPose(Axis.XP.rotationDegrees(entity.getXRot()));
    }

    private void billboard(PoseStack pose, MultiBufferSource buffers, ResourceLocation texture, float size, float spin) {
        pose.pushPose();
        pose.mulPose(entityRenderDispatcher.cameraOrientation());
        pose.mulPose(Axis.ZP.rotationDegrees(spin));
        float h = size / 2;
        quad(pose, buffers.getBuffer(RenderType.entityTranslucentEmissive(texture)),
                -h, -h, 0, h, -h, 0, h, h, 0, -h, h, 0);
        pose.popPose();
    }

    private static void quad(PoseStack pose, VertexConsumer vc, float x1, float y1, float z1, float x2, float y2, float z2,
                             float x3, float y3, float z3, float x4, float y4, float z4) {
        Matrix4f m = pose.last().pose();
        Matrix3f n = pose.last().normal();
        vertex(vc, m, n, x1, y1, z1, 0, 1);
        vertex(vc, m, n, x2, y2, z2, 1, 1);
        vertex(vc, m, n, x3, y3, z3, 1, 0);
        vertex(vc, m, n, x4, y4, z4, 0, 0);
    }

    private static void vertex(VertexConsumer vc, Matrix4f m, Matrix3f n, float x, float y, float z, float u, float v) {
        vc.vertex(m, x, y, z).color(255, 255, 255, 255).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT).normal(n, 0, 1, 0).endVertex();
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) { return shape.texture; }
}
