package com.superheroes.swing.client;

import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Arm;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public final class WebRopeRenderer {
   private static final int SEGMENTS = 14;
   private static final float HALF_WIDTH = 0.025F;
   private static final int FULL_BRIGHT = 15728880;

   private WebRopeRenderer() {
   }

   public static void initialize() {
      WorldRenderEvents.AFTER_ENTITIES.register(WebRopeRenderer::render);
   }

   private static void render(WorldRenderContext context) {
      MinecraftClient client = MinecraftClient.getInstance();
      ClientWorld world = client.world;
      VertexConsumerProvider consumers = context.consumers();
      MatrixStack matrices = context.matrixStack();

      if (world == null || consumers == null || matrices == null || WebRopeRegistry.isEmpty()) {
         return;
      }

      Vec3d camera = context.camera().getPos();
      float tickDelta = client.getRenderTickCounter().getTickDelta(false);
      Matrix4f matrix = matrices.peek().getPositionMatrix();

      for (Map.Entry<UUID, WebRopeRegistry.Rope> entry : WebRopeRegistry.entries().entrySet()) {
         PlayerEntity player = world.getPlayerByUuid(entry.getKey());

         if (player == null) {
            continue;
         }

         WebRopeRegistry.Rope rope = entry.getValue();
         VertexConsumer buffer = consumers.getBuffer(RenderLayer.getLeash());

         drawRope(
               buffer,
               matrix,
               camera,
               handPosition(player, tickDelta),
               rope.anchor(),
               rope.length()
         );

         if (consumers instanceof VertexConsumerProvider.Immediate immediate) {
            immediate.draw(RenderLayer.getLeash());
         }
      }
   }

   private static Vec3d handPosition(PlayerEntity player, float tickDelta) {
      Vec3d base = player.getLerpedPos(tickDelta)
            .add(0.0, player.getHeight() * 0.62, 0.0);

      double yaw = Math.toRadians(player.getYaw(tickDelta));
      double side = player.getMainArm() == Arm.RIGHT ? 1.0 : -1.0;

      Vec3d forward = new Vec3d(-Math.sin(yaw), 0.0, Math.cos(yaw));
      Vec3d right = new Vec3d(-Math.cos(yaw), 0.0, -Math.sin(yaw));

      return base.add(right.multiply(0.32 * side))
            .add(forward.multiply(0.3));
   }

   private static void drawRope(
         VertexConsumer buffer,
         Matrix4f matrix,
         Vec3d camera,
         Vec3d start,
         Vec3d end,
         double ropeLength
   ) {
      double slack = Math.max(0.0, ropeLength - start.distanceTo(end));
      double sag = Math.min(2.5, slack * 0.35);

      Vec3d[] points = new Vec3d[SEGMENTS + 1];

      for (int i = 0; i <= SEGMENTS; i++) {
         double t = (double) i / SEGMENTS;
         Vec3d p = start.lerp(end, t);

         points[i] = new Vec3d(
               p.x,
               p.y - sag * 4.0 * t * (1.0 - t),
               p.z
         );
      }

      for (int i = 0; i <= SEGMENTS; i++) {
         Vec3d p = points[i];

         Vec3d direction = i < SEGMENTS
               ? points[i + 1].subtract(p)
               : p.subtract(points[i - 1]);

         Vec3d relative = p.subtract(camera);
         Vec3d side = direction.crossProduct(relative);

         if (side.lengthSquared() < 1.0E-8) {
            side = new Vec3d(0.0, 1.0, 0.0);
         }

         side = side.normalize().multiply(HALF_WIDTH);

         float shade = i % 2 == 0 ? 0.97F : 0.8F;

         buffer.vertex(
               matrix,
               (float) (relative.x - side.x),
               (float) (relative.y - side.y),
               (float) (relative.z - side.z)
         ).color(shade, shade, shade, 1.0F).light(FULL_BRIGHT);

         buffer.vertex(
               matrix,
               (float) (relative.x + side.x),
               (float) (relative.y + side.y),
               (float) (relative.z + side.z)
         ).color(shade, shade, shade, 1.0F).light(FULL_BRIGHT);
      }
   }
}
