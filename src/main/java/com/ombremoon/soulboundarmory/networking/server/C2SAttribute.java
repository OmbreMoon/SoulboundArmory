package com.ombremoon.soulboundarmory.networking.server;

import com.ombremoon.soulboundarmory.common.world.capability.SoulboundCapabilityProvider;
import com.ombremoon.soulboundarmory.common.world.component.ItemComponentType;
import com.ombremoon.soulboundarmory.common.world.component.statistics.StatisticType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class C2SAttribute {
    private final ResourceLocation componentKey;
    private final StatisticType type;
    private final int points;

    public C2SAttribute(ResourceLocation componentKey, StatisticType type, int points) {
        this.componentKey = componentKey;
        this.type = type;
        this.points = points;
    }

    public C2SAttribute(final FriendlyByteBuf buf) {
        this.componentKey = buf.readResourceLocation();
        this.type = StatisticType.byName(buf.readUtf());
        this.points = buf.readVarInt();
    }

    public void encode(final FriendlyByteBuf buf) {
        buf.writeResourceLocation(this.componentKey);
        buf.writeUtf(this.type.getSerializedName());
        buf.writeVarInt(this.points);
    }

    public static void handle(C2SAttribute packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            Player player = ctx.get().getSender();
            if (player != null) {
                var cap = SoulboundCapabilityProvider.get(player);
                var item = cap.item(ItemComponentType.get(packet.componentKey));
                item.addAttribute(packet.type, packet.points);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
