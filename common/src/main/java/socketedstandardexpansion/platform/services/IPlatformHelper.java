package socketedstandardexpansion.platform.services;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;

public interface IPlatformHelper {

    /**
     * @return the drops of the block as if broken by the player with their held tool, including silk touch and fortune,
     * empty if the player can not harvest it or it has a block entity
     */
    List<ItemStack> getBlockDrops(Player player, Level world, BlockPos pos, BlockState state);

    /**
     * @return true if the stack is a shield that can block when used by the entity
     */
    boolean isShield(ItemStack stack, LivingEntity entity);

    /**
     * @return true if the strike was cancelled by the loader's event
     */
    boolean isLightningStrikeCancelled(LivingEntity entity, LightningBolt bolt);

    /**
     * @return the possibly modified teleport target, or null if the teleport was cancelled by the loader's event
     */
    @Nullable
    Vec3 getEnderTeleportTarget(LivingEntity entity, double x, double y, double z);

    /**
     * Biome types from 1.12 are replaced by the loader's conventional biome tags, full tag ids are also accepted
     * @return the biome tag for the given biome type, or null if the name is not valid
     */
    @Nullable
    TagKey<Biome> getBiomeTypeTag(String biomeType);

    /**
     * @return true if the entity is a boss, using the loader's conventional boss tag
     */
    boolean isBoss(LivingEntity entity);

    /**
     * @return true if the effect can be removed by curing, such as by drinking milk
     */
    boolean isCurable(MobEffectInstance effect);
}
