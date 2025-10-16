package com.ombremoon.soulboundarmory.common.init;

import com.ombremoon.soulboundarmory.CommonClass;
import com.ombremoon.soulboundarmory.Constants;
import com.ombremoon.soulboundarmory.common.world.skill.Skill;
import com.ombremoon.soulboundarmory.common.world.skill.tool.AbsorptionSkill;
import com.ombremoon.soulboundarmory.common.world.skill.tool.CircumspectionSkill;
import com.ombremoon.soulboundarmory.common.world.skill.tool.EnderPullSkill;
import com.ombremoon.soulboundarmory.common.world.skill.weapon.NourishmentSkill;
import com.ombremoon.soulboundarmory.common.world.skill.weapon.PrecisionSkill;
import com.ombremoon.soulboundarmory.common.world.skill.weapon.dagger.ReturnSkill;
import com.ombremoon.soulboundarmory.common.world.skill.weapon.dagger.ShadowCloneSkill;
import com.ombremoon.soulboundarmory.common.world.skill.weapon.dagger.SneakReturnSkill;
import com.ombremoon.soulboundarmory.common.world.skill.weapon.dagger.ThrowingSkill;
import com.ombremoon.soulboundarmory.common.world.skill.weapon.greatsword.FreezingSkill;
import com.ombremoon.soulboundarmory.common.world.skill.weapon.greatsword.LeapingSkill;
import com.ombremoon.soulboundarmory.common.world.skill.weapon.sword.FloccinaucinihilipilificationSkill;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryBuilder;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

public class SBASkills {
    public static final DeferredRegister<Skill> SKILLS = DeferredRegister.create(CommonClass.customLocation("skills"), Constants.MOD_ID);
    public static final Supplier<IForgeRegistry<Skill>> REGISTRY = SKILLS.makeRegistry(RegistryBuilder::new);

    public static final RegistryObject<Skill> ABSORPTION = SKILLS.register("absorption", AbsorptionSkill::new);
    public static final RegistryObject<Skill> FLOCCINAUCINIHILIPILIFICATION = SKILLS.register("floccinaucinihilipilification", FloccinaucinihilipilificationSkill::new);
    public static final RegistryObject<Skill> CIRCUMSPECTION = SKILLS.register("circumspection", CircumspectionSkill::new);
    public static final RegistryObject<Skill> ENDER_PULL = SKILLS.register("ender_pull", EnderPullSkill::new);
    public static final RegistryObject<Skill> RETURN = SKILLS.register("return", ReturnSkill::new);
    public static final RegistryObject<Skill> SHADOW_CLONE = SKILLS.register("shadow_clone", ShadowCloneSkill::new);
    public static final RegistryObject<Skill> SNEAK_RETURN = SKILLS.register("sneak_return", SneakReturnSkill::new);
    public static final RegistryObject<Skill> THROWING = SKILLS.register("throwing", ThrowingSkill::new);
    public static final RegistryObject<Skill> FREEZING = SKILLS.register("freezing", FreezingSkill::new);
    public static final RegistryObject<Skill> LEAPING = SKILLS.register("leaping", LeapingSkill::new);
    public static final RegistryObject<Skill> NOURISHMENT = SKILLS.register("nourishment", NourishmentSkill::new);
    public static final RegistryObject<Skill> PRECISION = SKILLS.register("precision", PrecisionSkill::new);

    public static void register(IEventBus modEventBus) {
        SKILLS.register(modEventBus);
    }
}
