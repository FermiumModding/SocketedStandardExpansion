package socketedstandardexpansion.platform.services;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

import javax.annotation.Nullable;
import java.util.List;

public interface IPlatformHelper {

    /**
     * @return the drops of the block as if broken by the player with their held tool, including silk touch and fortune,
     * empty if the player can not harvest it or it has a tile entity
     */
    List<ItemStack> getBlockDrops(EntityPlayer player, World world, BlockPos pos, IBlockState state);

    /**
     * @return true if the stack is a shield that can block when used by the entity
     */
    boolean isShield(ItemStack stack, EntityLivingBase entity);

    /**
     * @return true if the strike was cancelled by the loader's event
     */
    boolean isLightningStrikeCancelled(EntityLivingBase entity, EntityLightningBolt bolt);

    /**
     * @return the possibly modified teleport target, or null if the teleport was cancelled by the loader's event
     */
    @Nullable
    Vec3d getEnderTeleportTarget(EntityLivingBase entity, double x, double y, double z);

    boolean isBiomeTypeValid(String biomeType);

    boolean biomeHasType(Biome biome, String biomeType);
}
