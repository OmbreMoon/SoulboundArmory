package com.ombremoon.soulboundarmory.common.entity;

import com.ombremoon.soulboundarmory.common.init.SBAComponentTypes;
import com.ombremoon.soulboundarmory.common.init.SBAEntities;
import com.ombremoon.soulboundarmory.common.init.SBAItems;
import com.ombremoon.soulboundarmory.common.init.SBASkills;
import com.ombremoon.soulboundarmory.common.world.component.ItemComponent;
import com.ombremoon.soulboundarmory.common.world.component.item.weapon.DaggerComponent;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.IEntityAdditionalSpawnData;
import net.minecraftforge.network.NetworkHooks;

import java.util.Optional;
import java.util.Set;

public class SoulboundDagger extends SoulboundProjectile implements IEntityAdditionalSpawnData, ItemSupplier {

//    public static SoulboundDagger attacker;

    public double damageRatio;

    protected final boolean clone;
    protected final boolean spawnClone;
    protected boolean hit;
    protected int ticksSeeking;
    protected int ticksInGround;
    protected ItemStack stack = ItemStack.EMPTY;

    public SoulboundDagger(Player shooter, boolean clone, double speed, double damageRatio) {
        super(SBAEntities.DAGGER.get(), shooter, shooter.level());

        this.clone = clone;
        this.spawnClone = !clone && this.component().get().hasSkill(SBASkills.SHADOW_CLONE.get());
        this.damageRatio = damageRatio;
        this.pickup = Pickup.ALLOWED;

        this.setOwner(shooter);
        this.setDeltaMovement(shooter.getLookAngle().scale(speed));
        this.setBaseDamage(this.component().get().attackDamage() * this.damageRatio);
    }

    public SoulboundDagger(SoulboundDagger original) {
        this((Player) original.getOwner(), true, original.velocityD(), original.damageRatio);

        this.setPos(original.getX(), original.getY(), original.getZ());
        this.setDeltaMovement(original.getDeltaMovement());
        this.setRot(original.getYRot(), original.getXRot());
        this.xRotO = original.xRotO;
        this.yRotO = original.yRotO;
    }

    public SoulboundDagger(EntityType<? extends SoulboundProjectile> type, Level world) {
        super(type, world);

        this.clone = false;
        this.spawnClone = false;
    }

    public Optional<DaggerComponent> component() {
        return SBAComponentTypes.DAGGER.get().nullable((LivingEntity) this.getOwner());
    }

    @Override public byte getPierceLevel() {
        return -1;
    }

    @Override public void tick() {
//        discard();
        super.tick();
        if (this.inGround) {
            this.ticksInGround++;
        } else {
            this.ticksInGround = 0;
        }

        if (this.getOwner() != null) {
            if (this.component().isPresent()) {
                var component = this.component().get();
                var owner = component.player();
                var attackSpeed = component.attackSpeed();

                if (this.seeking()
                        || component.hasSkill(SBASkills.SNEAK_RETURN.get()) && owner.isCrouching() && this.tickCount >= 60 / attackSpeed
                        || component.hasSkill(SBASkills.RETURN.get()) && (this.ticksInGround >= 60 / attackSpeed || this.getY() < this.level().getMinBuildHeight())
                ) {
                    this.inGround = false;
                    this.setNoPhysics(true);
                    var velocity = this.getOwner().getEyePosition().subtract(this.position()).normalize();

                    if (!this.seeking()) {
                        this.setDeltaMovement(velocity);
                    } else {
//                        this.setDeltaMovement(velocity.scale(Math.min(3, this.getDeltaMovement().length() * 1.03)));
                        this.setDeltaMovement(this.getDeltaMovement().scale(0.95D).add(velocity.scale(0.05)));
                    }

                    this.ticksSeeking++;
                }
            }
        }
    }

    @Override
    protected ItemStack getPickupItem() {
        return this.component().map(ItemComponent::stack).orElse(this.stack);
    }

    @Override
    public void playerTouch(Player player) {
        if (!this.level().isClientSide && player == this.getOwner()) {
            if (this.clone ? this.seeking() || this.onGround() : (this.hit || this.tickCount >= Math.max(1, 20 / this.component().get().attackSpeed())) && (player.getInventory().hasAnyOf(Set.of(SBAItems.SOULBOUND_DAGGER.get())) || player.getInventory().add(this.getPickupItem()))) {
                player.take(this, 1);
                this.discard();
            }
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    @Override
    public void writeSpawnData(FriendlyByteBuf buffer) {
        buffer.writeItemStack(this.getPickupItem(), true);
    }

    @Override
    public void readSpawnData(FriendlyByteBuf additionalData) {
        this.stack = additionalData.readItem();
    }

    @Override
    protected void onHitEntity(EntityHitResult target) {
        this.hit = !this.clone;

        if (!this.seeking() && this.spawnClone) {
            this.level().addFreshEntity(new SoulboundDagger(this));
        }

        if (this.getOwner() instanceof ServerPlayer player && target.getEntity() != player) {
//            attacker = this;
            player.attack(target.getEntity());
//            attacker = null;

            if (!this.clone && !this.seeking()) {
                this.setDeltaMovement(this.getDeltaMovement().multiply(-0.2, 1, -0.2));
                this.setYRot(this.getYRot() + 180);
                this.yRotO += 180;
            }
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        if (!this.seeking()) {
//            this.setSoundEvent(null);
            super.onHitBlock(result);

            if (!this.level().isClientSide) {
                var blockState = this.level().getBlockState(result.getBlockPos());
                this.playSound(blockState.getBlock().getSoundType(blockState, this.level(), result.getBlockPos(), this).getBreakSound(), 1, 1.2F / (this.random.nextFloat() * 0.2F + 0.9F));
            }
        }

        if (this.clone && this.component().filter(component -> component.hasSkill(SBASkills.RETURN.get())).isEmpty()) {
            this.discard();
        }
    }

    @Override
    protected EntityHitResult findHitEntity(Vec3 currentPosition, Vec3 nextPosition) {
        this.level().getEntities(this, this.getBoundingBox().expandTowards(this.getDeltaMovement()).inflate(1), this::canHitEntity).stream()
                .filter(entity -> entity.getBoundingBox().inflate(0.3).clip(currentPosition, nextPosition).isPresent())
                .forEach(entity -> this.onHit(new EntityHitResult(entity)));

        return null;
    }

    @Override
    protected void tickDespawn() {}

    private boolean seeking() {
        return this.ticksSeeking > 0;
    }

    @Override
    public ItemStack getItem() {
        return this.getPickupItem();
    }
}
