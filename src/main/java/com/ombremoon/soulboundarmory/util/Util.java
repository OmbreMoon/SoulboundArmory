package com.ombremoon.soulboundarmory.util;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.ombremoon.soulboundarmory.Constants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.mclanguageprovider.MinecraftModContainer;

import java.util.function.Consumer;

public class Util {

    public static void ifPresent(CompoundTag tag, String key, Consumer<CompoundTag> action) {
        var child = (CompoundTag) tag.get(key);

        if (child != null) {
            action.accept(child);
        }
    }

    public static String namespace() {
        var mod = ModLoadingContext.get().getActiveContainer();
        return mod instanceof MinecraftModContainer ? Constants.MOD_ID : mod.getNamespace();
    }

    public static ResourceLocation id(String namespace, String path) {
        return path.contains(":") ? new ResourceLocation(path) : new ResourceLocation(namespace, path);
    }

    public static ResourceLocation id(String path) {
        return id(namespace(), path);
    }

    public static void rotate(PoseStack matrixes, Axis axis, float degrees) {
        matrixes.mulPose(axis.rotationDegrees(degrees));
    }
}
