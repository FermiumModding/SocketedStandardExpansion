package socketedstandardexpansion.common.socket.gem.effect.activatable.callback;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import socketed.api.socket.gem.effect.activatable.callback.IEffectCallback;

import javax.annotation.Nullable;

public class CriticalHitCallback implements IEffectCallback {

    private final Player player;
    private final LivingEntity target;
    private final boolean vanillaCritical;
    private final float oldDamageModifier;
    private float damageModifier;
    @Nullable
    private Boolean forcedCritical;

    /**
     * @param forcedCritical true if the hit is forced to be critical, false if forced to not be critical, null to use the vanilla result
     */
    public CriticalHitCallback(Player player, LivingEntity target, boolean vanillaCritical, float oldDamageModifier, float damageModifier, @Nullable Boolean forcedCritical) {
        this.player = player;
        this.target = target;
        this.vanillaCritical = vanillaCritical;
        this.oldDamageModifier = oldDamageModifier;
        this.damageModifier = damageModifier;
        this.forcedCritical = forcedCritical;
    }

    public Player getPlayer() {
        return this.player;
    }

    public LivingEntity getTarget() {
        return this.target;
    }

    public boolean isVanillaCritical() {
        return this.vanillaCritical;
    }

    public float getOldDamageModifier() {
        return this.oldDamageModifier;
    }

    public float getDamageModifier() {
        return this.damageModifier;
    }

    public void setDamageModifier(float damageModifier) {
        this.damageModifier = damageModifier;
    }

    @Nullable
    public Boolean getForcedCritical() {
        return this.forcedCritical;
    }

    public void setForcedCritical(@Nullable Boolean forcedCritical) {
        this.forcedCritical = forcedCritical;
    }

    public boolean isCritical() {
        return this.forcedCritical != null ? this.forcedCritical : this.vanillaCritical;
    }
}
