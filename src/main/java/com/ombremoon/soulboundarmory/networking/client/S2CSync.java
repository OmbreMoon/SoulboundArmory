package com.ombremoon.soulboundarmory.networking.client;

import com.ombremoon.soulboundarmory.common.world.capability.SoulboundCapabilityProvider;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class S2CSync {
    private final CompoundTag tag;

    public S2CSync(CompoundTag tag) {
        this.tag = tag;
    }

    public S2CSync(final FriendlyByteBuf buf) {
        this.tag = buf.readNbt();
    }

    public void encode(final FriendlyByteBuf buf) {
        buf.writeNbt(this.tag);
    }

    public static void handle(S2CSync packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            Player player = Minecraft.getInstance().player;
            if (player != null) {
                var cap = SoulboundCapabilityProvider.get(player);
                cap.deserializeNBT(packet.tag);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
