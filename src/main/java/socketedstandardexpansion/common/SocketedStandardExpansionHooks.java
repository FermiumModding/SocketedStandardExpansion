package socketedstandardexpansion.common;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import socketed.api.socket.gem.effect.activatable.callback.CancelEventCallback;
import socketed.api.socket.gem.effect.activatable.callback.DamageCallback;
import socketed.common.socket.gem.effect.activatable.activator.AttackActivator.EventType;
import socketedstandardexpansion.common.socket.gem.effect.activatable.activator.*;
import socketedstandardexpansion.common.socket.gem.effect.activatable.callback.BlockBreakCallback;
import socketedstandardexpansion.common.socket.gem.effect.activatable.callback.CriticalHitCallback;
import socketedstandardexpansion.common.socket.gem.effect.activatable.callback.FishingCallback;

public abstract class SocketedStandardExpansionHooks {

    public static void onLivingAttacked(DamageCallback callback) {
        if(callback.getAmount() <= 0.0F) return;
        EnvironmentalDamageActivator.handleDamage(callback, EventType.ATTACK);
    }

    public static void onLivingHurt(DamageCallback callback) {
        if(callback.getAmount() <= 0.0F) return;
        EnvironmentalDamageActivator.handleDamage(callback, EventType.HURT);
    }

    public static void onLivingDamaged(DamageCallback callback) {
        EnvironmentalDamageActivator.handleDamage(callback, EventType.DAMAGE);
    }

    public static void onBlockBreak(BlockBreakCallback callback) {
        BlockBreakActivator.handleBlockBreak(callback);
    }

    public static void onCriticalHit(CriticalHitCallback callback) {
        CriticalHitActivator.handleCriticalHit(callback);
    }

    public static void onPlayerFall(EntityPlayer player, float distance, CancelEventCallback callback) {
        FallActivator.handleFall(player, distance, callback);
    }

    public static void onItemFished(FishingCallback callback) {
        FishingActivator.handleItemFished(callback);
    }

    public static void onPlayerJump(EntityPlayer player) {
        JumpActivator.handleJump(player);
    }

    /**
     * @param charge the ticks the bow was drawn for
     */
    public static void onArrowLoose(EntityPlayer player, ItemStack bow, int charge, boolean hasAmmo, CancelEventCallback callback) {
        RangedShotActivator.handleArrowLoose(player, bow, charge, hasAmmo, callback);
    }

    public static void onPlayerTargeted(EntityPlayer player, EntityLivingBase attacker) {
        TargetedActivator.handleTargeted(player, attacker);
    }
}
