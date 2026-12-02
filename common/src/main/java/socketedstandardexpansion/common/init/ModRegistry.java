package socketedstandardexpansion.common.init;

import socketed.api.util.SocketedUtil;
import socketedstandardexpansion.SocketedStandardExpansionCommon;
import socketedstandardexpansion.common.socket.gem.effect.PlusEnchantmentGemEffect;
import socketedstandardexpansion.common.socket.gem.effect.activatable.*;
import socketedstandardexpansion.common.socket.gem.effect.activatable.activator.*;
import socketedstandardexpansion.common.socket.gem.effect.activatable.condition.*;
import socketedstandardexpansion.common.socket.gem.effect.activatable.target.*;

public class ModRegistry {

    public static void init() {
        registerEffects();
        registerActivators();
        registerTargets();
        registerConditions();
    }

    private static void registerEffects() {
        SocketedUtil.registerEffectType(PotionGemEffect.TYPE_NAME, PotionGemEffect.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerEffectType(IgniteGemEffect.TYPE_NAME, IgniteGemEffect.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerEffectType(KnockbackGemEffect.TYPE_NAME, KnockbackGemEffect.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerEffectType(UndyingTotemGemEffect.TYPE_NAME, UndyingTotemGemEffect.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerEffectType(ExtraIFrameGemEffect.TYPE_NAME, ExtraIFrameGemEffect.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerEffectType(BypassIFrameGemEffect.TYPE_NAME, BypassIFrameGemEffect.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerEffectType(ExplosionGemEffect.TYPE_NAME, ExplosionGemEffect.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerEffectType(LoseTargetGemEffect.TYPE_NAME, LoseTargetGemEffect.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerEffectType(PlusEnchantmentGemEffect.TYPE_NAME, PlusEnchantmentGemEffect.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerEffectType(ExecuteCommandGemEffect.TYPE_NAME, ExecuteCommandGemEffect.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerEffectType(DamageModifierGemEffect.TYPE_NAME, DamageModifierGemEffect.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerEffectType(HealGemEffect.TYPE_NAME, HealGemEffect.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerEffectType(CleanseGemEffect.TYPE_NAME, CleanseGemEffect.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerEffectType(DisableShieldGemEffect.TYPE_NAME, DisableShieldGemEffect.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerEffectType(RandomTeleportGemEffect.TYPE_NAME, RandomTeleportGemEffect.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerEffectType(LightningGemEffect.TYPE_NAME, LightningGemEffect.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerEffectType(LaunchGemEffect.TYPE_NAME, LaunchGemEffect.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerEffectType(BonusDropsGemEffect.TYPE_NAME, BonusDropsGemEffect.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerEffectType(DamageGemEffect.TYPE_NAME, DamageGemEffect.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerEffectType(CriticalModifierGemEffect.TYPE_NAME, CriticalModifierGemEffect.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerEffectType(FishingLootGemEffect.TYPE_NAME, FishingLootGemEffect.class, SocketedStandardExpansionCommon.MODID);
    }

    private static void registerActivators() {
        SocketedUtil.registerActivator(DeathTotemCheckActivator.TYPE_NAME, DeathTotemCheckActivator.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerActivator(TargetedActivator.TYPE_NAME, TargetedActivator.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerActivator(RangedShotActivator.TYPE_NAME, RangedShotActivator.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerActivator(BlockBreakActivator.TYPE_NAME, BlockBreakActivator.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerActivator(BlockingActivator.TYPE_NAME, BlockingActivator.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerActivator(FallActivator.TYPE_NAME, FallActivator.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerActivator(JumpActivator.TYPE_NAME, JumpActivator.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerActivator(EnvironmentalDamageActivator.TYPE_NAME, EnvironmentalDamageActivator.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerActivator(CriticalHitActivator.TYPE_NAME, CriticalHitActivator.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerActivator(FishingActivator.TYPE_NAME, FishingActivator.class, SocketedStandardExpansionCommon.MODID);
    }

    private static void registerTargets() {
        SocketedUtil.registerTarget(MountTarget.TYPE_NAME, MountTarget.class, SocketedStandardExpansionCommon.MODID);
    }

    private static void registerConditions() {
        SocketedUtil.registerCondition(PotionActiveCondition.TYPE_NAME, PotionActiveCondition.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerCondition(HealthPercentCondition.TYPE_NAME, HealthPercentCondition.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerCondition(ElevationCondition.TYPE_NAME, ElevationCondition.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerCondition(LightLevelCondition.TYPE_NAME, LightLevelCondition.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerCondition(IsBossCondition.TYPE_NAME, IsBossCondition.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerCondition(BiomeCondition.TYPE_NAME, BiomeCondition.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerCondition(BiomeTypeCondition.TYPE_NAME, BiomeTypeCondition.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerCondition(DamageSourceCondition.TYPE_NAME, DamageSourceCondition.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerCondition(IsSpecificEntityCondition.TYPE_NAME, IsSpecificEntityCondition.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerCondition(DistanceCondition.TYPE_NAME, DistanceCondition.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerCondition(AttackCooldownCondition.TYPE_NAME, AttackCooldownCondition.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerCondition(CreatureAttributeCondition.TYPE_NAME, CreatureAttributeCondition.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerCondition(WeatherCondition.TYPE_NAME, WeatherCondition.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerCondition(BlockCondition.TYPE_NAME, BlockCondition.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerCondition(EntityStateCondition.TYPE_NAME, EntityStateCondition.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerCondition(TimeOfDayCondition.TYPE_NAME, TimeOfDayCondition.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerCondition(MoonPhaseCondition.TYPE_NAME, MoonPhaseCondition.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerCondition(DimensionCondition.TYPE_NAME, DimensionCondition.class, SocketedStandardExpansionCommon.MODID);
        SocketedUtil.registerCondition(PetCondition.TYPE_NAME, PetCondition.class, SocketedStandardExpansionCommon.MODID);
    }
}