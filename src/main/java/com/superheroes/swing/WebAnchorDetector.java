package com.superheroes.swing;

import java.util.Optional;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

public final class WebAnchorDetector {
    private WebAnchorDetector() {
    }

    public record Anchor(BlockPos block, Vec3d point) {
    }

    public static Optional<Anchor> find(
            World world, Entity viewer, Vec3d eye, Vec3d look, double range
    ) {
        Vec3d end = eye.add(look.multiply(range));
        BlockHitResult hit = world.raycast(new RaycastContext(
                eye, end,
                RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE,
                viewer
        ));

        if (hit.getType() != HitResult.Type.BLOCK) {
            return Optional.empty();
        }

        Vec3d normal = Vec3d.of(hit.getSide().getVector());
        Vec3d point = hit.getPos().add(
                normal.multiply(SwingConstants.SURFACE_OFFSET)
        );

        return Optional.of(new Anchor(hit.getBlockPos(), point));
    }

    public static boolean isSolid(World world, BlockPos pos) {
        BlockState state = world.getBlockState(pos);
        return !state.getCollisionShape(world, pos).isEmpty();
    }

    public static boolean validate(
            World world, Entity viewer, Vec3d eye, BlockPos block, Vec3d point
    ) {
        double distance = eye.distanceTo(point);

        if (distance < 1.0
                || distance > SwingConstants.MAX_RANGE
                + SwingConstants.SERVER_RANGE_SLACK) {
            return false;
        }

        if (!world.isChunkLoaded(block) || !isSolid(world, block)) {
            return false;
        }

        if (point.distanceTo(Vec3d.ofCenter(block)) > 1.3) {
            return false;
        }

        BlockHitResult hit = world.raycast(new RaycastContext(
                eye, point,
                RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE,
                viewer
        ));

        return hit.getType() != HitResult.Type.BLOCK
                || hit.getPos().distanceTo(point)
                <= SwingConstants.LOS_TOLERANCE;
    }
}
