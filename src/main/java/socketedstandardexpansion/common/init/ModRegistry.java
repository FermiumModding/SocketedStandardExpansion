package socketedstandardexpansion.common.init;

import socketed.api.util.SocketedUtil;
import socketedstandardexpansion.SocketedStandardExpansion;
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
        SocketedUtil.registerEffectType(PotionGemEffect.TYPE_NAME, PotionGemEffect.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerEffectType(IgniteGemEffect.TYPE_NAME, IgniteGemEffect.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerEffectType(KnockbackGemEffect.TYPE_NAME, KnockbackGemEffect.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerEffectType(UndyingTotemGemEffect.TYPE_NAME, UndyingTotemGemEffect.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerEffectType(ExtraIFrameGemEffect.TYPE_NAME, ExtraIFrameGemEffect.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerEffectType(BypassIFrameGemEffect.TYPE_NAME, BypassIFrameGemEffect.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerEffectType(ExplosionGemEffect.TYPE_NAME, ExplosionGemEffect.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerEffectType(LoseTargetGemEffect.TYPE_NAME, LoseTargetGemEffect.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerEffectType(PlusEnchantmentGemEffect.TYPE_NAME, PlusEnchantmentGemEffect.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerEffectType(ExecuteCommandGemEffect.TYPE_NAME, ExecuteCommandGemEffect.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerEffectType(DamageModifierGemEffect.TYPE_NAME, DamageModifierGemEffect.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerEffectType(HealGemEffect.TYPE_NAME, HealGemEffect.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerEffectType(CleanseGemEffect.TYPE_NAME, CleanseGemEffect.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerEffectType(DisableShieldGemEffect.TYPE_NAME, DisableShieldGemEffect.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerEffectType(RandomTeleportGemEffect.TYPE_NAME, RandomTeleportGemEffect.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerEffectType(LightningGemEffect.TYPE_NAME, LightningGemEffect.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerEffectType(LaunchGemEffect.TYPE_NAME, LaunchGemEffect.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerEffectType(BonusDropsGemEffect.TYPE_NAME, BonusDropsGemEffect.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerEffectType(DamageGemEffect.TYPE_NAME, DamageGemEffect.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerEffectType(CriticalModifierGemEffect.TYPE_NAME, CriticalModifierGemEffect.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerEffectType(FishingLootGemEffect.TYPE_NAME, FishingLootGemEffect.class, SocketedStandardExpansion.MODID);
    }

    private static void registerActivators() {
        SocketedUtil.registerActivator(DeathTotemCheckActivator.TYPE_NAME, DeathTotemCheckActivator.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerActivator(TargetedActivator.TYPE_NAME, TargetedActivator.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerActivator(RangedShotActivator.TYPE_NAME, RangedShotActivator.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerActivator(BlockBreakActivator.TYPE_NAME, BlockBreakActivator.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerActivator(BlockingActivator.TYPE_NAME, BlockingActivator.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerActivator(FallActivator.TYPE_NAME, FallActivator.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerActivator(JumpActivator.TYPE_NAME, JumpActivator.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerActivator(EnvironmentalDamageActivator.TYPE_NAME, EnvironmentalDamageActivator.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerActivator(CriticalHitActivator.TYPE_NAME, CriticalHitActivator.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerActivator(FishingActivator.TYPE_NAME, FishingActivator.class, SocketedStandardExpansion.MODID);
    }

    private static void registerTargets() {
        SocketedUtil.registerTarget(MountTarget.TYPE_NAME, MountTarget.class, SocketedStandardExpansion.MODID);
    }

    private static void registerConditions() {
        SocketedUtil.registerCondition(PotionActiveCondition.TYPE_NAME, PotionActiveCondition.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerCondition(HealthPercentCondition.TYPE_NAME, HealthPercentCondition.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerCondition(ElevationCondition.TYPE_NAME, ElevationCondition.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerCondition(LightLevelCondition.TYPE_NAME, LightLevelCondition.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerCondition(IsBossCondition.TYPE_NAME, IsBossCondition.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerCondition(BiomeCondition.TYPE_NAME, BiomeCondition.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerCondition(BiomeTypeCondition.TYPE_NAME, BiomeTypeCondition.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerCondition(DamageSourceCondition.TYPE_NAME, DamageSourceCondition.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerCondition(IsSpecificEntityCondition.TYPE_NAME, IsSpecificEntityCondition.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerCondition(DistanceCondition.TYPE_NAME, DistanceCondition.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerCondition(AttackCooldownCondition.TYPE_NAME, AttackCooldownCondition.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerCondition(CreatureAttributeCondition.TYPE_NAME, CreatureAttributeCondition.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerCondition(WeatherCondition.TYPE_NAME, WeatherCondition.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerCondition(BlockCondition.TYPE_NAME, BlockCondition.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerCondition(EntityStateCondition.TYPE_NAME, EntityStateCondition.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerCondition(TimeOfDayCondition.TYPE_NAME, TimeOfDayCondition.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerCondition(MoonPhaseCondition.TYPE_NAME, MoonPhaseCondition.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerCondition(DimensionCondition.TYPE_NAME, DimensionCondition.class, SocketedStandardExpansion.MODID);
        SocketedUtil.registerCondition(PetCondition.TYPE_NAME, PetCondition.class, SocketedStandardExpansion.MODID);
    }
}