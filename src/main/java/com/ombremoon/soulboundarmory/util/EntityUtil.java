package com.ombremoon.soulboundarmory.util;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;

public class EntityUtil {

    public static double speed(Entity entity) {
        var velocity = entity.getDeltaMovement();
        return Math.sqrt(velocity.x * velocity.x + velocity.y * velocity.y + velocity.z * velocity.z);
    }

    public static double attribute(LivingEntity entity, Attribute attribute) {
        var instance = entity.getAttribute(attribute);
        return instance == null ? 0 : instance.getValue();
    }
}
