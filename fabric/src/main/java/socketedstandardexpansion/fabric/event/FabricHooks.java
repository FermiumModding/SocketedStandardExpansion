package socketedstandardexpansion.fabric.event;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import socketed.api.socket.gem.effect.activatable.callback.CancelEventCallback;
import socketed.api.socket.gem.effect.activatable.callback.DamageCallback;
import socketedstandardexpansion.common.SocketedStandardExpansionHooks;
import socketedstandardexpansion.common.socket.gem.effect.activatable.callback.CriticalHitCallback;
import socketedstandardexpansion.common.socket.gem.effect.activatable.callback.FishingCallback;

/**
 * Bridges the Fabric mixins to the common hooks, mirroring the Forge event semantics
 */
public abstract class FabricHooks {

    /**
     * @return true if the attack should be cancelled
     */
    public static boolean onAttacked(LivingEntity entity, DamageSource source, float amount) {
        DamageCallback callback = new DamageCallback(entity, source, amount, false, false);
        SocketedStandardExpansionHooks.onLivingAttacked(callback);
        return callback.isCancelled();
    }

    /**
     * Before armor and potion reductions, only fired if the entity is not invulnerable to the source
     * @return the new amount, 0 if cancelled
     */
    public static float onHurt(LivingEntity entity, DamageSource source, float amount) {
        if(entity.isInvulnerableTo(source)) return amount;
        DamageCallback callback = new DamageCallback(entity, source, amount, true, false);
        SocketedStandardExpansionHooks.onLivingHurt(callback);
        return callback.isCancelled() ? 0.0F : callback.getAmount();
    }

    /**
     * After all reductions, before the damage is applied
     * @return the new amount, 0 if cancelled
     */
    public static float onDamaged(LivingEntity entity, DamageSource source, float amount) {
        DamageCallback callback = new DamageCallback(entity, source, amount, true, false);
        SocketedStandardExpansionHooks.onLivingDamaged(callback);
        return callback.isCancelled() ? 0.0F : callback.getAmount();
    }

    /**
     * @return the critical hit callback after handling, its damage modifier is applied if the hit is critical
     */
    public static CriticalHitCallback onCriticalHit(Player player, LivingEntity target, boolean vanillaCritical) {
        float modifier = vanillaCritical ? 1.5F : 1.0F;
        CriticalHitCallback callback = new CriticalHitCallback(player, target, vanillaCritical, modifier, modifier, null);
        SocketedStandardExpansionHooks.onCriticalHit(callback);
        return callback;
    }

    /**
     * @return true if the fall should be cancelled
     */
    public static boolean onFall(LivingEntity entity, float distance) {
        if(!(entity instanceof Player)) return false;
        CancelEventCallback callback = new CancelEventCallback(false);
        SocketedStandardExpansionHooks.onPlayerFall((Player)entity, distance, callback);
        return callback.isCancelled();
    }

    public static void onJump(LivingEntity entity) {
        if(entity instanceof Player) SocketedStandardExpansionHooks.onPlayerJump((Player)entity);
    }

    /**
     * @return true if the fishing should be cancelled
     */
    public static boolean onItemFished(Player angler, FishingHook hook) {
        FishingCallback callback = new FishingCallback(angler, hook, false);
        SocketedStandardExpansionHooks.onItemFished(callback);
        return callback.isCancelled();
    }

    /**
     * Only called when the player has ammo
     * @return true if the shot should be cancelled
     */
    public static boolean onArrowLoose(Player player, ItemStack bow, int charge) {
        CancelEventCallback callback = new CancelEventCallback(false);
        SocketedStandardExpansionHooks.onArrowLoose(player, bow, charge, true, callback);
        return callback.isCancelled();
    }
}
