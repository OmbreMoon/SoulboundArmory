package com.ombremoon.soulboundarmory.common.event;

import com.mojang.brigadier.CommandDispatcher;
import com.ombremoon.soulboundarmory.ConfigHandler;
import com.ombremoon.soulboundarmory.Constants;
import com.ombremoon.soulboundarmory.common.command.SoulboundArmoryCommand;
import com.ombremoon.soulboundarmory.common.init.SBAComponentTypes;
import com.ombremoon.soulboundarmory.common.init.SBAItems;
import com.ombremoon.soulboundarmory.common.init.SBASkills;
import com.ombremoon.soulboundarmory.common.world.capability.SoulboundCapabilityProvider;
import com.ombremoon.soulboundarmory.common.world.component.ArmorComponent;
import com.ombremoon.soulboundarmory.common.world.component.ItemComponent;
import com.ombremoon.soulboundarmory.common.world.component.ToolComponent;
import com.ombremoon.soulboundarmory.common.world.component.WeaponComponent;
import com.ombremoon.soulboundarmory.common.world.component.statistics.StatisticType;
import com.ombremoon.soulboundarmory.util.Util2;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityTeleportEvent;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Collections;

@Mod.EventBusSubscriber(modid = Constants.MOD_ID)
public class CommonEvents {

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onPlayerDrop(LivingDropsEvent event) {
        if (event.getEntity() instanceof Player player) {
            if (!player.level().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)) {
                SoulboundCapabilityProvider.get(player).components()
                        .stream()
                        .filter(component -> component != null && component.level() >= 0/* Configuration.preservationLevel*/)
                        .forEach(component -> event.getDrops().removeIf(drop -> component.accepts(drop.getItem()) && player.getInventory().add(drop.getItem())));
            }
        } else {
            ItemComponent.fromAttacker(event.getEntity(), event.getSource()).ifPresent(component -> {
                if (component.hasSkill(SBASkills.ENDER_PULL.get())) {
                    event.getDrops().forEach(drop -> component.player().getInventory().add(drop.getItem()));
                }
            });
        }
    }

    @SubscribeEvent
    public static void onPlayerBreakSpeed(PlayerEvent.BreakSpeed event) {
        ItemComponent.fromMainHand(event.getEntity()).ifPresent(item -> {
            var efficiency = item.floatValue(StatisticType.EFFICIENCY);

            if (item instanceof ToolComponent) {
                if (!item.stack().isCorrectToolForDrops(event.getState())) {
                    return;
                }
            } else if (efficiency == 0) {
                event.setNewSpeed(0);

                return;
            }

            event.setNewSpeed(event.getNewSpeed() + efficiency);
        });
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        ItemComponent.fromMainHand(event.getPlayer()).ifPresent(component -> {
            if (component.hasSkill(SBASkills.ENDER_PULL.get())) {
                component.player().giveExperiencePoints(event.getExpToDrop());
                event.setExpToDrop(0);
            }

            component.mined(event.getState(), event.getPos());
        });
    }

    /*@SubscribeEvent
    public static void onCriticalHit(CriticalHitEvent event) {
        if (SoulboundDagger.attacker != null) {
            event.setResult(Event.Result.DENY);
        }
    }*/

    @SubscribeEvent
    public static void onShieldBlock(ShieldBlockEvent event) {
        DamageSource damage = event.getDamageSource();
        LivingEntity blocker = event.getEntity();
        if (blocker.isUsingItem() && !damage.is(DamageTypes.MOB_PROJECTILE) && (blocker.getUseItem().is(SBAItems.SOULBOUND_SWORD.get()) || blocker.getUseItem().is(SBAItems.SOULBOUND_GREATSWORD.get())) && !(SBAComponentTypes.SWORD.get().of(blocker)).hasSkill(SBASkills.FLOCCINAUCINIHILIPILIFICATION.get())) {
            event.setBlockedDamage(event.getBlockedDamage() * 0.35F);
        }
    }

    @SubscribeEvent
    public static void onLivingDamage(LivingDamageEvent event) {
        var damage = event.getSource();
        var target = event.getEntity();

        if (damage.getEntity() instanceof ServerPlayer player) {
            ItemComponent.fromAttacker(target, damage).ifPresent(component -> {
                SoulboundCapabilityProvider.get(target).unfreeze();
                var amount = event.getAmount();

                if (((WeaponComponent<?>) component).hit()) {
                    event.setAmount(amount *= 2);
//                    Packets.clientCriticalHitParticles.sendNearby(target, new ExtendedPacketBuffer().writeEntity(target));
                }

                if (component.hasSkill(SBASkills.NOURISHMENT.get())) {
                    var value = (1 + component.skill(SBASkills.NOURISHMENT.get()).level()) * amount / 20F;
                    player.getFoodData().eat((int) (value + 1) / 2, 1.5F * value);
                }
            });
        }
    }


    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity instanceof ServerPlayer target) {
            target.getInventory().armor.stream().flatMap(armor -> ItemComponent.of(target, armor).stream()).forEach((armor) -> {
                armor.tookDamage(event.getAmount());
            });
        }

    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        ItemComponent.fromAttacker(event.getEntity(), event.getSource()).ifPresent(component -> component.killed(event.getEntity()));
        if (event.getEntity() instanceof Player player && ConfigHandler.RESTORE_ITEM.get()) {
            var cap = SoulboundCapabilityProvider.get(player);
            var list = cap.components();
            Inventory inventory = player.getInventory();
            for (var item : list) {
                int slot = -1;
                if (item instanceof ArmorComponent<?> armor && armor.isItemEquipped()) {
                    slot = armor.getSlot();
                } else {
                    slot = inventory.findSlotMatchingItem(item.stack());
                }

                if (slot != -1)
                    cap.cacheItem(item.type(), slot);
            }
        }
    }

    @SubscribeEvent
    public static void onEntityTeleport(EntityTeleportEvent event) {
        if (event.getEntity() instanceof LivingEntity livingEntity) {
            if (SoulboundCapabilityProvider.get(livingEntity).cannotTeleport()) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        if (SoulboundCapabilityProvider.isPresent(event.getEntity()) && SoulboundCapabilityProvider.get(event.getEntity()).isFrozen()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onAttachEntityCapability(AttachCapabilitiesEvent<Entity> event) {
        Entity entity = event.getObject();
        if (entity instanceof LivingEntity livingEntity) {
            var provider = new SoulboundCapabilityProvider();
            if (provider.hasCap()) {
                var cap = provider.getCapability(SoulboundCapabilityProvider.SOULBOUND_CAPABILITY).orElse(null);
                event.addCapability(SoulboundCapabilityProvider.CAPABILITY_LOCATION, provider);
                cap.init(livingEntity);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerJoinWorld(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof Player player) {
            var cap = SoulboundCapabilityProvider.get(player);
            if (!cap.isInitialized()) {
                cap.spawn();
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            if (SoulboundCapabilityProvider.isPresent(event.player)) {
                var cap = SoulboundCapabilityProvider.get(event.player);
                cap.tickStart();
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        event.getOriginal().reviveCaps();
        Player newPlayer = event.getEntity();
        var oldCap = SoulboundCapabilityProvider.get(event.getOriginal());
        var newCap = SoulboundCapabilityProvider.get(newPlayer);
        oldCap.copy(Util2.cast(newCap));
        oldCap.getCachedItems().forEach(newCap::cacheItem);
    }

    @SubscribeEvent
    public static void onRegisterCommand(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        CommandBuildContext context = event.getBuildContext();

        new SoulboundArmoryCommand(dispatcher, context);
    }
}
