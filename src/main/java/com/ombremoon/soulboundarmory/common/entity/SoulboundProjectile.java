package com.ombremoon.soulboundarmory.common.entity;

import com.ombremoon.soulboundarmory.util.math.Math2;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;

public abstract class SoulboundProjectile extends AbstractArrow {

    protected SoulboundProjectile(EntityType<? extends AbstractArrow> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    protected SoulboundProjectile(EntityType<? extends AbstractArrow> pEntityType, double pX, double pY, double pZ, Level pLevel) {
        super(pEntityType, pX, pY, pZ, pLevel);
    }

    protected SoulboundProjectile(EntityType<? extends AbstractArrow> pEntityType, LivingEntity pShooter, Level pLevel) {
        super(pEntityType, pShooter, pLevel);
    }

    public double displacement(Entity entity) {
        return this.displacement(entity.getX(), entity.getY(), entity.getZ());
    }

    public double displacement(double x, double y, double z) {
        return this.distance(x, y, z) * Math2.signum(x - this.getX(), y - this.getY(), z - this.getZ());
    }

    public double distance(double x, double y, double z) {
        return Math.sqrt(this.distanceToSqr(x, y, z));
    }

    public double speed() {
        return Mth.length(this.velocityX(), this.velocityY(), this.velocityZ());
    }

    public double velocityX() {
        return this.getDeltaMovement().x;
    }

    public double velocityY() {
        return this.getDeltaMovement().y;
    }

    public double velocityZ() {
        return this.getDeltaMovement().z;
    }

    public double velocityD() {
        return this.speed() * Math2.signum(this.velocityX(), this.velocityY(), this.velocityZ());
    }
}
