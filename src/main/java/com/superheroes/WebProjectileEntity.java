package com.superheroes;

import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.World;

public class WebProjectileEntity extends ThrownItemEntity {

    public WebProjectileEntity(
            EntityType<? extends WebProjectileEntity> entityType,
            World world
    ) {
        super(entityType, world);
    }

    @Override
    protected Item getDefaultItem() {
        return Items.COBWEB;
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        super.onCollision(hitResult);

        if (getWorld().isClient) {
            return;
        }

        if (hitResult instanceof EntityHitResult entityHit) {
            Entity target = entityHit.getEntity();

            if (target instanceof LivingEntity livingTarget
                    && target != getOwner()) {

                livingTarget.addStatusEffect(
                        new StatusEffectInstance(
                                StatusEffects.SLOWNESS,
                                100,
                                2
                        )
                );
            }
        }

        if (hitResult instanceof BlockHitResult blockHit) {
            var webPos = blockHit.getBlockPos()
                    .offset(blockHit.getSide());

            if (getWorld().getBlockState(webPos).isReplaceable()) {
                getWorld().setBlockState(
                        webPos,
                        Blocks.COBWEB.getDefaultState()
                );
            }
        }

        discard();
    }
}
