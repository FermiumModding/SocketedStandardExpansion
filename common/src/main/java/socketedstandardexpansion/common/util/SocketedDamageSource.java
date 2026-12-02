package socketedstandardexpansion.common.util;

import net.minecraft.core.Holder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;

import javax.annotation.Nullable;

/**
 * Damage types are data driven and can not be modified per source, so armor bypassing is applied by LivingEntityMixin for this source
 */
public class SocketedDamageSource extends DamageSource {

    private final boolean bypassArmor;

    public SocketedDamageSource(Holder<DamageType> type, @Nullable Entity entity, boolean bypassArmor) {
        super(type, entity);
        this.bypassArmor = bypassArmor;
    }

    public boolean bypassesArmor() {
        return this.bypassArmor;
    }
}
