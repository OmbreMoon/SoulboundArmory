package com.ombremoon.soulboundarmory.networking.server;

import com.ombremoon.soulboundarmory.common.init.SBASkills;
import com.ombremoon.soulboundarmory.common.world.capability.SoulboundCapabilityProvider;
import com.ombremoon.soulboundarmory.common.world.component.ItemComponentType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class C2SSkill {
    private final ResourceLocation componentKey;
    private final ResourceLocation skill;

    public C2SSkill(ResourceLocation componentKey, ResourceLocation skill) {
        this.skill = skill;
        this.componentKey = componentKey;
    }

    public C2SSkill(final FriendlyByteBuf buf) {
        this.skill = buf.readResourceLocation();
        this.componentKey = buf.readResourceLocation();
    }

    public void encode(final FriendlyByteBuf buf) {
        buf.writeResourceLocation(this.skill);
        buf.writeResourceLocation(this.componentKey);
    }

    public static void handle(C2SSkill packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            Player player = ctx.get().getSender();
            if (player != null) {
                var cap = SoulboundCapabilityProvider.get(player);
                var component = cap.item(ItemComponentType.get(packet.componentKey));
                component.upgrade(component.skill(SBASkills.REGISTRY.get().getValue(packet.skill)));
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
