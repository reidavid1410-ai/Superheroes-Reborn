
package com.superheroes.swing.client;

import com.superheroes.EquipmentVisuals;
import com.superheroes.Mark3ArmorRegistry;
import com.superheroes.ModItems;
import com.superheroes.SuperheroesClient;
import com.superheroes.swing.PendulumPhysics;
import com.superheroes.swing.SwingConstants;
import com.superheroes.swing.SwingNetworking;
import com.superheroes.swing.V3;
import com.superheroes.swing.WebAnchorDetector;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.MovementType;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

public final class ClientSwingController {
   private static boolean active;
   private static int swingId;
   private static int nextSwingId;
   private static BlockPos anchorBlock = BlockPos.ORIGIN;
   private static Vec3d anchorPoint = Vec3d.ZERO;
   private static double ropeLength;
   private static boolean needsRelease;
   private static int blockedTicks;
   private static int glideTicks;

   private ClientSwingController() {
   }

   public static void initialize() {
      ClientTickEvents.START_CLIENT_TICK.register(ClientSwingController::tick);
      ClientPlayNetworking.registerGlobalReceiver(
         SwingNetworking.StatePayload.ID,
         (payload, context) -> context.client().execute(() -> onServerState(payload))
      );
      ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> reset());
      ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> reset());
      WebRopeRenderer.initialize();
   }

   public static boolean isSwinging() {
      return active;
   }

   private static void reset() {
      active = false;
      needsRelease = false;
      blockedTicks = 0;
      glideTicks = 0;
      WebRopeRegistry.clear();
   }

   private static void tick(MinecraftClient client) {
      ClientPlayerEntity player = client.player;

      if (player == null || client.world == null) {
         reset();
         return;
      }

      boolean pressed = SuperheroesClient.getWebSwingKey().isPressed();

      if (!pressed) {
         needsRelease = false;
         if (active) {
            stop(player, true, true);
         }
      } else if (!active && !needsRelease) {
         needsRelease = true;
         tryStart(client, player);
      }

      if (active) {
         validate(client, player);
      }
   }

   private static void tryStart(MinecraftClient client, ClientPlayerEntity player) {
      if (!EquipmentVisuals.hasWebShooters(player.getUuid())) {
         player.sendMessage(
            Text.literal("§cNo se detectan los lanzatelarañas equipados."),
            true
         );
         return;
      }

      if (!canSwingNow(player) || ironManFlightActive(player)) {
         return;
      }

      if (sharesInteractionKey(client) && !handsAreFree(player)) {
         return;
      }

      Optional<WebAnchorDetector.Anchor> found = WebAnchorDetector.find(
         client.world,
         player,
         player.getCameraPosVec(1.0F),
         player.getRotationVec(1.0F),
         SwingConstants.MAX_RANGE
      );

      if (found.isEmpty()) {
         player.sendMessage(
            Text.literal("§7No hay ninguna superficie donde enganchar la telaraña."),
            true
         );
         return;
      }

      WebAnchorDetector.Anchor anchor = found.get();
      double distance = player.getBoundingBox().getCenter().distanceTo(anchor.point());

      if (distance < SwingConstants.MIN_ROPE) {
         player.sendMessage(
            Text.literal("§7Demasiado cerca para balancearse."),
            true
         );
         return;
      }

      active = true;
      swingId = ++nextSwingId;
      anchorBlock = anchor.block();
      anchorPoint = anchor.point();
      ropeLength = distance;
      blockedTicks = 0;
      glideTicks = 0;
      player.fallDistance = 0.0F;

      WebRopeRegistry.put(player.getUuid(), anchorPoint, ropeLength);

      ClientPlayNetworking.send(
         new SwingNetworking.StartPayload(
            swingId,
            anchorBlock,
            anchorPoint.x,
            anchorPoint.y,
            anchorPoint.z,
            ropeLength
         )
      );
   }

   private static void stop(
      ClientPlayerEntity player,
      boolean notifyServer,
      boolean glide
   ) {
      if (!active) {
         return;
      }

      active = false;
      blockedTicks = 0;
      glideTicks = glide ? SwingConstants.GLIDE_TICKS : 0;

      WebRopeRegistry.remove(player.getUuid());

      if (notifyServer) {
         ClientPlayNetworking.send(
            new SwingNetworking.StopPayload(swingId)
         );
      }
   }

   private static boolean ironManFlightActive(ClientPlayerEntity player) {
      return SuperheroesClient.isFlightEnabled()
         && player.getEquippedStack(EquipmentSlot.CHEST)
            .isOf(Mark3ArmorRegistry.MARK3_CHESTPLATE);
   }

   private static boolean canSwingNow(ClientPlayerEntity player) {
      return player.isAlive()
         && !player.isSpectator()
         && !player.hasVehicle()
         && !player.isFallFlying()
         && !player.getAbilities().flying
         && !player.isTouchingWater()
         && !player.isInLava();
   }

   private static void validate(
      MinecraftClient client,
      ClientPlayerEntity player
   ) {
      if (!canSwingNow(player)
         || ironManFlightActive(player)
         || !EquipmentVisuals.hasWebShooters(player.getUuid())) {
         stop(player, true, false);
         return;
      }

      World world = client.world;

      if (!WebAnchorDetector.isSolid(world, anchorBlock)) {
         stop(player, true, true);
         return;
      }

      Vec3d center = player.getBoundingBox().getCenter();

      BlockHitResult hit = world.raycast(
         new RaycastContext(
            center,
            anchorPoint,
            RaycastContext.ShapeType.COLLIDER,
            RaycastContext.FluidHandling.NONE,
            player
         )
      );

      boolean blocked = hit.getType() == HitResult.Type.BLOCK
         && hit.getPos().distanceTo(anchorPoint) > 1.0;

      blockedTicks = blocked ? blockedTicks + 1 : 0;

      if (blockedTicks >= SwingConstants.BLOCKED_TICKS_TO_CUT) {
         stop(player, true, true);
      }
   }

   private static boolean sharesInteractionKey(MinecraftClient client) {
      KeyBinding swingKey = SuperheroesClient.getWebSwingKey();
      GameOptions options = client.options;

      return swingKey.equals(options.useKey)
         || swingKey.equals(options.attackKey)
         || swingKey.equals(options.pickItemKey);
   }

   private static boolean handsAreFree(ClientPlayerEntity player) {
      return isWebHandOk(player.getMainHandStack())
         && isWebHandOk(player.getOffHandStack());
   }

   private static boolean isWebHandOk(ItemStack stack) {
      return stack.isEmpty() || stack.isOf(ModItems.WEB_SHOOTERS);
   }

   private static void onServerState(SwingNetworking.StatePayload payload) {
      ClientPlayerEntity self = MinecraftClient.getInstance().player;

      if (self != null && payload.playerId().equals(self.getUuid())) {
         if (!payload.active() && active && payload.swingId() == swingId) {
            stop(self, false, false);
         }

         return;
      }

      UUID id = payload.playerId();

      if (payload.active()) {
         WebRopeRegistry.put(
            id,
            new Vec3d(payload.x(), payload.y(), payload.z()),
            payload.ropeLength()
         );
      } else {
         WebRopeRegistry.remove(id);
      }
   }

   public static boolean travel(ClientPlayerEntity player, Vec3d input) {
      if (!active && glideTicks <= 0) {
         return false;
      }

      if (!active) {
         if (player.isOnGround()
            || player.isTouchingWater()
            || player.isInLava()
            || player.isFallFlying()
            || player.hasVehicle()
            || player.getAbilities().flying
            || ironManFlightActive(player)) {
            glideTicks = 0;
            return false;
         }

         glideTicks--;
      }

      V3 desired = desiredDirection(input, player.getYaw());
      V3 velocity = toV3(player.getVelocity());
      PendulumPhysics.Step step;

      if (active) {
         V3 center = toV3(player.getBoundingBox().getCenter());

         step = PendulumPhysics.swingStep(
            center,
            velocity,
            toV3(anchorPoint),
            ropeLength,
            desired
         );
      } else {
         step = PendulumPhysics.glideStep(velocity, desired);
      }

      Vec3d move = toVec(step.move());

      player.setVelocity(toVec(step.velocity()));
      player.move(MovementType.SELF, move);

      if (active) {
         player.fallDistance = 0.0F;

         if (player.isOnGround()) {
            Vec3d after = player.getVelocity();

            player.setVelocity(
               after.x * SwingConstants.GROUND_FRICTION,
               after.y,
               after.z * SwingConstants.GROUND_FRICTION
            );
         }
      }

      return true;
   }

   private static V3 desiredDirection(Vec3d input, float yawDegrees) {
      double lengthSq = input.x * input.x + input.z * input.z;

      if (lengthSq < 1.0E-7) {
         return V3.ZERO;
      }

      double scale = lengthSq > 1.0
         ? 1.0 / Math.sqrt(lengthSq)
         : 1.0;

      double sideways = input.x * scale;
      double forward = input.z * scale;
      double yaw = Math.toRadians(yawDegrees);
      double sin = Math.sin(yaw);
      double cos = Math.cos(yaw);

      return new V3(
         sideways * cos - forward * sin,
         0.0,
         forward * cos + sideways * sin
      );
   }

   private static V3 toV3(Vec3d v) {
      return new V3(v.x, v.y, v.z);
   }

   private static Vec3d toVec(V3 v) {
      return new Vec3d(v.x(), v.y(), v.z());
   }
}
