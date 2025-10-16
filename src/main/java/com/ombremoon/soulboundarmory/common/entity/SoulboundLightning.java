package com.ombremoon.soulboundarmory.common.entity;

import com.ombremoon.soulboundarmory.common.init.SBAComponentTypes;
import com.ombremoon.soulboundarmory.common.world.component.ItemComponentType;
import com.ombremoon.soulboundarmory.common.world.component.statistics.StatisticType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.PortalShape;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

public class SoulboundLightning extends LightningBolt {
    protected UUID caster;

    public SoulboundLightning(Level pLevel, double x, double y, double z, UUID caster) {
        super(EntityType.LIGHTNING_BOLT, pLevel);

        this.setVisualOnly(true);
        this.caster = caster;
        this.setPos(x, y, z);

        PortalShape.findEmptyPortalShape(pLevel, this.blockPosition(), null).ifPresent(PortalShape::createPortalBlocks);
    }

    public SoulboundLightning(Level pLevel, Vec3 pos, UUID caster) {
        this(pLevel, pos.x, pos.y, pos.z, caster);
    }

    @Override
    public void tick() {
        if (!this.level().isClientSide) {
            this.setSharedFlag(6, this.isCurrentlyGlowing());
        }

        this.baseTick();

        if (this.life == 2) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 15, 0.8F + this.random.nextFloat() * 0.2F);
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.WEATHER, 2, 0.5F + this.random.nextFloat() * 0.2F);
        }

        this.life -= 1;

        if (this.life < 0) {
            if (this.flashes == 0) {
                this.discard();
            } else if (this.life < -this.random.nextInt(10)) {
                this.flashes -= 1;
                this.life = 1;
                this.seed = this.random.nextLong();
            }
        }

        if (this.life >= 0) {
            if (this.level().isClientSide) {
                this.level().setSkyFlashTime(2);
            } else {
                var radius = 3D;

                for (var entity : this.level().getEntities(this, new AABB(this.getX() - radius, this.getY() - radius, this.getZ() - radius, this.getX() + radius, this.getY() + 6 + radius, this.getZ() + radius))) {
                    var caster = this.caster();
                    var attackDamage = caster instanceof Player
                            ? (float) SBAComponentTypes.SWORD.get().of(caster).attributeTotal(StatisticType.ATTACK_DAMAGE)
                            : 5;

                    if (entity != caster && entity instanceof LivingEntity) {
                        entity.thunderHit((ServerLevel) this.level(), this);
                        entity.setRemainingFireTicks(1);

                        if (!entity.isOnFire()) {
                            this.setRemainingFireTicks(160);
                        }

                        if (caster instanceof Player) {
                            var target = (LivingEntity) entity;
                            var itemStack = caster.getMainHandItem();
                            var damageSource = caster.damageSources().explosion(caster, caster);
                            var attackDamageModifier = EnchantmentHelper.getDamageBonus(itemStack, target.getMobType());
                            var burnTime = 0;

                            if (attackDamage > 0 || attackDamageModifier > 0) {
                                var knockbackModifier = EnchantmentHelper.getKnockbackBonus(caster);
                                var initialHealth = target.getHealth();

                                burnTime += 4 * EnchantmentHelper.getFireAspect(caster);

                                if (!caster.isOnFire()) {
                                    burnTime += 5;
                                }

                                if (burnTime > 0 && !entity.isOnFire()) {
                                    entity.setRemainingFireTicks(20);
                                }

                                if (entity.hurt(damageSource, attackDamage)) {
                                    var player = (Player) caster;

                                    if (knockbackModifier > 0) {
                                        target.knockback(knockbackModifier * 0.5F, Mth.sin(caster.getYRot() * 0.017453292F), -Mth.cos(caster.getYRot() * 0.017453292F));
                                    }

                                    if (attackDamageModifier > 0) {
                                        player.crit(entity);
                                    }

                                    target.setLastHurtByMob(caster);

                                    EnchantmentHelper.doPostHurtEffects(caster, target);

                                    var damageDealt = initialHealth - target.getHealth();

                                    if (burnTime > 0) {
                                        entity.setSecondsOnFire(burnTime);
                                    }

                                    if (caster.level() instanceof ServerLevel && damageDealt > 2) {
                                        var particles = (int) (damageDealt * 0.5);

                                        ((ServerLevel) caster.level()).sendParticles(ParticleTypes.DAMAGE_INDICATOR, entity.getX(), entity.getY() + entity.getY() * 0.5, entity.getZ(), particles, 0.1, 0, 0.1, 0.2);
                                    }
                                }
                            }
                        } else {
                            entity.hurt(caster.damageSources().explosion(caster, caster), attackDamage);
                        }

                        entity.thunderHit((ServerLevel) this.level(), this);
                    }
                }
            }
        }
    }

    public LivingEntity caster() {
        return this.level().getPlayerByUUID(this.caster);
    }

    public void caster(LivingEntity caster) {
        this.caster = caster.getUUID();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag pCompound) {
        super.addAdditionalSaveData(pCompound);

        pCompound.putUUID("CasterUUID", this.caster);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag pCompound) {
        super.readAdditionalSaveData(pCompound);

        this.caster = pCompound.getUUID("CasterUUID");
    }
}
