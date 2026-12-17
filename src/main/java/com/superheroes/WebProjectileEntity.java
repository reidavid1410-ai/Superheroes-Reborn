
package com.superheroes;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.World;

public class WebProjectileEntity extends ProjectileEntity {

    public WebProjectileEntity(
            EntityType<? extends WebProjectileEntity> entityType,
            World world
    ) {
        super(entityType, world);
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        super.onCollision(hitResult);

        if (!getWorld().isClient) {
            discard();
        }
    }

    @Override
    protected void onEntityHit(EntityHitResult hitResult) {
        super.onEntityHit(hitResult);
    }

    @Override
    protected void onBlockHit(BlockHitResult hitResult) {
        super.onBlockHit(hitResult);
    }

    @Override
    protected void initDataTracker(
            net.minecraft.entity.data.DataTracker.Builder builder
    ) {
    }

    @Override
    protected void readCustomDataFromNbt(
            net.minecraft.nbt.NbtCompound nbt
    ) {
    }

    @Override
    protected void writeCustomDataToNbt(
            net.minecraft.nbt.NbtCompound nbt
    ) {
    }
}
