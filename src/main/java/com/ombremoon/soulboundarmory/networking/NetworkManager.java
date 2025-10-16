package com.ombremoon.soulboundarmory.networking;

import com.ombremoon.soulboundarmory.CommonClass;
import com.ombremoon.soulboundarmory.common.world.component.statistics.StatisticType;
import com.ombremoon.soulboundarmory.networking.client.*;
import com.ombremoon.soulboundarmory.networking.server.C2SAttribute;
import com.ombremoon.soulboundarmory.networking.server.C2SEnchant;
import com.ombremoon.soulboundarmory.networking.server.C2SSelectItem;
import com.ombremoon.soulboundarmory.networking.server.C2SSkill;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public class NetworkManager {
    private static final String VER = "1";
    public static final SimpleChannel PACKET_CHANNEL = NetworkRegistry.newSimpleChannel(CommonClass.customLocation("main"), () -> VER, VER::equals, VER::equals);

    public static void upgradeSkill(ResourceLocation componentKey, ResourceLocation skill) {
        sendToServer(new C2SSkill(componentKey, skill));
    }

    public static void selectItem(ResourceLocation componentKey, int slot) {
        sendToServer(new C2SSelectItem(componentKey, slot));
    }

    public static void addAttribute(ResourceLocation componentKey, StatisticType type, int point) {
        sendToServer(new C2SAttribute(componentKey, type, point));
    }

    public static void enchant(ResourceLocation componentKey, ResourceLocation enchantment, boolean enchant) {
        sendToServer(new C2SEnchant(componentKey, enchantment, enchant));
    }

    public static void addEnchantment(ServerPlayer player, ResourceLocation componentKey, ResourceLocation enchantment, int enchantmentLevel, int enchantmentPoints) {
        sendToPlayer(new S2CEnchant(componentKey, enchantment, enchantmentLevel, enchantmentPoints), player);
    }

    public static void syncCap(ServerPlayer player, CompoundTag tag) {
        sendToPlayer(new S2CSync(tag), player);
    }

    public static void unlock(ServerPlayer player, ResourceLocation componentKey, ItemStack itemStack) {
        sendToPlayer(new S2CUnlock(componentKey, itemStack), player);
    }
    public static void syncItem(ServerPlayer player, ResourceLocation componentKey, CompoundTag tag) {
        sendToPlayer(new S2CSyncItem(componentKey, tag), player);
    }

    public static void freeze(ServerPlayer player, boolean frozen) {
        sendToPlayer(new S2CFreeze(frozen), player);
    }

    public static void refresh(ServerPlayer player, int slot) {
        sendToPlayer(new S2CRefresh(slot), player);
    }

    public static void registerPackets() {
        var id = 0;
        PACKET_CHANNEL.registerMessage(id++, C2SSkill.class, C2SSkill::encode, C2SSkill::new, C2SSkill::handle);
        PACKET_CHANNEL.registerMessage(id++, C2SSelectItem.class, C2SSelectItem::encode, C2SSelectItem::new, C2SSelectItem::handle);
        PACKET_CHANNEL.registerMessage(id++, C2SAttribute.class, C2SAttribute::encode, C2SAttribute::new, C2SAttribute::handle);
        PACKET_CHANNEL.registerMessage(id++, C2SEnchant.class, C2SEnchant::encode, C2SEnchant::new, C2SEnchant::handle);

        PACKET_CHANNEL.registerMessage(id++, S2CSync.class, S2CSync::encode, S2CSync::new, S2CSync::handle);
        PACKET_CHANNEL.registerMessage(id++, S2CUnlock.class, S2CUnlock::encode, S2CUnlock::new, S2CUnlock::handle);
        PACKET_CHANNEL.registerMessage(id++, S2CSyncItem.class, S2CSyncItem::encode, S2CSyncItem::new, S2CSyncItem::handle);
        PACKET_CHANNEL.registerMessage(id++, S2CEnchant.class, S2CEnchant::encode, S2CEnchant::new, S2CEnchant::handle);
        PACKET_CHANNEL.registerMessage(id++, S2CFreeze.class, S2CFreeze::encode, S2CFreeze::new, S2CFreeze::handle);
        PACKET_CHANNEL.registerMessage(id++, S2CRefresh.class, S2CRefresh::encode, S2CRefresh::new, S2CRefresh::handle);
    }

    protected static <MSG> void sendToServer(MSG message) {
        PACKET_CHANNEL.sendToServer(message);
    }

    protected static <MSG> void sendToPlayer(MSG message, ServerPlayer serverPlayer) {
        PACKET_CHANNEL.send(PacketDistributor.PLAYER.with(() -> serverPlayer), message);
    }

    protected static  <MSG> void sendToClients(MSG message) {
        PACKET_CHANNEL.send(PacketDistributor.ALL.noArg(), message);
    }
}
